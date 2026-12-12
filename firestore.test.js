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

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, nowMs) {
  const ts = new Date(nowMs - 1000);
  return {
    userId: uid,
    displayName: "مهران",
    coins: 0,
    totalCoins: 0,
    diamonds: 0,
    totalDiamondsFound: 0,
    totalTaps: 0,
    totalCrits: 0,
    tapsSinceLastSkin: 0,
    energy: 120,
    lastEnergyRefillMs: nowMs - 1000,
    equippedSkinId: "skin_001",
    unlockedSkinIds: ["skin_001"],
    upgradeLevels: { tap_power: 0 },
    claimedAchievementIds: [],
    dailyStreak: 0,
    lastDailyClaimDate: "",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validLeaderboard(uid, nowMs) {
  const ts = new Date(nowMs - 1000);
  return {
    userId: uid,
    displayName: "مهران",
    equippedSkinId: "skin_001",
    coins: 500,
    totalCoins: 1500,
    diamonds: 3,
    unlockedSkinsCount: 2,
    totalTaps: 200,
    updatedAt: ts,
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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write users or leaderboard", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = Date.now();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, now)));
  await assertFails(unauthDb.collection("leaderboard").get());
  await assertFails(
    unauthDb.collection("leaderboard").doc(ALICE_UID).set(validLeaderboard(ALICE_UID, now))
  );
});

test("Authenticated owner can create and partially update their own profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = Date.now();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, now))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 120,
      totalCoins: 120,
      totalTaps: 40,
      energy: 80,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Reject immutable createdAt overwrite
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 100),
    })
  );
  // Reject negative coins
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: -10,
      updatedAt: new Date(Date.now() - 100),
    })
  );
  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 10,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation: Alice cannot read or modify Bob's profile or leaderboard", async () => {
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = Date.now();

  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).set(validProfile(BOB_UID, now))
  );
  await assertSucceeds(
    bobDb.collection("leaderboard").doc(BOB_UID).set(validLeaderboard(BOB_UID, now))
  );

  // Alice cannot read or write Bob's private profile
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      coins: 999999,
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(aliceDb.collection("users").get());

  // Alice CAN read public leaderboard, but CANNOT write Bob's leaderboard entry
  await assertSucceeds(aliceDb.collection("leaderboard").orderBy("totalCoins", "desc").limit(50).get());
  await assertFails(
    aliceDb.collection("leaderboard").doc(BOB_UID).update({
      totalCoins: 0,
      updatedAt: new Date(Date.now() - 100),
    })
  );
});
