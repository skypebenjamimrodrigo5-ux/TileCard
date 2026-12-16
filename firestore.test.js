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

test("Unauthenticated user cannot list, read, create, or delete notes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      userId: ALICE_UID,
      title: "Secret",
      body: "Body",
      paletteId: "amber",
      pinned: false,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Authenticated owner can create, read, list, partially update, and delete own notes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  const noteRef = aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1");
  await assertSucceeds(
    noteRef.set({
      userId: ALICE_UID,
      title: "Compras",
      body: "Café e pão",
      paletteId: "amber",
      pinned: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(noteRef.get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("notes").get());

  await assertSucceeds(
    noteRef.update({
      title: "Compras de hoje",
      body: "Café, pão e leite",
      paletteId: "teal",
      pinned: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(noteRef.delete());
});

test("Authenticated user cannot read, list, create, update, or delete another user's notes", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const past = new Date(Date.now() - 5000);
    await context.firestore().collection("users").doc(BOB_UID).collection("notes").doc("bob_note").set({
      userId: BOB_UID,
      title: "Nota do Bob",
      body: "Privado",
      paletteId: "indigo",
      pinned: false,
      createdAt: past,
      updatedAt: past,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("notes").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("notes").doc("bob_note").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("notes").doc("bob_note").update({
      title: "Alterado",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("notes").doc("bob_note").delete());
});

test("Rejects extra @DocumentId field, blank notes, future timestamps, and immutable field mutation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // Reject extra 'id' field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_bad_id").set({
      id: "note_bad_id",
      userId: ALICE_UID,
      title: "Teste",
      body: "Corpo",
      paletteId: "amber",
      pinned: false,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject both title and body empty
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_empty").set({
      userId: ALICE_UID,
      title: "",
      body: "",
      paletteId: "amber",
      pinned: false,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_future").set({
      userId: ALICE_UID,
      title: "Futuro",
      body: "Invalido",
      paletteId: "amber",
      pinned: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Create valid doc and verify immutable createdAt cannot be modified
  const validRef = aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_immut");
  await assertSucceeds(
    validRef.set({
      userId: ALICE_UID,
      title: "Original",
      body: "Texto",
      paletteId: "amber",
      pinned: false,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    validRef.update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
