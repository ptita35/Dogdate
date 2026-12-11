/**
 * Tests de sécurité Firestore (Zero-Trust) pour DogDate Rennes
 * Reflète strictement les requêtes et payloads de FirestoreDogDatingRepository,
 * BackgroundEmailHelper, GmailEmailService et UserAdminMessagingDialog.
 */
const fs = require('node:fs');
const assert = require('node:assert/strict');
const { test, describe, before, after, beforeEach } = require('node:test');
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds
} = require('@firebase/rules-unit-testing');
const {
  doc,
  getDoc,
  setDoc,
  updateDoc,
  deleteDoc,
  collection,
  query,
  where,
  getDocs
} = require('firebase/firestore');

const PROJECT_ID = 'speedy-crane-465909-q6';
const DB_ID = 'ai-studio-android-dogdate-6c78495a-191d-4d05-9f84-df62fee89095';

let testEnv;

function getDb(auth) {
  if (!auth) return testEnv.unauthenticatedContext().firestore();
  return testEnv.authenticatedContext(auth.uid, auth.token).firestore();
}

describe('DogDate Rennes - Zero-Trust Firestore Security Rules', () => {
  before(async () => {
    testEnv = await initializeTestEnvironment({
      projectId: PROJECT_ID,
      firestore: {
        host: '127.0.0.1',
        port: 8085,
        databaseId: DB_ID,
        rules: fs.readFileSync('firestore.rules', 'utf8')
      }
    });
  });

  beforeEach(async () => {
    await testEnv.clearFirestore();
  });

  after(async () => {
    if (testEnv) await testEnv.cleanup();
  });

  test('1. Accès non authentifié strictement refusé sur toutes les collections', async () => {
    const anonDb = getDb(null);
    await assertFails(getDoc(doc(anonDb, 'dating_profiles', 'user_a')));
    await assertFails(getDoc(doc(anonDb, 'users', 'user_a')));
    await assertFails(getDocs(collection(anonDb, 'dating_profiles')));
    await assertFails(getDocs(collection(anonDb, 'support_requests')));
    await assertFails(getDocs(collection(anonDb, 'moderation_reports')));
  });

  test('2. Isolation stricte des données privées (/users/{userId})', async () => {
    const dbA = getDb({ uid: 'user_a', token: { email: 'alice@example.com', email_verified: true } });
    const dbB = getDb({ uid: 'user_b', token: { email: 'bob@example.com', email_verified: true } });

    await assertSucceeds(setDoc(doc(dbA, 'users', 'user_a'), {
      userId: 'user_a',
      firstName: 'Alice',
      email: 'alice@example.com',
      isAdmin: false,
      isCertifiedMaster: false
    }));

    // Bob ne peut ni lire ni modifier le document privé d'Alice, ni lister /users
    await assertFails(getDoc(doc(dbB, 'users', 'user_a')));
    await assertFails(getDocs(collection(dbB, 'users')));
    await assertFails(setDoc(doc(dbB, 'users', 'user_a'), { firstName: 'Hack' }, { merge: true }));

    // Escalade de privilèges bloquée (Alice ne peut pas se déclarer admin ou certifiée)
    await assertFails(updateDoc(doc(dbA, 'users', 'user_a'), { isAdmin: true }));
    await assertFails(updateDoc(doc(dbA, 'users', 'user_a'), { isCertifiedMaster: true }));
  });

  test('3. Catalogue public /dating_profiles : PII interdite et anti-escalade', async () => {
    const dbA = getDb({ uid: 'user_a', token: { email: 'alice@example.com', email_verified: true } });

    // Refus si tentative de publier un email ou une photo de certification dans dating_profiles
    await assertFails(setDoc(doc(dbA, 'dating_profiles', 'user_a'), {
      id: 'user_a',
      humanName: 'Alice',
      email: 'alice@example.com',
      dogName: 'Rex'
    }));
    await assertFails(setDoc(doc(dbA, 'dating_profiles', 'user_a'), {
      id: 'user_a',
      humanName: 'Alice',
      certificationPhotoBase64: 'abc123',
      dogName: 'Rex'
    }));

    // Création conforme sans PII
    await assertSucceeds(setDoc(doc(dbA, 'dating_profiles', 'user_a'), {
      id: 'user_a',
      humanName: 'Alice',
      dogName: 'Rex',
      latitude: 48.11,
      longitude: -1.67,
      isAdmin: false,
      isCertifiedMaster: false
    }));

    // Le superviseur peut mettre à jour formule et certification même sur un profil hérité contenant d'anciens champs PII
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      await setDoc(doc(ctx.firestore(), 'dating_profiles', 'legacy_user'), {
        id: 'legacy_user',
        humanName: 'Legacy',
        humanAge: 30,
        dogName: 'Buddy',
        email: 'legacy@example.com',
        certificationPhotoUri: 'content://old',
        isProAccount: true,
        isPremium: true
      });
    });
    const realAdminDb = getDb({ uid: 'admin_uid', token: { email: 'servicesp12345@gmail.com', email_verified: true } });
    await assertSucceeds(setDoc(doc(realAdminDb, 'dating_profiles', 'legacy_user'), {
      isProAccount: false,
      isProSubscribed: false,
      isPremium: false,
      isCertifiedMaster: false,
      certificationStatus: 'REJECTED'
    }, { merge: true }));

    // Un propriétaire ne peut pas écrire de PII lors d'une mise à jour
    await assertFails(updateDoc(doc(dbA, 'dating_profiles', 'user_a'), {
      email: 'alice@example.com'
    }));
  });

  test('4. Messagerie privée /conversations et /swipes', async () => {
    const dbA = getDb({ uid: 'user_a', token: { email: 'alice@example.com', email_verified: true } });
    const dbB = getDb({ uid: 'user_b', token: { email: 'bob@example.com', email_verified: true } });
    const dbC = getDb({ uid: 'user_c', token: { email: 'charlie@example.com', email_verified: true } });

    // Conversation entre user_a et user_b
    await assertSucceeds(setDoc(doc(dbA, 'conversations', 'conv_user_a_user_b'), {
      id: 'conv_user_a_user_b',
      participantIds: ['user_a', 'user_b']
    }));
    await assertSucceeds(setDoc(doc(dbA, 'conversations/conv_user_a_user_b/messages', 'msg_1'), {
      id: 'msg_1',
      senderId: 'user_a',
      text: 'Bonjour !'
    }));

    // Charlie (tiers) ne peut ni lire ni écrire dans la conversation
    await assertFails(getDoc(doc(dbC, 'conversations', 'conv_user_a_user_b')));
    await assertFails(getDocs(collection(dbC, 'conversations/conv_user_a_user_b/messages')));
    await assertFails(setDoc(doc(dbC, 'conversations/conv_user_a_user_b/messages', 'msg_2'), {
      id: 'msg_2',
      senderId: 'user_c',
      text: 'Intrusion'
    }));

    // Swipe réciproque : Alice peut consulter si Bob l'a likée (même inexistant) mais pas les swipes d'un tiers
    await assertSucceeds(setDoc(doc(dbA, 'swipes', 'user_a_user_b'), {
      fromUserId: 'user_a',
      toUserId: 'user_b',
      type: 'LIKE'
    }));
    await assertSucceeds(getDoc(doc(dbB, 'swipes', 'user_a_user_b')));
    await assertFails(getDoc(doc(dbC, 'swipes', 'user_a_user_b')));
  });

  test('5. Isolation des tickets support (/support_requests) et protection anti-usurpation admin', async () => {
    const dbA = getDb({ uid: 'user_a', token: { email: 'alice@example.com', email_verified: true } });
    const dbB = getDb({ uid: 'user_b', token: { email: 'bob@example.com', email_verified: true } });
    const spoofedAdminDb = getDb({ uid: 'evil', token: { email: 'servicesp12345@gmail.com', email_verified: false } });
    const realAdminDb = getDb({ uid: 'admin_uid', token: { email: 'servicesp12345@gmail.com', email_verified: true } });

    await assertSucceeds(setDoc(doc(dbA, 'support_requests', 'req_1'), {
      id: 'req_1',
      senderUserId: 'user_a',
      subject: 'Vérification',
      message: 'Voici ma demande'
    }));

    // Requête scopée par l'auteur autorisée ; lecture globale refusée aux utilisateurs & faux admin
    await assertSucceeds(getDocs(query(collection(dbA, 'support_requests'), where('senderUserId', '==', 'user_a'))));
    await assertFails(getDoc(doc(dbB, 'support_requests', 'req_1')));
    await assertFails(getDocs(collection(dbB, 'support_requests')));
    await assertFails(getDocs(collection(spoofedAdminDb, 'support_requests')));

    // Vrai superviseur vérifié autorisé
    await assertSucceeds(getDocs(collection(realAdminDb, 'support_requests')));
  });

  test('6. Rendez-vous Pro (/pro_appointments) limités aux deux parties', async () => {
    const dbClient = getDb({ uid: 'client_1', token: { email: 'c@example.com', email_verified: true } });
    const dbPro = getDb({ uid: 'pro_1', token: { email: 'p@example.com', email_verified: true } });
    const dbOther = getDb({ uid: 'other_1', token: { email: 'o@example.com', email_verified: true } });

    await assertSucceeds(setDoc(doc(dbClient, 'pro_appointments', 'rdv_1'), {
      id: 'rdv_1',
      proId: 'pro_1',
      clientId: 'client_1',
      notes: 'Allergies'
    }));

    await assertSucceeds(getDocs(query(collection(dbPro, 'pro_appointments'), where('proId', '==', 'pro_1'))));
    await assertFails(getDoc(doc(dbOther, 'pro_appointments', 'rdv_1')));
    await assertFails(deleteDoc(doc(dbOther, 'pro_appointments', 'rdv_1')));
  });

  test('7. Surveillance 14 jours (/activity_logs) & bannissement email/téléphone (/banned_identifiers)', async () => {
    const dbA = getDb({ uid: 'user_a', token: { email: 'alice@example.com', email_verified: true } });
    const dbB = getDb({ uid: 'user_b', token: { email: 'bob@example.com', email_verified: true } });
    const realAdminDb = getDb({ uid: 'admin_uid', token: { email: 'servicesp12345@gmail.com', email_verified: true } });

    const now = Date.now();
    await assertSucceeds(setDoc(doc(dbB, 'surveillance_profiles', 'user_a'), {
      userId: 'user_a',
      isUnderSurveillance: true,
      surveillanceReason: 'Comportement signalé',
      sinceMillis: now,
      untilMillis: now + 14 * 24 * 60 * 60 * 1000,
      reportCount: 1,
      updatedAt: now
    }));

    // Un utilisateur standard ne peut pas forger un verdict d'audit IA sur autrui
    await assertFails(updateDoc(doc(dbB, 'surveillance_profiles', 'user_a'), {
      aiAuditRiskLevel: 'ELEVE',
      aiAuditSummary: 'Faux audit'
    }));

    // Alice peut journaliser ses actions sous surveillance mais Bob ne peut pas lire ni écrire dans le journal d'Alice
    await assertSucceeds(setDoc(doc(dbA, 'surveillance_profiles/user_a/activity_logs', 'log_1'), {
      id: 'log_1',
      userId: 'user_a',
      actionType: 'SWIPE_LIKE',
      summary: 'Like envoyé',
      timestampMillis: now
    }));
    await assertFails(getDocs(collection(dbB, 'surveillance_profiles/user_a/activity_logs')));
    await assertFails(setDoc(doc(dbB, 'surveillance_profiles/user_a/activity_logs', 'log_2'), {
      id: 'log_2',
      userId: 'user_a',
      actionType: 'HACK',
      summary: 'Test',
      timestampMillis: now
    }));

    // Le superviseur peut lire le journal et enregistrer l'audit IA + bannissement hashé (email + tél)
    await assertSucceeds(getDocs(collection(realAdminDb, 'surveillance_profiles/user_a/activity_logs')));
    const sampleHash = 'a'.repeat(64);
    await assertFails(setDoc(doc(dbB, 'banned_identifiers', sampleHash), {
      idHash: sampleHash,
      type: 'EMAIL',
      userId: 'user_a',
      reason: 'Abus',
      bannedAt: now
    }));
    await assertSucceeds(setDoc(doc(realAdminDb, 'banned_identifiers', sampleHash), {
      idHash: sampleHash,
      type: 'EMAIL',
      userId: 'user_a',
      reason: 'Signalement confirmé',
      bannedAt: now
    }));
    // Lecture ciblée (get) autorisée pour vérifier le ban au login, mais listage (list) interdit aux utilisateurs
    await assertSucceeds(getDoc(doc(dbA, 'banned_identifiers', sampleHash)));
    await assertFails(getDocs(collection(dbA, 'banned_identifiers')));
  });

  test('8. Campagnes sponsors (/sponsor_ads) : création admin uniquement, métriques +1 sécurisées', async () => {
    const anonDb = getDb(null);
    const dbA = getDb({ uid: 'user_a', token: { email: 'alice@example.com', email_verified: true } });
    const realAdminDb = getDb({
      uid: 'admin_1',
      token: { email: 'servicesp12345@gmail.com', email_verified: true }
    });

    await assertFails(getDocs(collection(anonDb, 'sponsor_ads')));
    await assertFails(setDoc(doc(dbA, 'sponsor_ads', 'ad_1'), {
      id: 'ad_1',
      sponsorName: 'Faux Sponsor',
      title: 'Test',
      isActive: true,
      impressionsCount: 0,
      clicksCount: 0
    }));

    await assertSucceeds(setDoc(doc(realAdminDb, 'sponsor_ads', 'ad_1'), {
      id: 'ad_1',
      sponsorName: 'Clinique Vétérinaire Rennes',
      title: 'Bilan bien-être printemps',
      isActive: true,
      impressionsCount: 0,
      clicksCount: 0
    }));

    await assertSucceeds(getDocs(collection(dbA, 'sponsor_ads')));
    await assertSucceeds(updateDoc(doc(dbA, 'sponsor_ads', 'ad_1'), { impressionsCount: 1 }));
    await assertFails(updateDoc(doc(dbA, 'sponsor_ads', 'ad_1'), { impressionsCount: 50 }));
    await assertFails(updateDoc(doc(dbA, 'sponsor_ads', 'ad_1'), { title: 'Piraté' }));
    await assertFails(deleteDoc(doc(dbA, 'sponsor_ads', 'ad_1')));
  });

  test('9. Vérification majorité 18+ : blocage des profils mineurs ou invalides', async () => {
    const dbMinor = getDb({ uid: 'minor_1', token: { email: 'minor@example.com', email_verified: true } });
    const dbAdult = getDb({ uid: 'adult_1', token: { email: 'adult@example.com', email_verified: true } });

    // Refus de création de compte privé sous 18 ans ou sans âge valide quand isAccountCreated=true
    await assertFails(setDoc(doc(dbMinor, 'users', 'minor_1'), {
      userId: 'minor_1',
      firstName: 'Léo',
      calculatedAge: 16,
      isAccountCreated: true,
      isAdultVerified: true,
      isAdmin: false,
      isCertifiedMaster: false
    }));
    await assertFails(setDoc(doc(dbMinor, 'users', 'minor_1'), {
      userId: 'minor_1',
      firstName: 'Léo',
      isAccountCreated: true,
      isAdmin: false,
      isCertifiedMaster: false
    }));

    // Refus de publication dans le catalogue public sous 18 ans ou au-delà de 120 ans
    await assertFails(setDoc(doc(dbMinor, 'dating_profiles', 'minor_1'), {
      id: 'minor_1',
      humanName: 'Léo',
      humanAge: 17,
      dogName: 'Pixel',
      isAdmin: false,
      isCertifiedMaster: false
    }));
    await assertFails(setDoc(doc(dbMinor, 'dating_profiles', 'minor_1'), {
      id: 'minor_1',
      humanName: 'Léo',
      humanAge: 150,
      dogName: 'Pixel',
      isAdmin: false,
      isCertifiedMaster: false
    }));

    // Création et mise à jour autorisées pour un adulte vérifié (18+)
    await assertSucceeds(setDoc(doc(dbAdult, 'users', 'adult_1'), {
      userId: 'adult_1',
      firstName: 'Camille',
      calculatedAge: 26,
      isAdultVerified: true,
      isAccountCreated: true,
      isAdmin: false,
      isCertifiedMaster: false
    }));
    await assertSucceeds(setDoc(doc(dbAdult, 'dating_profiles', 'adult_1'), {
      id: 'adult_1',
      humanName: 'Camille',
      humanAge: 26,
      isAdultVerified: true,
      dogName: 'Nala',
      isAdmin: false,
      isCertifiedMaster: false
    }));
    await assertFails(updateDoc(doc(dbAdult, 'dating_profiles', 'adult_1'), { humanAge: 15 }));
  });
});
