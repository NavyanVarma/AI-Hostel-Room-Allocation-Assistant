package com.example.domain

import com.example.data.model.AllocationApplication
import com.example.data.model.CompatibilityCriterion
import com.example.data.model.Room
import com.example.data.model.RoomCompatibilityBreakdown
import com.example.data.model.RoomMatchCandidate
import com.example.data.model.RoomPreferenceInput
import com.example.data.model.RoommateCompatibilityMatch
import com.example.data.model.RoommateProfile
import com.example.data.model.SmartMatchResult
import kotlin.math.abs

object SmartMatchEngine {

    /**
     * Evaluates available rooms using hard constraints (gender wing & availableBeds > 0)
     * followed by weighted preference scoring:
     * - AC / Non-AC match: 30 pts
     * - Seater capacity match: 25 pts
     * - Floor proximity: 20 pts
     * - Study environment / Quiet Zone: 15 pts
     * - Facilities overlap: 10 pts
     */
    fun recommendRooms(
        preferences: RoomPreferenceInput,
        allRooms: List<Room>
    ): SmartMatchResult {
        // Hard constraint 1 & 2: Must belong to student's hostel wing and MUST have available beds
        val eligibleAvailableRooms = allRooms.filter { room ->
            room.category.equals(preferences.gender, ignoreCase = true) &&
                room.status == "available" &&
                room.availableBeds > 0L
        }

        if (eligibleAvailableRooms.isEmpty()) {
            return SmartMatchResult(
                matchTier = "waitlist",
                primaryCandidate = null,
                alternatives = emptyList(),
                summaryExplanation = "No ${preferences.gender} rooms currently have open beds matching your hard eligibility criteria.",
                waitlistAdvice = "Submit your application to join the Priority Waiting List. Hostel Administration will allocate a bed as soon as a vacancy opens or a transfer clears."
            )
        }

        val scored = eligibleAvailableRooms.map { room ->
            scoreRoom(room, preferences)
        }.sortedWith(
            compareByDescending<RoomMatchCandidate> { it.isExactMatch }
                .thenByDescending { it.score }
                .thenByDescending { it.room.availableBeds }
        )

        val exactMatches = scored.filter { it.isExactMatch }
        return if (exactMatches.isNotEmpty()) {
            val top = exactMatches.first()
            val alts = scored.drop(1).take(5)
            SmartMatchResult(
                matchTier = "exact",
                primaryCandidate = top,
                alternatives = alts,
                summaryExplanation = "Exact match found in ${top.room.hostelCode} Room ${top.room.roomNumber} (${top.score}% SmartMatch score) with ${top.room.availableBeds} open bed(s). You can submit this top match or choose another matching option below.",
                waitlistAdvice = ""
            )
        } else {
            val topAlt = scored.first()
            val moreAlts = scored.drop(1).take(5)
            SmartMatchResult(
                matchTier = "alternative",
                primaryCandidate = topAlt,
                alternatives = moreAlts,
                summaryExplanation = "Your exact request (${preferences.acPreference} ${preferences.seaterPreference}-Seater on Floor ${preferences.preferredFloor}) is currently full. Smart Alternative Finder suggests ${topAlt.room.hostelCode} Room ${topAlt.room.roomNumber} (${topAlt.score}% compatibility).",
                waitlistAdvice = "You can proceed with the recommended alternative for Admin approval, or note your preference to stay on the waitlist if an exact bed opens."
            )
        }
    }

    private fun scoreRoom(room: Room, prefs: RoomPreferenceInput): RoomMatchCandidate {
        var score = 0
        val reasons = mutableListOf<String>()
        val differences = mutableListOf<String>()

        // 1. AC / Non-AC (30 pts)
        val acMatches = room.acType.equals(prefs.acPreference, ignoreCase = true)
        if (acMatches) {
            score += 30
            reasons += "Matches ${prefs.acPreference} preference"
        } else {
            differences += "Room is ${room.acType} instead of ${prefs.acPreference}"
        }

        // 2. Seater capacity (25 pts)
        val seaterDiff = abs(room.seater.toInt() - prefs.seaterPreference)
        val seaterMatches = seaterDiff == 0
        when (seaterDiff) {
            0 -> {
                score += 25
                reasons += "Exact ${prefs.seaterPreference}-seater layout"
            }
            1 -> {
                score += 15
                differences += "${room.seater}-seater instead of ${prefs.seaterPreference}-seater"
            }
            2 -> {
                score += 8
                differences += "${room.seater}-seater instead of ${prefs.seaterPreference}-seater"
            }
            else -> {
                differences += "${room.seater}-seater instead of ${prefs.seaterPreference}-seater"
            }
        }

        // 3. Floor proximity (20 pts)
        val floorDiff = abs(room.floor.toInt() - prefs.preferredFloor)
        when (floorDiff) {
            0 -> {
                score += 20
                reasons += "Located on your preferred Floor ${room.floor}"
            }
            1 -> {
                score += 14
                reasons += "Adjacent Floor ${room.floor} (1 floor from preference)"
                differences += "Located on Floor ${room.floor} instead of Floor ${prefs.preferredFloor}"
            }
            else -> {
                score += 6
                differences += "Located on Floor ${room.floor} instead of Floor ${prefs.preferredFloor}"
            }
        }

        // 4. Study environment / Quiet Zone (15 pts)
        val wantsQuiet = prefs.studyEnvironment.equals("Silent", ignoreCase = true)
        if (wantsQuiet && room.quietZone) {
            score += 15
            reasons += "Quiet Zone floor aligned with silent study"
        } else if (!wantsQuiet && !room.quietZone) {
            score += 15
            reasons += "Flexible study zone matching ${prefs.studyEnvironment} routine"
        } else {
            score += 8
            if (wantsQuiet && !room.quietZone) {
                differences += "Standard corridor (non-Quiet Zone)"
            }
        }

        // 5. Facilities overlap (10 pts)
        if (prefs.desiredFacilities.isEmpty()) {
            score += 10
        } else {
            val matchedFacilities = prefs.desiredFacilities.count { desired ->
                room.facilities.any { it.contains(desired, ignoreCase = true) }
            }
            val ratio = matchedFacilities.toFloat() / prefs.desiredFacilities.size.toFloat()
            val facilityPts = (ratio * 10f).toInt()
            score += facilityPts
            if (matchedFacilities > 0) {
                reasons += "Includes $matchedFacilities/${prefs.desiredFacilities.size} requested amenities"
            }
        }

        val isExact = acMatches && seaterMatches && floorDiff <= 1
        val diffNote = if (differences.isEmpty()) {
            "Meets all core room criteria."
        } else {
            differences.joinToString(" • ")
        }

        return RoomMatchCandidate(
            room = room,
            score = score.coerceIn(0, 100),
            isExactMatch = isExact,
            reasons = reasons,
            differenceNote = diffNote
        )
    }

    /**
     * Compares current student's lifestyle preferences against active peers in the same hostel wing.
     */
    fun rankRoommates(
        myGender: String,
        myAcPreference: String,
        mySeater: Int,
        myStudyEnv: String,
        mySleepSchedule: String,
        myCleanliness: String,
        myUserId: String,
        peers: List<RoommateProfile>
    ): List<RoommateCompatibilityMatch> {
        return peers
            .filter { it.userId != myUserId && it.gender.equals(myGender, ignoreCase = true) && it.active }
            .map { peer ->
                var score = 0
                val highlights = mutableListOf<String>()
                val watchOuts = mutableListOf<String>()

                // Study environment (30)
                if (peer.studyEnvironment.equals(myStudyEnv, ignoreCase = true)) {
                    score += 30
                    highlights += "Same study vibe ($myStudyEnv)"
                } else if (peer.studyEnvironment == "Moderate" || myStudyEnv == "Moderate") {
                    score += 18
                    watchOuts += "Study style differs slightly (${peer.studyEnvironment})"
                } else {
                    score += 6
                    watchOuts += "Silent vs Group study contrast"
                }

                // Sleep schedule (30)
                if (peer.sleepSchedule.equals(mySleepSchedule, ignoreCase = true)) {
                    score += 30
                    highlights += "Aligned sleep schedule ($mySleepSchedule)"
                } else if (peer.sleepSchedule == "Balanced" || mySleepSchedule == "Balanced") {
                    score += 18
                    watchOuts += "Moderate sleep window offset (${peer.sleepSchedule})"
                } else {
                    score += 5
                    watchOuts += "Early Bird vs Night Owl schedule"
                }

                // Cleanliness (25)
                if (peer.cleanlinessLevel.equals(myCleanliness, ignoreCase = true)) {
                    score += 25
                    highlights += "Matching cleanliness standard ($myCleanliness)"
                } else if (peer.cleanlinessLevel == "Moderate" || myCleanliness == "Moderate") {
                    score += 15
                    watchOuts += "Minor tidiness difference (${peer.cleanlinessLevel})"
                } else {
                    score += 5
                    watchOuts += "High vs Relaxed tidiness expectations"
                }

                // AC & Seater alignment (15)
                if (peer.acPreference.equals(myAcPreference, ignoreCase = true)) {
                    score += 10
                    highlights += "Both prefer ${peer.acPreference}"
                } else {
                    watchOuts += "Prefers ${peer.acPreference} vs $myAcPreference"
                }
                if (peer.seaterPreference.toInt() == mySeater) {
                    score += 5
                    highlights += "Same ${mySeater}-seater target"
                }

                val summary = buildString {
                    if (highlights.isNotEmpty()) {
                        append("Strong alignment on ${highlights.take(2).joinToString(" and ").lowercase()}.")
                    }
                    if (watchOuts.isNotEmpty()) {
                        append(" Note: ${watchOuts.first()}.")
                    }
                }.trim()

                RoommateCompatibilityMatch(
                    profile = peer,
                    compatibilityScore = score.coerceIn(0, 100),
                    sharedHighlights = highlights,
                    watchOuts = watchOuts,
                    explanation = summary.ifBlank { "Compatible campus living profile." }
                )
            }
            .sortedByDescending { it.compatibilityScore }
    }

    fun evaluateCompatibilityBreakdown(
        application: AllocationApplication,
        room: Room
    ): RoomCompatibilityBreakdown {
        val criteria = mutableListOf<CompatibilityCriterion>()

        // 1. Cooling / AC preference (30 pts)
        val acMatch = room.acType.equals(application.acPreference, ignoreCase = true)
        criteria += CompatibilityCriterion(
            label = "Cooling Type",
            earnedPoints = if (acMatch) 30 else 0,
            maxPoints = 30,
            detail = if (acMatch) {
                "Matches ${application.acPreference} preference"
            } else {
                "Room is ${room.acType} (requested ${application.acPreference})"
            },
            isMatched = acMatch
        )

        // 2. Seater capacity (25 pts)
        val seaterDiff = abs(room.seater.toInt() - application.seaterPreference.toInt())
        val seaterPts = when (seaterDiff) {
            0 -> 25
            1 -> 15
            2 -> 8
            else -> 0
        }
        criteria += CompatibilityCriterion(
            label = "Seater Capacity",
            earnedPoints = seaterPts,
            maxPoints = 25,
            detail = if (seaterDiff == 0) {
                "Exact ${application.seaterPreference}-seater room"
            } else {
                "${room.seater}-seater room (requested ${application.seaterPreference}-seater)"
            },
            isMatched = seaterDiff == 0
        )

        // 3. Floor proximity (20 pts)
        val floorDiff = abs(room.floor.toInt() - application.preferredFloor.toInt())
        val floorPts = when (floorDiff) {
            0 -> 20
            1 -> 14
            else -> 6
        }
        criteria += CompatibilityCriterion(
            label = "Floor Proximity",
            earnedPoints = floorPts,
            maxPoints = 20,
            detail = when (floorDiff) {
                0 -> "On preferred Floor ${room.floor}"
                1 -> "Floor ${room.floor} (1 floor from preferred Floor ${application.preferredFloor})"
                else -> "Floor ${room.floor} (${floorDiff} floors from Floor ${application.preferredFloor})"
            },
            isMatched = floorDiff <= 1
        )

        // 4. Study Environment & Quiet Zone (15 pts)
        val wantsSilent = application.studyEnvironment.equals("Silent", ignoreCase = true)
        val studyPts = when {
            wantsSilent && room.quietZone -> 15
            !wantsSilent && !room.quietZone -> 15
            else -> 8
        }
        criteria += CompatibilityCriterion(
            label = "Study Zone Fit",
            earnedPoints = studyPts,
            maxPoints = 15,
            detail = when {
                wantsSilent && room.quietZone -> "Quiet Zone floor fits Silent study habit"
                !wantsSilent && !room.quietZone -> "Standard corridor fits ${application.studyEnvironment} study habit"
                wantsSilent -> "Standard corridor (student prefers Silent study)"
                else -> "Quiet Zone floor (student has ${application.studyEnvironment} study habit)"
            },
            isMatched = studyPts == 15
        )

        // 5. Wing & Bed Availability (10 pts)
        val wingMatch = room.category.equals(application.gender, ignoreCase = true)
        val hasBeds = room.status == "available" && room.availableBeds > 0L
        val wingAvailPts = when {
            wingMatch && hasBeds -> 10
            wingMatch -> 4
            else -> 0
        }
        criteria += CompatibilityCriterion(
            label = "Wing & Vacancy",
            earnedPoints = wingAvailPts,
            maxPoints = 10,
            detail = when {
                !wingMatch -> "Wing mismatch (${room.category} vs ${application.gender})"
                hasBeds -> "${room.category} wing • ${room.availableBeds} open bed(s)"
                else -> "${room.category} wing • Currently ${room.status} (${room.availableBeds} open)"
            },
            isMatched = wingMatch && hasBeds
        )

        val total = criteria.sumOf { it.earnedPoints }.coerceIn(0, 100)
        return RoomCompatibilityBreakdown(
            room = room,
            totalScore = total,
            isExactMatch = acMatch && seaterDiff == 0 && floorDiff <= 1 && wingMatch,
            criteria = criteria
        )
    }
}
