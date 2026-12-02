const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const ADMIN_UID = "admin_789";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

test("Unauthenticated users are denied reads and writes across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("members").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("members")
      .doc("mem_1")
      .set({
        userId: ALICE_UID,
        nia: "22119-001",
        fullName: "Raka Pratama",
        gender: "Putra",
        className: "Kelas 5",
        regu: "Meong Congkok",
        roleInRegu: "Pinru",
        status: "Aktif",
        qrCode: "BARISTAMA:22119-001",
        createdAt: past,
        updatedAt: past,
      })
  );
});

test("UserWorkspace and ScoutMember Kotlin-mirrored create, list, and partial update succeed for owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Pembina Kencana",
      email: "pembina@example.com",
      workspaceInitialized: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("members")
      .doc("mem_1")
      .set({
        userId: ALICE_UID,
        nia: "22119-001",
        fullName: "Raka Pratama",
        gender: "Putra",
        birthPlace: "Bandung",
        birthDate: "2015-04-12",
        className: "Kelas 5",
        regu: "Meong Congkok",
        roleInRegu: "Pinru",
        address: "Jl. Kencana Indah No. 12",
        parentName: "Budi Pratama",
        parentPhone: "081234567890",
        joinDate: "2024-07-15",
        status: "Aktif",
        qrCode: "BARISTAMA:22119-001",
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("members").get()
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("members")
      .doc("mem_1")
      .update({
        roleInRegu: "Wapinru",
        updatedAt: updated,
      })
  );

  // Reject @DocumentId "id" injection on create
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("members")
      .doc("mem_2")
      .set({
        id: "mem_2",
        userId: ALICE_UID,
        nia: "22119-002",
        fullName: "Siti Aisyah",
        gender: "Putri",
        className: "Kelas 5",
        regu: "Bougenville",
        roleInRegu: "Pinru",
        status: "Aktif",
        qrCode: "BARISTAMA:22119-002",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject immutable createdAt modification on update
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("members")
      .doc("mem_1")
      .update({
        createdAt: updated,
        updatedAt: updated,
      })
  );

  // Reject shadow field injection
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("members")
      .doc("mem_1")
      .update({
        isVerified: true,
        updatedAt: updated,
      })
  );

  // Reject future timestamp tampering
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("members")
      .doc("mem_3")
      .set({
        userId: ALICE_UID,
        nia: "22119-003",
        fullName: "Bagas Putra",
        gender: "Putra",
        className: "Kelas 4",
        regu: "Meong Congkok",
        roleInRegu: "Anggota",
        status: "Aktif",
        qrCode: "BARISTAMA:22119-003",
        createdAt: new Date(Date.now() + 60000),
        updatedAt: new Date(Date.now() + 60000),
      })
  );
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's data", async () => {
  const past = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      workspaceInitialized: true,
      createdAt: past,
      updatedAt: past,
    });
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("members")
      .doc("mem_1")
      .set({
        userId: ALICE_UID,
        nia: "22119-001",
        fullName: "Raka Pratama",
        gender: "Putra",
        className: "Kelas 5",
        regu: "Meong Congkok",
        roleInRegu: "Pinru",
        status: "Aktif",
        qrCode: "BARISTAMA:22119-001",
        createdAt: past,
        updatedAt: past,
      });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("members").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("members")
      .doc("mem_1")
      .update({ fullName: "Hijacked", updatedAt: new Date(Date.now() - 1000) })
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("members")
      .doc("mem_1")
      .delete()
  );
});

test("Email spoofing test: unverified admin email is rejected, verified admin succeeds", async () => {
  const past = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context
      .firestore()
      .collection("users")
      .doc(ALICE_UID)
      .collection("announcements")
      .doc("ann_1")
      .set({
        userId: ALICE_UID,
        title: "Latihan Mingguan",
        body: "Hadir pukul 14.00",
        author: "Pembina",
        date: "2026-12-05",
        pinned: true,
        createdAt: past,
        updatedAt: past,
      });
  });

  const spoofedDb = testEnv
    .authenticatedContext("spoof_uid", {
      email: "InsanBarjui@gmail.com",
      email_verified: false,
    })
    .firestore();
  await assertFails(
    spoofedDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("announcements")
      .doc("ann_1")
      .get()
  );

  const verifiedAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "InsanBarjui@gmail.com",
      email_verified: true,
    })
    .firestore();
  await assertSucceeds(
    verifiedAdminDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("announcements")
      .doc("ann_1")
      .get()
  );
});

test("All secondary collections accept valid Kotlin payloads and enforce constraints", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const base = aliceDb.collection("users").doc(ALICE_UID);
  const past = new Date(Date.now() - 3000);

  await assertSucceeds(
    base.collection("staffAccounts").doc("st_1").set({
      userId: ALICE_UID,
      username: "pembina1",
      pinCode: "1234",
      fullName: "Kak Andi",
      role: "PEMBINA",
      active: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    base.collection("attendanceSessions").doc("ses_1").set({
      userId: ALICE_UID,
      date: "2026-12-01",
      topic: "Semaphore & Tali Temali",
      reguFilter: "Semua",
      classFilter: "Semua",
      createdBy: "Kak Andi",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    base.collection("attendanceRecords").doc("rec_1").set({
      userId: ALICE_UID,
      sessionId: "ses_1",
      memberId: "mem_1",
      date: "2026-12-01",
      status: "HADIR",
      note: "",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    base.collection("learningMaterials").doc("mat_1").set({
      userId: ALICE_UID,
      title: "Dasa Darma Pramuka",
      category: "A. Pengetahuan Kepramukaan",
      description: "Sepuluh pedoman moral anggota Pramuka",
      objectives: "Memahami dan mengamalkan Dasa Darma",
      content: "1. Takwa kepada Tuhan Yang Maha Esa...",
      completed: false,
      createdBy: "Kak Andi",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    base.collection("quizQuestions").doc("q_1").set({
      userId: ALICE_UID,
      category: "Pengetahuan kepramukaan",
      questionType: "Pilihan Ganda",
      prompt: "Siapakah Bapak Pandu Dunia?",
      options: ["Baden-Powell", "Sri Sultan HB IX", "Ki Hajar Dewantara", "Soedirman"],
      correctAnswer: "Baden-Powell",
      explanation: "Robert Baden-Powell mendirikan gerakan kepanduan pada 1907.",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    base.collection("quizAttempts").doc("qa_1").set({
      userId: ALICE_UID,
      participantName: "Raka Pratama",
      category: "Pengetahuan kepramukaan",
      score: 90,
      totalQuestions: 10,
      durationSeconds: 120,
      createdAt: past,
    })
  );

  await assertSucceeds(
    base.collection("agendaEvents").doc("ag_1").set({
      userId: ALICE_UID,
      title: "Latihan Rutin Jumat",
      category: "Latihan rutin",
      date: "2026-12-04",
      time: "14:00 - 16:00",
      location: "Lapangan SDN Kencana Indah 02",
      picName: "Kak Andi",
      status: "Terjadwal",
      reminderEnabled: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    base.collection("assessments").doc("as_1").set({
      userId: ALICE_UID,
      memberId: "mem_1",
      date: "2026-12-01",
      periodLabel: "Semester Ganjil 2026",
      characterScores: { Kedisiplinan: 4, "Tanggung jawab": 3 },
      knowledgeScores: { "Pengetahuan kepramukaan": 4 },
      skillScores: { Semaphore: 3, Morse: 4 },
      averageScore: 3.6,
      coachNotes: "Sangat aktif dan disiplin",
      evaluatorName: "Kak Andi",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    base.collection("achievements").doc("ach_1").set({
      userId: ALICE_UID,
      title: "Juara 1 Lomba PBB",
      level: "Kwartir Ranting Rancaekek",
      date: "2026-10-18",
      participantOrRegu: "Regu Meong Congkok",
      competitionCategory: "PBB & Yel-Yel",
      rank: "Juara 1",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    base.collection("inventoryItems").doc("inv_1").set({
      userId: ALICE_UID,
      name: "Tenda Regu Kapasitas 8",
      category: "Perlengkapan perkemahan",
      quantity: 4,
      availableQty: 4,
      condition: "Baik",
      storageLocation: "Gudang Pramuka Gudep 22.119",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    base.collection("inventoryTransactions").doc("tx_1").set({
      userId: ALICE_UID,
      itemId: "inv_1",
      itemName: "Tenda Regu Kapasitas 8",
      txType: "PINJAM",
      quantity: 1,
      borrowerOrNote: "Regu Meong Congkok",
      date: "2026-12-01",
      createdAt: past,
    })
  );

  await assertSucceeds(
    base.collection("galleryPhotos").doc("gal_1").set({
      userId: ALICE_UID,
      title: "Latihan Pioneering",
      date: "2026-11-20",
      category: "Latihan rutin",
      presetKey: "activity",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject inventory item where availableQty > quantity
  await assertFails(
    base.collection("inventoryItems").doc("inv_bad").set({
      userId: ALICE_UID,
      name: "Kompas Bidik",
      category: "Perlengkapan latihan",
      quantity: 2,
      availableQty: 5,
      condition: "Baik",
      storageLocation: "Lemari Alat",
      createdAt: past,
      updatedAt: past,
    })
  );
});
