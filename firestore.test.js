const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_analyst_01";
const BOB_UID = "bob_analyst_02";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProgress(uid, overrides = {}) {
  const past = new Date(Date.now() - 2000);
  return {
    userId: uid,
    bestScore: 950,
    bestStreak: 6,
    totalGames: 3,
    totalAnswered: 24,
    totalCorrect: 19,
    campaignsCompleted: 1,
    unlockedEndings: ["END_OC_ACCORD"],
    timerEnabled: true,
    hapticsEnabled: true,
    darkTheme: true,
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users are denied all access", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProgress(ALICE_UID)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("theaters").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("history").get());
});

test("Owner can create, read, and partially update UserProgressDoc; extra/invalid fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(ref.set(validProgress(ALICE_UID)));
  await assertSucceeds(ref.get());

  // Valid partial update (preserves createdAt and userId)
  await assertSucceeds(ref.update({
    bestScore: 1200,
    unlockedEndings: ["END_OC_ACCORD", "END_PZ_COMPACT"],
    updatedAt: new Date(Date.now() - 500),
  }));

  // Reject ghost field injection
  await assertFails(ref.update({
    isAdmin: true,
    updatedAt: new Date(Date.now() - 500),
  }));

  // Reject createdAt mutation
  await assertFails(ref.update({
    createdAt: new Date(Date.now() - 100),
    updatedAt: new Date(Date.now() - 100),
  }));

  // Reject future timestamp
  await assertFails(ref.update({
    updatedAt: new Date(Date.now() + 60000),
  }));

  // Reject impossible score / totalCorrect > totalAnswered
  await assertFails(ref.update({
    totalAnswered: 5,
    totalCorrect: 10,
    updatedAt: new Date(Date.now() - 500),
  }));
});

test("Cross-user access to profile, theaters, and history is denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProgress(ALICE_UID)));

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ bestScore: 9999, updatedAt: new Date(Date.now() - 500) }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).delete());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("theaters").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("history").get());
});

test("Theater mastery validates theaterCode allowlist and bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const tRef = aliceDb.collection("users").doc(ALICE_UID).collection("theaters").doc("CYB");
  const past = new Date(Date.now() - 2000);

  await assertSucceeds(tRef.set({
    theaterCode: "CYB",
    answered: 6,
    correct: 5,
    createdAt: past,
    updatedAt: past,
  }));

  await assertSucceeds(tRef.update({
    answered: 12,
    correct: 10,
    updatedAt: new Date(Date.now() - 500),
  }));

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("theaters").get());

  // Invalid theater code rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("theaters").doc("INVALID").set({
      theaterCode: "INVALID",
      answered: 1,
      correct: 1,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Mission history supports create/list/delete and rejects updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const hRef = aliceDb.collection("users").doc(ALICE_UID).collection("history").doc("run_01");
  const past = new Date(Date.now() - 1000);

  await assertSucceeds(hRef.set({
    sessionType: "CAMPAIGN",
    title: "Operation Chokepoint",
    outcome: "The Resilient Accord",
    score: 1420,
    detailSummary: "COALITION → DIPLOMACY → ACCORD",
    createdAt: past,
  }));

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("history")
      .orderBy("createdAt", "desc")
      .limit(20)
      .get()
  );

  // History entries are immutable
  await assertFails(hRef.update({ score: 999999 }));

  // Owner can clear history
  await assertSucceeds(hRef.delete());

  // Reject invalid sessionType or extra @DocumentId field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("history").doc("run_02").set({
      id: "run_02",
      sessionType: "QUIZ",
      title: "Global Briefing",
      outcome: "Lead Analyst",
      score: 600,
      detailSummary: "6/8 correct",
      createdAt: past,
    })
  );
});
