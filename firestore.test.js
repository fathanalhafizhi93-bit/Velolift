const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require('@firebase/rules-unit-testing');
const { test, before, after, beforeEach } = require('node:test');
const fs = require('node:fs');

const PROJECT_ID = 'gen-lang-client-0024790154';
const [EMULATOR_HOST, EMULATOR_PORT_STR] = (process.env.FIRESTORE_EMULATOR_HOST || '127.0.0.1:8085').split(':');
const EMULATOR_PORT = parseInt(EMULATOR_PORT_STR, 10);

let testEnv;

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules: fs.readFileSync('firestore.rules', 'utf8'),
      host: EMULATOR_HOST,
      port: EMULATOR_PORT,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function dbFor(uid, emailVerified = true) {
  return testEnv
    .authenticatedContext(uid, { email: `${uid}@example.com`, email_verified: emailVerified })
    .firestore();
}

function nowMinus1s() {
  return new Date(Date.now() - 1000);
}

test('unauthenticated users cannot read or write user profiles or schedules', async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.doc('users/userA').get());
  await assertFails(
    unauthDb.doc('users/userA').set({
      userId: 'userA',
      displayName: 'Atlet',
      email: 'a@example.com',
      defaultRingtoneId: 'builtin_athletic_bell',
      restRingtoneId: 'builtin_kettlebell_chime',
      volume: 0.85,
      notificationsEnabled: false,
      snoozeMinutes: 5,
      autoStartRestTimer: true,
      createdAt: nowMinus1s(),
      updatedAt: nowMinus1s(),
    })
  );
  await assertFails(unauthDb.collection('users/userA/schedules').get());
});

test('owner can create and update profile while cross-user access is denied', async () => {
  const dbA = dbFor('userA');
  const dbB = dbFor('userB');
  const ts = nowMinus1s();

  await assertSucceeds(
    dbA.doc('users/userA').set({
      userId: 'userA',
      displayName: 'Fathan',
      email: 'fathan@example.com',
      defaultRingtoneId: 'builtin_athletic_bell',
      restRingtoneId: 'builtin_kettlebell_chime',
      volume: 0.85,
      notificationsEnabled: false,
      snoozeMinutes: 5,
      autoStartRestTimer: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(dbA.doc('users/userA').get());
  await assertFails(dbB.doc('users/userA').get());
  await assertFails(
    dbB.doc('users/userA').update({ displayName: 'Hijacked', updatedAt: nowMinus1s() })
  );

  await assertSucceeds(
    dbA.doc('users/userA').update({
      displayName: 'Fathan Pro',
      volume: 0.9,
      updatedAt: nowMinus1s(),
    })
  );

  // Immutable userId cannot be altered
  await assertFails(
    dbA.doc('users/userA').update({
      userId: 'userB',
      updatedAt: nowMinus1s(),
    })
  );
});

test('owner can manage schedules, workoutLogs, and ringtones matching Kotlin queries', async () => {
  const dbA = dbFor('userA');
  const dbB = dbFor('userB');
  const ts = nowMinus1s();

  // Schedule create + query
  await assertSucceeds(
    dbA.doc('users/userA/schedules/mon').set({
      userId: 'userA',
      dayKey: 'mon',
      isGymDay: true,
      alarmEnabled: true,
      alarmTime: '06:30',
      focusTitle: 'Upper Push',
      ringtoneId: 'default',
      exercises: [],
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    dbA.collection('users/userA/schedules').where('userId', '==', 'userA').get()
  );
  await assertFails(
    dbB.collection('users/userA/schedules').where('userId', '==', 'userA').get()
  );

  // WorkoutLog create + update
  await assertSucceeds(
    dbA.doc('users/userA/workoutLogs/2026-11-20').set({
      userId: 'userA',
      dateKey: '2026-11-20',
      dayKey: 'fri',
      focusTitle: 'Pull Day',
      entries: [],
      completed: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    dbA.doc('users/userA/workoutLogs/2026-11-20').update({
      completed: true,
      updatedAt: nowMinus1s(),
    })
  );

  // Custom ringtone create + delete
  await assertSucceeds(
    dbA.doc('users/userA/ringtones/tone_1').set({
      userId: 'userA',
      name: 'Gym Bell',
      mimeType: 'audio/mpeg',
      sizeBytes: 12000,
      durationSeconds: 12,
      storageMode: 'cloud',
      audioDataUrl: 'data:audio/mpeg;base64,AAA=',
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(dbB.doc('users/userA/ringtones/tone_1').delete());
  await assertSucceeds(dbA.doc('users/userA/ringtones/tone_1').delete());
});

test('owner can create, update, query, and delete bodyMetrics while cross-user & invalid writes fail', async () => {
  const dbA = dbFor('userA');
  const dbB = dbFor('userB');
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = nowMinus1s();

  await assertSucceeds(
    dbA.doc('users/userA/bodyMetrics/2026-12-01').set({
      userId: 'userA',
      dateKey: '2026-12-01',
      weightKg: 71.5,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    dbA.doc('users/userA/bodyMetrics/2026-12-04').set({
      userId: 'userA',
      dateKey: '2026-12-04',
      weightKg: 72.2,
      waistCm: 79.5,
      chestCm: 101.0,
      armCm: 36.2,
      thighCm: 56.5,
      bodyFatPct: 14.8,
      note: 'Morning weigh-in fasted',
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    dbA.collection('users/userA/bodyMetrics').where('userId', '==', 'userA').get()
  );
  await assertFails(
    dbB.collection('users/userA/bodyMetrics').where('userId', '==', 'userA').get()
  );
  await assertFails(unauthDb.doc('users/userA/bodyMetrics/2026-12-04').get());

  await assertSucceeds(
    dbA.doc('users/userA/bodyMetrics/2026-12-04').update({
      weightKg: 72.0,
      updatedAt: nowMinus1s(),
    })
  );

  // Reject out-of-bounds weight, invalid dateKey, and immutable field mutation
  await assertFails(
    dbA.doc('users/userA/bodyMetrics/2026-12-05').set({
      userId: 'userA',
      dateKey: '2026-12-05',
      weightKg: 10.0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    dbA.doc('users/userA/bodyMetrics/not-a-date').set({
      userId: 'userA',
      dateKey: 'not-a-date',
      weightKg: 70.0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    dbA.doc('users/userA/bodyMetrics/2026-12-04').update({
      userId: 'userB',
      updatedAt: nowMinus1s(),
    })
  );

  await assertFails(dbB.doc('users/userA/bodyMetrics/2026-12-04').delete());
  await assertSucceeds(dbA.doc('users/userA/bodyMetrics/2026-12-04').delete());
});

test('unverified email users cannot read or write user documents or subcollections', async () => {
  const verifiedDb = dbFor('userA', true);
  const unverifiedDb = dbFor('userA', false);
  const ts = nowMinus1s();

  await assertSucceeds(
    verifiedDb.doc('users/userA').set({
      userId: 'userA',
      displayName: 'Fathan',
      email: 'fathan@example.com',
      defaultRingtoneId: 'builtin_athletic_bell',
      restRingtoneId: 'builtin_kettlebell_chime',
      volume: 0.85,
      notificationsEnabled: false,
      snoozeMinutes: 5,
      autoStartRestTimer: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertFails(unverifiedDb.doc('users/userA').get());
  await assertFails(
    unverifiedDb.collection('users/userA/schedules').where('userId', '==', 'userA').get()
  );
  await assertFails(
    unverifiedDb.collection('users/userA/bodyMetrics').where('userId', '==', 'userA').get()
  );
  await assertFails(
    unverifiedDb.doc('users/userA/bodyMetrics/2026-12-06').set({
      userId: 'userA',
      dateKey: '2026-12-06',
      weightKg: 70.0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});
