package com.example.data.seed

import com.example.data.model.Hostel
import com.example.data.model.HostelPolicyDoc
import com.example.data.model.Room
import com.example.data.model.RoommateProfile
import com.example.data.model.WardenDirectoryEntry

object CampusCatalog {

    private data class HostelTemplate(
        val id: String,
        val code: String,
        val name: String,
        val category: String,
        val wardenName: String,
        val wardenPhone: String,
        val location: String,
        val facilities: List<String>,
        val rules: List<String>,
        val roomCategories: List<String>,
        val imageKey: String
    )

    private val hostelTemplates = listOf(
        HostelTemplate(
            id = "bh_13",
            code = "BH-13",
            name = "Boys Hostel 13 (BH-13)",
            category = "Boys",
            wardenName = "Arjun Sharma",
            wardenPhone = "+91-1824-000-113",
            location = "North Residential Block, Near Uni-Mall & Central Library",
            facilities = listOf(
                "High-Speed Campus Wi-Fi",
                "24x7 Power Backup & Water",
                "Attached Washrooms & Geysers",
                "In-House Mess (4 Meal Plans)",
                "Tuck Shop & Printing Kiosk",
                "Laundry Plan (~INR 5,400/yr)",
                "TV & Study Rooms",
                "24x7 University Hospital & Ambulance"
            ),
            rules = listOf(
                "10 floors with 25 rooms/floor (101–125 on Floor 1 up to 1001–1025 on Floor 10).",
                "Allotment is first-come, first-served on an annual academic session contract.",
                "Cooling/room choice (AC vs Air-Cooled) is locked for the full academic session.",
                "Free electricity quota included per room; excess usage is split equally among roommates.",
                "RFID biometric turnstile check-in mandatory by 10:30 PM on weekdays.",
                "Strict anti-ragging policy; unauthorized outsiders/guests cannot stay overnight."
            ),
            roomCategories = listOf("AC Studio Apartment", "AC 1–4 Seater", "Air-Cooled 3–4 Seater", "Non-AC 6-Seater"),
            imageKey = "boys"
        ),
        HostelTemplate(
            id = "bh_14",
            code = "BH-14",
            name = "Boys Hostel 14 (BH-14)",
            category = "Boys",
            wardenName = "Rahul Verma",
            wardenPhone = "+91-1824-000-114",
            location = "North Residential Block, Sector C (Near Indoor Sports Arena)",
            facilities = listOf(
                "High-Speed Campus Wi-Fi",
                "24x7 Power Backup & Water",
                "Studio Apartments (AC Pantry)",
                "Attached Washrooms & Geysers",
                "In-House Mess & Night Canteen",
                "Tuck Shop & Stationery",
                "Laundry Service (~70 clothes/mo)",
                "Badminton & Gymnasium Access"
            ),
            rules = listOf(
                "10 floors with 25 rooms/floor (101–125 on Floor 1 up to 1001–1025 on Floor 10).",
                "Floor 10 houses AC Studio Apartments with pantry setup; choice locks for the session.",
                "RFID smart-card turnstile access active 24x7; curfew check-in by 10:30 PM.",
                "Zero tolerance for ragging, smoking, alcohol, or unauthorized room swaps.",
                "Extra electricity units beyond room slab are billed on actuals and split equally."
            ),
            roomCategories = listOf("AC Studio Apartment", "AC 1–3 Seater", "Air-Cooled 3–4 Seater", "Non-AC 6-Seater"),
            imageKey = "boys"
        ),
        HostelTemplate(
            id = "bh_15",
            code = "BH-15",
            name = "Boys Hostel 15 (BH-15)",
            category = "Boys",
            wardenName = "Karan Singh",
            wardenPhone = "+91-1824-000-115",
            location = "Central Academic Avenue, Near Lecture Halls & Uni-Hospital",
            facilities = listOf(
                "High-Speed Campus Wi-Fi",
                "Bed, Study Table, Chair & Almirah",
                "In-House Mess (Regional Menus)",
                "24x7 University Hospital & Ambulance",
                "Tuck Shop & Photostat Kiosk",
                "Elevator Access (10 Floors)",
                "TV & Quiet Study Rooms"
            ),
            rules = listOf(
                "10 floors with 25 rooms/floor (101–125 on Floor 1 up to 1001–1025 on Floor 10).",
                "Quiet Zone floors (3, 4, 6, 8–10) observe silent study hours after 10:00 PM.",
                "Strict anti-ragging & substance-free code; no unregistered overnight guests.",
                "Early Decision Benefit (INR 7,000–10,000 off) applies to early session bookings."
            ),
            roomCategories = listOf("AC Studio Apartment", "AC 1–4 Seater", "Air-Cooled 3–4 Seater", "Non-AC 6-Seater"),
            imageKey = "campus"
        ),
        HostelTemplate(
            id = "gh_6",
            code = "GH-6",
            name = "Girls Hostel 6 (GH-6)",
            category = "Girls",
            wardenName = "Priya Reddy",
            wardenPhone = "+91-1824-000-206",
            location = "South Garden Enclave, Near Uni-Mall & Wellness Clinic",
            facilities = listOf(
                "High-Speed Campus Wi-Fi",
                "RFID Biometric Turnstiles",
                "Attached Washrooms & Geysers",
                "In-House Mess (4 Meal Plans)",
                "Tuck Shop & Printing Kiosk",
                "Laundry Plan (~INR 5,400/yr)",
                "Central Study Hall & TV Lounge",
                "24x7 University Hospital & Ambulance"
            ),
            rules = listOf(
                "10 floors with 25 rooms/floor (101–125 on Floor 1 up to 1001–1025 on Floor 10).",
                "Biometric turnstile curfew at 9:30 PM; portal outpass required with guardian approval.",
                "Cooling/room choice locks for the academic contract once allotted.",
                "Zero tolerance for ragging, high-wattage heaters, or unregistered visitors."
            ),
            roomCategories = listOf("AC Studio Apartment", "AC 1–4 Seater", "Air-Cooled 3–4 Seater", "Non-AC 6-Seater"),
            imageKey = "girls"
        ),
        HostelTemplate(
            id = "gh_7",
            code = "GH-7",
            name = "Girls Hostel 7 (GH-7)",
            category = "Girls",
            wardenName = "Sneha Kapoor",
            wardenPhone = "+91-1824-000-207",
            location = "East Courtyard Wing, Near Swimming Pool & Sports Complex",
            facilities = listOf(
                "High-Speed Campus Wi-Fi",
                "24x7 Power Backup & Water",
                "Studio Apartments (AC Pantry)",
                "Reading Terrace & TV Lounge",
                "Laundry Service (~70 clothes/mo)",
                "Gymnasium & Swimming Pool Access",
                "Attached Washrooms & Geysers"
            ),
            rules = listOf(
                "10 floors with 25 rooms/floor (101–125 on Floor 1 up to 1001–1025 on Floor 10).",
                "RFID smart-card entry mandatory; guardian confirmation needed for out-station leave.",
                "Free electricity unit slab included; excess units split equally among roommates.",
                "Final bed assignment is confirmed only after Hostel Admin verification."
            ),
            roomCategories = listOf("AC Studio Apartment", "AC 1–3 Seater", "Air-Cooled 3–4 Seater", "Non-AC 6-Seater"),
            imageKey = "girls"
        ),
        HostelTemplate(
            id = "gh_8",
            code = "GH-8",
            name = "Girls Hostel 8 (GH-8)",
            category = "Girls",
            wardenName = "Neha Sharma",
            wardenPhone = "+91-1824-000-208",
            location = "Central Wellness Wing, Near Academic Blocks & Uni-Hospital",
            facilities = listOf(
                "High-Speed Campus Wi-Fi",
                "Elevator Access (10 Floors)",
                "In-House Mess (Regional Menus)",
                "Attached Washrooms & Geysers",
                "Tuck Shop & Stationery",
                "Yoga, Fitness & Sports Zones",
                "24x7 Security, CCTV & Ambulance"
            ),
            rules = listOf(
                "10 floors with 25 rooms/floor (101–125 on Floor 1 up to 1001–1025 on Floor 10).",
                "Quiet corridors enforced 24x7 during exam weeks; annual session contract.",
                "Strict anti-ragging code; no unauthorized guests or electrical cooktops.",
                "Submit maintenance or room-change requests via Student Dashboard."
            ),
            roomCategories = listOf("AC Studio Apartment", "AC 1–4 Seater", "Air-Cooled 3–4 Seater", "Non-AC 6-Seater"),
            imageKey = "campus"
        )
    )

    val wardenDirectory: List<WardenDirectoryEntry> = listOf(
        WardenDirectoryEntry(
            id = "12501",
            name = "Arjun Sharma",
            username = "arjun.bh13",
            hostelCode = "BH-13",
            category = "Boys",
            designation = "Hostel Warden",
            department = "Hostel Administration",
            experienceYears = 5,
            assignedFloors = 10,
            assignedRooms = 250
        ),
        WardenDirectoryEntry(
            id = "12502",
            name = "Rahul Verma",
            username = "rahul.bh14",
            hostelCode = "BH-14",
            category = "Boys",
            designation = "Hostel Warden",
            department = "Hostel Administration",
            experienceYears = 4,
            assignedFloors = 10,
            assignedRooms = 250
        ),
        WardenDirectoryEntry(
            id = "12503",
            name = "Karan Singh",
            username = "karan.bh15",
            hostelCode = "BH-15",
            category = "Boys",
            designation = "Hostel Warden",
            department = "Hostel Administration",
            experienceYears = 6,
            assignedFloors = 10,
            assignedRooms = 250
        ),
        WardenDirectoryEntry(
            id = "12504",
            name = "Priya Reddy",
            username = "priya.gh6",
            hostelCode = "GH-6",
            category = "Girls",
            designation = "Hostel Warden",
            department = "Hostel Administration",
            experienceYears = 5,
            assignedFloors = 10,
            assignedRooms = 250
        ),
        WardenDirectoryEntry(
            id = "12505",
            name = "Sneha Kapoor",
            username = "sneha.gh7",
            hostelCode = "GH-7",
            category = "Girls",
            designation = "Hostel Warden",
            department = "Hostel Administration",
            experienceYears = 3,
            assignedFloors = 10,
            assignedRooms = 250
        ),
        WardenDirectoryEntry(
            id = "12506",
            name = "Neha Sharma",
            username = "neha.gh8",
            hostelCode = "GH-8",
            category = "Girls",
            designation = "Hostel Warden",
            department = "Hostel Administration",
            experienceYears = 8,
            assignedFloors = 10,
            assignedRooms = 250
        )
    )

    fun findWarden(identifier: String): WardenDirectoryEntry? {
        val clean = identifier.trim()
        if (clean.isEmpty()) return null
        return wardenDirectory.firstOrNull {
            it.id.equals(clean, ignoreCase = true) ||
                it.username.equals(clean, ignoreCase = true)
        }
    }

    private fun buildRoomsForTemplate(templateIndex: Int, template: HostelTemplate): List<Room> {
        val rooms = ArrayList<Room>(250)
        for (floor in 1..10) {
            for (index in 1..25) {
                val roomNumber = (floor * 100 + index).toString() // 101..125, 201..225, ..., 1001..1025
                val docId = "${template.id}_$roomNumber"

                val (acType, seater, isStudio, monthlyFee) = when (floor) {
                    1 -> {
                        if (index <= 12) Quad("Non-AC", 6L, false, 7000L) // ₹70,000/yr Air-Cooled 5-8 seater tier
                        else Quad("Non-AC", 4L, false, 8300L)             // ₹83,000/yr Air-Cooled 4-seater
                    }
                    2 -> {
                        if (index <= 15) Quad("Non-AC", 4L, false, 8300L) // ₹83,000/yr Air-Cooled 4-seater
                        else Quad("Non-AC", 3L, false, 9800L)             // ₹98,000/yr Air-Cooled 3-seater
                    }
                    3 -> {
                        if (index <= 10) Quad("Non-AC", 3L, false, 9800L) // ₹98,000/yr Air-Cooled 3-seater
                        else Quad("AC", 4L, false, 9800L)                 // ₹93,000–1,03,000/yr AC 4-seater
                    }
                    4 -> {
                        if (index <= 8) Quad("Non-AC", 4L, false, 8300L)
                        else Quad("AC", 3L, false, 11300L)                // ₹1,13,000/yr AC 3-seater
                    }
                    5 -> {
                        if (index <= 10) Quad("AC", 3L, false, 11300L)    // ₹1,13,000/yr AC 3-seater
                        else Quad("AC", 2L, false, 13300L)                // ₹1,33,000/yr AC 2-seater
                    }
                    6 -> Quad("AC", 2L, false, 13300L)                    // ₹1,33,000/yr AC 2-seater
                    7 -> {
                        if (index <= 15) Quad("AC", 2L, false, 13300L)
                        else Quad("Non-AC", 2L, false, 11300L)            // ₹1,13,000/yr Air-Cooled 2-seater
                    }
                    8 -> {
                        if (index <= 15) Quad("AC", 2L, false, 13300L)
                        else Quad("AC", 1L, false, 15300L)                // ₹1,53,000/yr AC 1-seater
                    }
                    9 -> Quad("AC", 1L, false, 15300L)                    // ₹1,53,000/yr AC 1-seater
                    else -> { // Floor 10: Studio Apartments (AC)
                        when {
                            index <= 6 -> Quad("AC", 4L, true, 10000L)    // ₹1,00,000/yr 4-Seater Studio
                            index <= 13 -> Quad("AC", 3L, true, 12000L)   // ₹1,20,000/yr 3-Seater Studio
                            index <= 20 -> Quad("AC", 2L, true, 14000L)   // ₹1,40,000/yr 2-Seater Studio
                            else -> Quad("AC", 1L, true, 19000L)          // ₹1,90,000/yr 1-Seater Studio
                        }
                    }
                }

                // Deterministic occupancy mix: ~68% beds occupied, plenty of open rooms & some full rooms
                val seedHash = (templateIndex * 31 + floor * 17 + index * 13) % 10
                val occupiedBeds = when {
                    seedHash <= 2 -> seater // Full room
                    seedHash <= 6 -> (seater - 1L).coerceAtLeast(0L) // 1 bed open
                    seedHash <= 8 -> (seater / 2L).coerceAtMost(seater)
                    else -> 0L // Completely open
                }
                val availableBeds = (seater - occupiedBeds).coerceAtLeast(0L)
                val status = if (availableBeds == 0L) "full" else "available"
                val quietZone = floor in listOf(3, 4, 6, 8, 9, 10)

                val roomFacilities = buildList {
                    if (isStudio) {
                        add("Studio Apartment (AC)")
                        add("Apartment (FAMMS)")
                        add("Pantry Setup")
                    }
                    add(if (acType == "AC") "AC (Free Unit Slab)" else "Air-Cooled")
                    add("Attached Washroom")
                    add("Geyser & Almirah")
                    add("Study Table & Chair")
                    add("High-Speed Wi-Fi")
                    if (floor >= 3) add("Elevator Access")
                    if (index % 2 == 0) add("In-House Mess")
                    if (index % 3 == 0) add("Tuck Shop & Laundry")
                    add("24x7 Power Backup")
                }

                rooms += Room(
                    id = docId,
                    hostelId = template.id,
                    hostelCode = template.code,
                    hostelName = template.name,
                    category = template.category,
                    roomNumber = roomNumber,
                    floor = floor.toLong(),
                    acType = acType,
                    seater = seater,
                    totalBeds = seater,
                    occupiedBeds = occupiedBeds,
                    availableBeds = availableBeds,
                    facilities = roomFacilities,
                    quietZone = quietZone,
                    monthlyFee = monthlyFee,
                    status = status
                )
            }
        }
        return rooms
    }

    private data class Quad(
        val acType: String,
        val seater: Long,
        val isStudio: Boolean,
        val monthlyFee: Long
    )

    val sampleRooms: List<Room> by lazy {
        hostelTemplates.flatMapIndexed { idx, template ->
            buildRoomsForTemplate(idx, template)
        }
    }

    val sampleHostels: List<Hostel> by lazy {
        val roomsByHostel = sampleRooms.groupBy { it.hostelId }
        hostelTemplates.map { template ->
            val blockRooms = roomsByHostel[template.id].orEmpty()
            val totalRooms = blockRooms.size.toLong()
            val availableRooms = blockRooms.count { it.status == "available" && it.availableBeds > 0L }.toLong()
            val totalBeds = blockRooms.sumOf { it.totalBeds }
            val availableBeds = blockRooms.sumOf { it.availableBeds }
            Hostel(
                id = template.id,
                code = template.code,
                name = template.name,
                category = template.category,
                wardenName = template.wardenName,
                wardenPhone = template.wardenPhone,
                location = template.location,
                totalRooms = totalRooms,
                availableRooms = availableRooms,
                totalBeds = totalBeds,
                availableBeds = availableBeds,
                facilities = template.facilities,
                rules = template.rules,
                roomCategories = template.roomCategories,
                imageKey = template.imageKey
            )
        }
    }

    val sampleRoommates: List<RoommateProfile> = listOf(
        RoommateProfile(
            id = "peer_arjun",
            userId = "peer_arjun",
            displayName = "Arjun M.",
            gender = "Boys",
            program = "B.Tech CSE - Year 2",
            acPreference = "AC",
            seaterPreference = 2L,
            studyEnvironment = "Silent",
            sleepSchedule = "Early Bird",
            cleanlinessLevel = "High",
            bio = "Competitive programmer, keeps desk organized, lights out by 11 PM.",
            active = true
        ),
        RoommateProfile(
            id = "peer_rohan",
            userId = "peer_rohan",
            displayName = "Rohan K.",
            gender = "Boys",
            program = "B.Tech ECE - Year 3",
            acPreference = "Non-AC",
            seaterPreference = 4L,
            studyEnvironment = "Moderate",
            sleepSchedule = "Balanced",
            cleanlinessLevel = "Moderate",
            bio = "Robotics club member, uses headphones for music, easygoing.",
            active = true
        ),
        RoommateProfile(
            id = "peer_kabir",
            userId = "peer_kabir",
            displayName = "Kabir S.",
            gender = "Boys",
            program = "BBA Analytics - Year 1",
            acPreference = "Non-AC",
            seaterPreference = 6L,
            studyEnvironment = "Group",
            sleepSchedule = "Night Owl",
            cleanlinessLevel = "Moderate",
            bio = "Enjoys late-night group study and weekend cricket.",
            active = true
        ),
        RoommateProfile(
            id = "peer_ananya",
            userId = "peer_ananya",
            displayName = "Ananya R.",
            gender = "Girls",
            program = "B.Tech AI & ML - Year 2",
            acPreference = "AC",
            seaterPreference = 2L,
            studyEnvironment = "Silent",
            sleepSchedule = "Early Bird",
            cleanlinessLevel = "High",
            bio = "Focused on research internships, tidy room routine, early morning runner.",
            active = true
        ),
        RoommateProfile(
            id = "peer_diya",
            userId = "peer_diya",
            displayName = "Diya P.",
            gender = "Girls",
            program = "B.Des Product - Year 3",
            acPreference = "Non-AC",
            seaterPreference = 4L,
            studyEnvironment = "Moderate",
            sleepSchedule = "Balanced",
            cleanlinessLevel = "High",
            bio = "Design studio projects, neat workspace, respects quiet hours.",
            active = true
        ),
        RoommateProfile(
            id = "peer_sneha",
            userId = "peer_sneha",
            displayName = "Sneha V.",
            gender = "Girls",
            program = "MBA Finance - Year 1",
            acPreference = "Non-AC",
            seaterPreference = 6L,
            studyEnvironment = "Group",
            sleepSchedule = "Night Owl",
            cleanlinessLevel = "Moderate",
            bio = "Case study prep in evenings, friendly and collaborative.",
            active = true
        )
    )

    val policyKnowledgeBase: List<HostelPolicyDoc> = listOf(
        HostelPolicyDoc(
            id = "pol_allocation",
            title = "AI Room Recommendation & Manual Admin Approval Policy",
            category = "Allocation",
            keywords = listOf("allocation", "approve", "admin", "smartmatch", "ai", "bed", "status", "pending", "waitlist", "contract", "lock"),
            content = "Every hostel block has 10 floors with 25 rooms per floor (250 rooms/block; numbered 101–125 on Floor 1 up to 1001–1025 on Floor 10). Residential rooms are allotted on a first-come, first-served annual academic session contract, and once a cooling/room choice (AC vs Air-Cooled) is finalized it locks for the session. SmartMatch AI never recommends full rooms, and all recommendations require manual Hostel Administrator bed verification."
        ),
        HostelPolicyDoc(
            id = "pol_alternatives",
            title = "Exact Match Unavailable & Waitlist Policy",
            category = "Allocation",
            keywords = listOf("alternative", "unavailable", "full", "waitlist", "1-seater", "4-seater", "6-seater", "ac", "non-ac"),
            content = "When an exact room category on a requested floor has zero available beds, SmartMatch AI automatically surfaces the closest available alternatives across compatible floors and hostels and explains the differences (floor proximity, AC vs Air-Cooled, or seater count). If no rooms match hard constraints, the student joins the priority Waiting List for admin review."
        ),
        HostelPolicyDoc(
            id = "pol_room_types_fees",
            title = "Standard Rooms, Studio Apartments, Fees, Mess & Electricity",
            category = "Fees & Room Types",
            keywords = listOf("standard", "apartment", "studio", "famms", "fee", "fees", "cost", "mess", "electricity", "meter", "ac", "non-ac", "air-cooled", "1-seater", "2-seater", "3-seater", "4-seater", "laundry", "edb", "early"),
            content = "Annual hostel session fees (~10 months): Standard Rooms (Attached Washroom) — 1-Seater AC INR 1,53,000; 2-Seater Air-Cooled INR 1,13,000 / AC INR 1,33,000; 3-Seater Air-Cooled INR 98,000 / AC INR 1,13,000; 4-Seater Air-Cooled INR 83,000 / AC INR 93,000–1,03,000; 5–8 Seater Air-Cooled INR 70,000 / AC INR 80,000. Studio Apartments (AC, Floor 10) — 1-Seater INR 1,90,000; 2-Seater INR 1,40,000; 3-Seater INR 1,20,000; 4-Seater INR 1,00,000. Early Decision Benefit offers INR 7,000–10,000 off. Rooms include bed (without mattress), study table, chair, almirah, geyser, and a free electricity unit quota (extra units split equally among roommates). Mess is billed separately: Basic Mess (3 meals) ~INR 30,000–44,000/yr, Standard Mess (4 meals) ~INR 40,000–48,000/yr, À la carte ~INR 50,000/yr (North/South/Eastern/Gujarati/Rajasthani/Haryanvi menus). Optional Laundry ~INR 5,400/yr (~70 clothes/month)."
        ),
        HostelPolicyDoc(
            id = "pol_curfew_security",
            title = "RFID Biometric Turnstiles, Curfew & Digital Leave Policy",
            category = "Safety & Curfew",
            keywords = listOf("curfew", "timing", "entry", "gate", "biometric", "rfid", "turnstile", "cctv", "late", "night", "outpass", "leave", "security", "warden"),
            content = "Hostel blocks are secured 24x7 with RFID biometric turnstile gates, smart cards, CCTV surveillance, and on-site block wardens. Boys Hostels (BH-13, BH-14, BH-15) enforce evening check-in by 10:30 PM on weekdays, while Girls Hostels (GH-6, GH-7, GH-8) enforce check-in by 9:30 PM. Out-station and overnight leaves require portal applications verified by parents/guardians."
        ),
        HostelPolicyDoc(
            id = "pol_conduct_rules",
            title = "Disciplinary Code, Guest Rules & Prohibited Appliances",
            category = "Discipline",
            keywords = listOf("ragging", "alcohol", "smoking", "rules", "discipline", "prohibited", "heater", "kettle", "induction", "appliances", "visitor", "guest"),
            content = "Strict zero-tolerance policy toward ragging, alcohol, smoking, and behavioral misconduct. Unauthorized outsiders or unregistered guests are strictly prohibited from staying overnight in student rooms. High-wattage electrical appliances (induction cooktops, room heaters) are prohibited for fire safety."
        ),
        HostelPolicyDoc(
            id = "pol_campus_facilities",
            title = "24x7 Hospital, Ambulance, Laundry, Tuck Shops & Sports Zones",
            category = "Facilities",
            keywords = listOf("facility", "facilities", "wifi", "mess", "food", "tuck", "photostat", "printing", "laundry", "gym", "swimming", "sports", "medical", "hospital", "ambulance", "unimall", "library", "tv"),
            content = "Every hostel block offers campus-wide Wi-Fi, 24-hour water & power backup, TV rooms, study rooms, tuck shops, printing kiosks, and optional laundry service (~INR 5,400/yr for ~70 clothes/month). Students have walking access to shopping complexes (Uni-Mall), indoor/outdoor sports zones, swimming pools, gyms, and the on-campus university hospital with 24x7 medical care and ambulance services."
        ),
        HostelPolicyDoc(
            id = "pol_room_change",
            title = "Room Change & Academic Session Lock-in Policy",
            category = "Transfers",
            keywords = listOf("change", "swap", "transfer", "floor", "medical", "request", "lock"),
            content = "Once a cooling/room category (AC vs Air-Cooled) is opted for and allotted for the academic session, it is normally locked for the session. Students with compelling medical or compatibility needs may submit a Room Change Request from their Student Dashboard for manual Admin review."
        ),
        HostelPolicyDoc(
            id = "pol_roommate",
            title = "Roommate Compatibility, Quiet Zones & Floor Numbering",
            category = "Roommates",
            keywords = listOf("roommate", "compatibility", "sleep", "study", "cleanliness", "quiet", "noise", "floor", "101", "1001"),
            content = "Each hostel spans 10 floors with 25 rooms per floor: Floor 1 (101–125), Floor 2 (201–225), ..., Floor 9 (901–925), Floor 10 Studio Apartments (1001–1025). Quiet study floors (3, 4, 6, 8–10) observe silence after 10:00 PM. Roommate compatibility ranks Study Environment, Sleep Schedule, Cleanliness, and climate/seater alignment."
        )
    )
}
