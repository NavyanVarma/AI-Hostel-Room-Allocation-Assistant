package com.example.domain

import android.util.Log
import com.example.data.model.AllocationApplication
import com.example.data.model.Hostel
import com.example.data.model.HostelPolicyDoc
import com.example.data.model.Room
import com.example.data.model.RoomPreferenceInput
import com.example.data.model.SmartMatchResult
import com.example.data.seed.CampusCatalog
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.withTimeout

private const val TAG = "HostelAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class HostelAiService {

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstruction: Content
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = systemInstruction
    )

    private val hostelSystemInstruction = content {
        text(
            """
            You are Hostel AI Companion for Hostel SmartMatch, an LPU-inspired university hostel room allocation portal.
            Be accurate, concise, polite, and practical.
            IMPORTANT RULES:
            1. Never claim that an AI recommendation is a final room allocation—always state clearly that final room and bed assignments require manual Hostel Administrator approval.
            2. Ground your answers strictly in the retrieved Hostel Policy context and the authorized student/catalog context provided in the prompt.
            3. Never invent real warden personal numbers or claim live connection to an external university ERP.
            """.trimIndent()
        )
    }

    private val primaryModel by lazy {
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW, hostelSystemInstruction)
    }

    private val fallbackModel by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, hostelSystemInstruction)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun retrieveRelevantPolicies(query: String): List<HostelPolicyDoc> {
        val tokens = query.lowercase()
            .split(Regex("[^a-z0-9\\-]+"))
            .filter { it.length >= 2 }
            .toSet()

        val scored = CampusCatalog.policyKnowledgeBase.map { doc ->
            val keywordHits = doc.keywords.count { kw ->
                tokens.any { tok -> kw.contains(tok) || tok.contains(kw) }
            }
            val textHits = tokens.count { tok ->
                doc.title.lowercase().contains(tok) || doc.content.lowercase().contains(tok)
            }
            doc to (keywordHits * 3 + textHits)
        }.sortedByDescending { it.second }

        val matches = scored.filter { it.second > 0 }.take(3).map { it.first }
        return matches.ifEmpty { CampusCatalog.policyKnowledgeBase.take(2) }
    }

    suspend fun explainAllocationRecommendation(
        preferences: RoomPreferenceInput,
        matchResult: SmartMatchResult
    ): String {
        val primary = matchResult.primaryCandidate
        val prompt = buildString {
            appendLine("Write a concise, helpful 2-3 sentence SmartMatch AI explanation for this student's room recommendation.")
            appendLine("Student preferences: ${preferences.gender} wing, ${preferences.acPreference}, ${preferences.seaterPreference}-seater, Floor ${preferences.preferredFloor}, Study=${preferences.studyEnvironment}, Sleep=${preferences.sleepSchedule}, Cleanliness=${preferences.cleanlinessLevel}.")
            if (primary != null) {
                appendLine("Recommended Room: ${primary.room.hostelCode} Room ${primary.room.roomNumber} (${primary.room.acType}, ${primary.room.seater}-seater, Floor ${primary.room.floor}, ${primary.room.availableBeds} open beds, QuietZone=${primary.room.quietZone}, Score=${primary.score}%).")
                appendLine("Match Tier: ${matchResult.matchTier}. Differences: ${primary.differenceNote}")
            } else {
                appendLine("Match Tier: waitlist (all matching rooms are currently full).")
            }
            appendLine("End with a brief reminder that final allocation awaits Hostel Admin approval.")
        }

        val response = runWithFallback { model ->
            model.generateContent(prompt)
        }
        return response.text?.trim().orEmpty().ifBlank { matchResult.summaryExplanation }
    }

    fun streamRagPolicyChat(
        userMessage: String,
        chatHistory: List<Pair<Boolean, String>>,
        studentName: String,
        latestApplication: AllocationApplication?,
        hostels: List<Hostel>,
        rooms: List<Room>
    ): Flow<Pair<String, List<String>>> = channelFlow {
        val retrievedDocs = retrieveRelevantPolicies(userMessage)
        val policyTitles = retrievedDocs.map { it.title }

        val totalAvailBeds = rooms.sumOf { it.availableBeds }
        val hostelSummary = hostels.joinToString("; ") { h ->
            "${h.code} (${h.category}, ${h.availableRooms} open rooms / ${h.availableBeds} beds, Types: ${h.roomCategories.joinToString("/")}, Key Facilities: ${h.facilities.take(4).joinToString("/")}, Warden: ${h.wardenName})"
        }
        val allocationSummary = if (latestApplication != null) {
            "Latest Application: Status=${latestApplication.status}, Requested=${latestApplication.acPreference} ${latestApplication.seaterPreference}-Seater Floor ${latestApplication.preferredFloor}, AI Recommended=${latestApplication.recommendedHostelCode} ${latestApplication.recommendedRoomNumber} (${latestApplication.matchScore}%), Assigned=${latestApplication.assignedHostelCode} ${latestApplication.assignedRoomNumber} ${latestApplication.assignedBedNumber}."
        } else {
            "Student has not submitted an allocation application yet."
        }

        val ragContext = buildString {
            appendLine("=== RETRIEVED HOSTEL POLICIES (RAG) ===")
            retrievedDocs.forEach { doc ->
                appendLine("[${doc.title}]: ${doc.content}")
            }
            appendLine("=== AUTHORIZED STUDENT CONTEXT ($studentName) ===")
            appendLine(allocationSummary)
            appendLine("=== LIVE CAMPUS AVAILABILITY ($totalAvailBeds total open beds) ===")
            appendLine(hostelSummary)
        }

        val historyContent = chatHistory.takeLast(8).map { (isUser, msg) ->
            content(if (isUser) "user" else "model") { text(msg) }
        }

        val augmentedPrompt = """
            Context for answering accurately:
            $ragContext
            
            Student Question: $userMessage
        """.trimIndent()

        runWithFallback { model ->
            val chat = model.startChat(history = historyContent)
            val buffer = StringBuilder()
            chat.sendMessageStream(augmentedPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    send(buffer.toString() to policyTitles)
                }
            }
            if (buffer.isEmpty()) {
                throw IllegalStateException("AI returned an empty response.")
            }
        }
    }

    fun streamWardenAssistantChat(
        wardenQuestion: String,
        chatHistory: List<Pair<Boolean, String>>,
        wardenName: String,
        applications: List<AllocationApplication>,
        hostels: List<Hostel>,
        rooms: List<Room>
    ): Flow<Pair<String, List<String>>> = channelFlow {
        val retrievedDocs = retrieveRelevantPolicies(wardenQuestion)
        val policyTitles = retrievedDocs.map { it.title }

        val pendingCount = applications.count { it.status == "pending_review" }
        val transferCount = applications.count { it.status == "change_requested" }
        val waitlistCount = applications.count { it.status == "waitlisted" }
        val approvedCount = applications.count { it.status == "approved" }
        val maintenanceRooms = rooms.count { it.status == "maintenance" }
        val totalAvailBeds = rooms.sumOf { it.availableBeds }

        val blockBreakdown = hostels.joinToString("; ") { h ->
            val blockRooms = rooms.filter { it.hostelId == h.id }
            val availBeds = blockRooms.sumOf { it.availableBeds }
            val totalBeds = blockRooms.sumOf { it.totalBeds }
            "${h.code} (${h.category}): $availBeds/$totalBeds beds open"
        }

        val wardenContext = buildString {
            appendLine("=== WARDEN OPERATIONS SNAPSHOT ($wardenName) ===")
            appendLine("Applications: $pendingCount pending review, $transferCount room change requests, $waitlistCount waitlisted, $approvedCount approved.")
            appendLine("Campus Capacity: $totalAvailBeds total open beds across ${hostels.size} blocks; $maintenanceRooms rooms in maintenance.")
            appendLine("Block Breakdown: $blockBreakdown")
            appendLine("=== RETRIEVED HOSTEL POLICIES ===")
            retrievedDocs.forEach { doc ->
                appendLine("[${doc.title}]: ${doc.content}")
            }
        }

        val historyContent = chatHistory.takeLast(8).map { (isUser, msg) ->
            content(if (isUser) "user" else "model") { text(msg) }
        }

        val prompt = """
            You are advising an authorized Hostel Warden/Administrator. Provide operational, concise, policy-compliant guidance (such as prioritizing room change requests, drafting clear student notices, or balancing block occupancy).
            
            $wardenContext
            
            Warden Request: $wardenQuestion
        """.trimIndent()

        runWithFallback { model ->
            val chat = model.startChat(history = historyContent)
            val buffer = StringBuilder()
            chat.sendMessageStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    send(buffer.toString() to policyTitles)
                }
            }
            if (buffer.isEmpty()) {
                throw IllegalStateException("AI returned an empty response.")
            }
        }
    }
}
