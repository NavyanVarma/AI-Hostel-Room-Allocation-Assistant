const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_1";
const BOB_UID = "bob_student_2";
const ADMIN_UID = "admin_warden_1";
const ADMIN_EMAIL = "dunnanikhitha15@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedAdminContext() {
  return testEnv.authenticatedContext("spoof_1", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("hostels").get());
  await assertFails(unauth.collection("rooms").get());
  await assertFails(unauth.collection("applications").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauth.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice",
      email: "alice@lpu.in",
      gender: "Girls",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Student profile PII isolation and partial updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice Sharma",
      email: "alice@example.edu",
      phone: "+91-9800000001",
      registrationId: "12304567",
      gender: "Girls",
      program: "B.Tech CSE - Year 2",
      department: "Computer Science & Engineering",
      year: "2nd Year",
      bio: "Honors student interested in distributed systems and quiet evening study.",
      studyEnvironment: "Silent",
      sleepSchedule: "Early Bird",
      cleanlinessLevel: "High",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      department: "School of Computer Science",
      year: "3rd Year",
      bio: "Updated bio for hostel roommate and student profile.",
      studyEnvironment: "Moderate",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Oversized bio (>300 chars) is rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "x".repeat(301),
      updatedAt: new Date(Date.now() - 900),
    })
  );

  // Immutable createdAt cannot be overwritten
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot read or list Alice's PII profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
});

test("Roommate profiles allow active discovery but block cross-user edits", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("roommateProfiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice S.",
      gender: "Girls",
      program: "B.Tech CSE",
      acPreference: "AC",
      seaterPreference: 2,
      studyEnvironment: "Silent",
      sleepSchedule: "Early Bird",
      cleanlinessLevel: "High",
      bio: "Quiet coder, loves tidy desk.",
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("roommateProfiles").where("active", "==", true).get()
  );
  await assertFails(bobDb.collection("roommateProfiles").get());
  await assertFails(
    bobDb.collection("roommateProfiles").doc(ALICE_UID).update({
      bio: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Hostels and rooms readable by students, writable only by verified admin", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = adminContext().firestore();
  const spoofDb = spoofedAdminContext().firestore();
  const now = new Date(Date.now() - 2000);

  const hostelPayload = {
    code: "BH-13",
    name: "Boys Hostel 13 (BH-13)",
    category: "Boys",
    wardenName: "Dr. R. K. Verma",
    wardenPhone: "+91-1824-510-130",
    location: "North Campus Zone B",
    totalRooms: 120,
    availableRooms: 18,
    totalBeds: 360,
    availableBeds: 34,
    facilities: ["High-Speed Wi-Fi", "24x7 Power Backup", "Study Hall"],
    rules: ["Biometric entry by 10:30 PM"],
    roomCategories: ["AC 2-Seater", "Non-AC 4-Seater"],
    imageKey: "boys",
    updatedAt: now,
  };

  await assertFails(aliceDb.collection("hostels").doc("bh_13").set(hostelPayload));
  await assertFails(spoofDb.collection("hostels").doc("bh_13").set(hostelPayload));
  await assertSucceeds(adminDb.collection("hostels").doc("bh_13").set(hostelPayload));
  await assertSucceeds(aliceDb.collection("hostels").get());

  const roomPayload = {
    hostelId: "bh_13",
    hostelCode: "BH-13",
    hostelName: "Boys Hostel 13 (BH-13)",
    category: "Boys",
    roomNumber: "304",
    floor: 3,
    acType: "AC",
    seater: 2,
    totalBeds: 2,
    occupiedBeds: 1,
    availableBeds: 1,
    facilities: ["AC", "Attached Washroom", "Study Desk"],
    quietZone: true,
    monthlyFee: 9500,
    status: "available",
    updatedAt: now,
  };

  await assertFails(aliceDb.collection("rooms").doc("bh13_304").set(roomPayload));
  await assertSucceeds(adminDb.collection("rooms").doc("bh13_304").set(roomPayload));
  await assertSucceeds(aliceDb.collection("rooms").get());
});

test("Applications enforce student isolation, forbid self-approval, and permit admin approval + room change request", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = adminContext().firestore();
  const created = new Date(Date.now() - 5000);

  const validApp = {
    userId: ALICE_UID,
    studentName: "Alice Sharma",
    studentEmail: "alice@example.edu",
    registrationId: "12304567",
    gender: "Girls",
    acPreference: "AC",
    seaterPreference: 2,
    preferredFloor: 2,
    studyEnvironment: "Silent",
    sleepSchedule: "Early Bird",
    cleanlinessLevel: "High",
    roommatePreference: "Quiet engineering student",
    specialRequirements: "Near study hall",
    recommendedRoomId: "gh6_204",
    recommendedHostelCode: "GH-6",
    recommendedRoomNumber: "204",
    matchScore: 94,
    aiExplanation: "Exact match on AC 2-seater, Floor 2, and quiet zone.",
    matchTier: "exact",
    alternativeNote: "",
    status: "pending_review",
    assignedRoomId: "",
    assignedHostelCode: "",
    assignedRoomNumber: "",
    assignedBedNumber: "",
    adminNotes: "",
    reviewedBy: "",
    createdAt: created,
    updatedAt: created,
  };

  // Student cannot self-approve
  await assertFails(
    aliceDb.collection("applications").doc("app_bad").set({
      ...validApp,
      status: "approved",
      assignedRoomId: "gh6_204",
    })
  );

  // Student creates pending application
  await assertSucceeds(
    aliceDb.collection("applications").doc("app_1").set(validApp)
  );

  // Student can query own applications, cannot list all unfiltered
  await assertSucceeds(
    aliceDb.collection("applications").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("applications").get());
  await assertFails(bobDb.collection("applications").doc("app_1").get());

  // Admin approves and assigns bed
  await assertSucceeds(
    adminDb.collection("applications").doc("app_1").update({
      status: "approved",
      assignedRoomId: "gh6_204",
      assignedHostelCode: "GH-6",
      assignedRoomNumber: "204",
      assignedBedNumber: "Bed-B",
      adminNotes: "Verified student ID and confirmed Bed-B.",
      reviewedBy: ADMIN_EMAIL,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Student can submit room change request on approved allocation
  await assertSucceeds(
    aliceDb.collection("applications").doc("app_1").update({
      status: "change_requested",
      specialRequirements: "Requesting lower floor due to knee injury.",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Student cannot modify assignedRoomId
  await assertFails(
    aliceDb.collection("applications").doc("app_1").update({
      assignedRoomId: "gh6_101",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Admin writes audit log
  await assertSucceeds(
    adminDb.collection("auditLogs").doc("log_1").set({
      adminUid: ADMIN_UID,
      adminEmail: ADMIN_EMAIL,
      action: "APPROVED_ALLOCATION",
      applicationId: "app_1",
      targetUserId: ALICE_UID,
      details: "Assigned GH-6 Room 204 Bed-B",
      createdAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(aliceDb.collection("auditLogs").get());
});

test("Notifications scoped to owner and admin", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = adminContext().firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    adminDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("notifications")
      .doc("notif_1")
      .set({
        title: "Room Approved",
        message: "You have been allocated GH-6 Room 204 Bed-B.",
        category: "allocation",
        read: false,
        createdAt: now,
        updatedAt: now,
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").get()
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("notifications")
      .doc("notif_1")
      .update({
        read: true,
        updatedAt: new Date(Date.now() - 500),
      })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("notifications").get()
  );
});

test("Warden can update room inventory, list students, and log room updates while students are blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = adminContext().firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice Sharma",
      email: "alice@example.edu",
      gender: "Girls",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Admin can list all students; Alice cannot
  await assertSucceeds(adminDb.collection("users").get());
  await assertFails(aliceDb.collection("users").get());

  // Admin creates and updates room status to maintenance
  await assertSucceeds(
    adminDb.collection("rooms").doc("bh13_101").set({
      hostelId: "bh_13",
      hostelCode: "BH-13",
      hostelName: "Boys Hostel 13 (BH-13)",
      category: "Boys",
      roomNumber: "101",
      floor: 1,
      acType: "Non-AC",
      seater: 6,
      totalBeds: 6,
      occupiedBeds: 2,
      availableBeds: 4,
      facilities: ["Air-Cooled"],
      quietZone: false,
      monthlyFee: 7000,
      status: "available",
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("rooms").doc("bh13_101").update({
      occupiedBeds: 2,
      availableBeds: 0,
      status: "maintenance",
      quietZone: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Student cannot update room status
  await assertFails(
    aliceDb.collection("rooms").doc("bh13_101").update({
      status: "available",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Admin writes room update audit log with empty applicationId/targetUserId
  await assertSucceeds(
    adminDb.collection("auditLogs").doc("log_room_1").set({
      adminUid: ADMIN_UID,
      adminEmail: ADMIN_EMAIL,
      action: "ROOM_INVENTORY_UPDATED",
      applicationId: "",
      targetUserId: "",
      details: "Updated BH-13 Rm 101: maintenance (2/6 occupied, QuietZone=true)",
      createdAt: new Date(Date.now() - 300),
    })
  );
});

test("Warden approve and reject transaction payloads pass rules for unseeded rooms and audit logs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = adminContext().firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("applications").doc("app_tx_1").set({
      userId: ALICE_UID,
      studentName: "Alice Sharma",
      studentEmail: "alice@example.edu",
      registrationId: "12304567",
      gender: "Girls",
      acPreference: "AC",
      seaterPreference: 2,
      preferredFloor: 2,
      recommendedRoomId: "gh6_204",
      recommendedHostelCode: "GH-6",
      recommendedRoomNumber: "204",
      matchScore: 95,
      matchTier: "exact",
      status: "pending_review",
      assignedRoomId: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Admin creates previously unseeded room during approval + updates application + notifies + audits
  await assertSucceeds(
    adminDb.collection("rooms").doc("gh6_204").set({
      hostelId: "gh_6",
      hostelCode: "GH-6",
      hostelName: "Girls Hostel 6 (GH-6)",
      category: "Girls",
      roomNumber: "204",
      floor: 2,
      acType: "AC",
      seater: 2,
      totalBeds: 2,
      occupiedBeds: 1,
      availableBeds: 1,
      facilities: ["AC"],
      quietZone: false,
      monthlyFee: 13300,
      status: "available",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    adminDb.collection("applications").doc("app_tx_1").update({
      status: "approved",
      assignedRoomId: "gh6_204",
      assignedHostelCode: "GH-6",
      assignedRoomNumber: "204",
      assignedBedNumber: "Bed-A",
      adminNotes: "Confirmed by Warden",
      reviewedBy: ADMIN_EMAIL,
      updatedAt: new Date(Date.now() - 900),
    })
  );

  // Admin rejects and releases bed back
  await assertSucceeds(
    adminDb.collection("rooms").doc("gh6_204").update({
      occupiedBeds: 0,
      availableBeds: 2,
      status: "available",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertSucceeds(
    adminDb.collection("applications").doc("app_tx_1").update({
      status: "rejected",
      assignedRoomId: "",
      assignedHostelCode: "",
      assignedRoomNumber: "",
      assignedBedNumber: "",
      adminNotes: "Fee clearance pending",
      reviewedBy: ADMIN_EMAIL,
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertSucceeds(
    adminDb.collection("auditLogs").doc("log_rej_1").set({
      adminUid: ADMIN_UID,
      adminEmail: ADMIN_EMAIL,
      action: "REJECTED_APPLICATION",
      applicationId: "app_tx_1",
      targetUserId: ALICE_UID,
      details: "Declined request for Alice Sharma: Fee clearance pending",
      createdAt: new Date(Date.now() - 200),
    })
  );
});


