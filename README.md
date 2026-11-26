# 🐾 DogDate — Rencontres, Balades & Communauté Canine

Application Android native (**Kotlin** & **Jetpack Compose**) dédiée aux amoureux des chiens et aux propriétaires de **Rennes Métropole** : balades complices, rencontres selon l'entente canine, entraide locale, suivi bien-être et espace professionnel pour pet-sitters.

> Dépôt officiel : [github.com/ptita35/Dogdate](https://github.com/ptita35/Dogdate)  
> Contact & support : `dogdate@netc.fr`

---

## ✨ Fonctionnalités principales

### 1. Rencontres, Affinités & Messagerie
- **3 profils adaptés dès l'inscription** :
  - **Maître avec chien** (gestion multi-chiens dans le même foyer).
  - **Sans animal** (amoureux des animaux & propositions de *Co-balades Découverte*).
  - **Compte Pro Pet-Sitter** (espace dédié sans swipe).
- **Cartes Découverte & Filtres avancés** : indice d'affinité détaillé, filtres par gabarit, énergie, âge, secteur, créneaux horaires et entente.
- **Balade Éclair (1h / 2h)** : mise en avant temporaire pour trouver un duo disponible immédiatement autour de soi.
- **Favori secret différé & réactions photo** : interaction directe sur une photo ou programmation discrète d'un coup de cœur.
- **Code du Ruban Jaune & 5 styles de jeu** : *Sprinter*, *Lutteur*, *Renifleur*, *Timide*, *Joueur* avec vérification automatique de compatibilité.
- **Messagerie enrichie** : brise-glaces personnalisés, mini-jeu *« Tu préfères… »*, messages vocaux, photos, partage de position et invitations de balades Duo.

### 2. Carte de Rennes, GPS & Vie de Quartier
- **Parcs & Check-in en direct** : fontaines, sacs, zones sans laisse (Thabor, Gayeulles, Prairies Saint-Martin…) et **Passeport des Parcs**.
- **Traceur GPS & Générateur de boucles** : suivi de distance, durée et journal de balades adapté à l'âge et à l'énergie du chien.
- **Signalements terrain (« Waze des maîtres »)** : fontaines fermées, boue, dangers (chenilles processionnaires, cyanobactéries, appâts), zones saisonnières et adresses abritées en cas de pluie.
- **Clubs, Troc & Banque de temps** : mini-clubs thématiques, troc d'accessoires, co-promenades solidaires, défis mensuels, vitrine des refuges SPA 35 et test *« Suis-je fait pour avoir un chien ? »*.

### 3. Espace Pro Pet-Sitter
- **Carnet de RDV interactif** (vue Semaine / Mois) avec suivi d'état (*Demandé → Confirmé → En cours → Terminé*).
- **Passeport de garde & Devis numérique** : transmission des infos vétérinaires, numéro ICAD, ration, allergies et autorisation de soins.
- **Rapports en direct avec photo** envoyés au propriétaire pendant la garde.
- **Tableau de bord revenus** et export pour la comptabilité.

### 4. Routine, Calculateurs & Bien-être Canin
- **Routine Quotidienne & Chrono Activité / Flair** : checklist journalière réinitialisée chaque jour avec série de jours complets et minuteur intégré (5, 10, 15, 20 min).
- **Calculateurs Canins Pratiques** : estimation quotidienne des croquettes (g), du nombre de repas et d'eau (ml), plus convertisseur d'âge réel en équivalent humain selon le gabarit.
- **Guide « Peut-il manger ça ? » & Langage canin** : vérification d'aliments/plantes et décryptage de posture par photo via l'IA.
- **Carnet Santé, Widget Android, ICAD & Valise vacances** : rappels vaccins/antiparasitaires et alerte bitume chaud.

### 5. Sécurité, Modération & Personnalisation
- **Sécurité en promenade** : mode *Une main / Laisse en main*, minuteur de retour avec contact de confiance (*Dead Man's Switch*) et **SOS Animal perdu** (rayon 5 km + affiche).
- **Confiance & Modération** : badge *Maître Certifié*, console de supervision dédiée, mise sous surveillance sur 14 jours avec notification et audit IA complet, et bannissement permanent (UID + empreintes SHA-256 e-mail/téléphone).
- **Personnalisation dès le premier lancement** : choix parmi **4 dispositions de menu** (avec menu plein écran à 9 carrés et menu rapide sur le logo) et **7 logos** synchronisés avec l'icône du téléphone, suivis du tutoriel interactif puis des demandes d'autorisations système (notifications & localisation).

---

## 🛠️ Stack Technique

- **Langage & UI** : Kotlin, Jetpack Compose, Material Design 3, Navigation / Modales réactives, `Canvas`.
- **Architecture** : MVVM (`ViewModel` + `StateFlow` / `collectAsStateWithLifecycle`) & Kotlin Coroutines / Flow.
- **Backend & Sécurité Firebase** :
  - **Firebase Authentication** : Google Sign-In (`CredentialManager`), **GitHub OAuth**, E-mail / Mot de passe.
  - **Cloud Firestore** : base temps réel protégée par des règles Zero-Trust (`firestore.rules`).
  - **Firebase App Check** (Play Integrity / reCAPTCHA / Debug en développement).
  - **Firebase AI Logic** : intégration Gemini sans clé API exposée côté client.
- **Services Android & Librairies** : Google Play Services Location, Coil, Room, Retrofit / OkHttp / Moshi, Home Screen AppWidget (`Glance` / `AppWidgetProvider`), Google Sheets & Drive / Gmail OAuth 2.0 (côté superviseur).

---

## 🚀 Installation & Configuration

### Prérequis
- **Android Studio** récent (AGP 9.x / Kotlin 2.2+)
- **JDK 11+** (toolchain Gradle)
- **Android SDK** : `compileSdk 36`, `targetSdk 36`, `minSdk 24`
- Un projet **Firebase** actif

### 1. Cloner le dépôt
```bash
git clone https://github.com/ptita35/Dogdate.git
cd Dogdate
```

### 2. Configurer Firebase
1. Placez votre fichier `google-services.json` dans `app/google-services.json` (non suivi ou configuré pour votre projet).
2. Dans la console **Firebase Authentication**, activez les fournisseurs souhaités :
   - **Adresse e-mail / Mot de passe**
   - **Google**
   - **GitHub** (renseignez l'*ID client* et le *Secret client* de votre OAuth App GitHub, puis ajoutez l'URL de rappel Firebase sur GitHub).
3. Dans **Cloud Firestore**, déployez les règles de sécurité :
   ```bash
   firebase deploy --only firestore:rules
   ```
4. Activez **Firebase App Check** et **Firebase AI Logic** dans la console Firebase.

### 3. Compiler et lancer les tests
```bash
# Compiler l'application Android (APK Debug)
gradle :app:assembleDebug

# Lancer les tests unitaires et Robolectric
gradle :app:testDebugUnitTest
```

*(Si vous testez les règles Firestore localement avec l'émulateur Firebase : `firebase emulators:exec --only firestore "node --test firestore.test.js"`.)*

---

## 🔒 Sécurité & Confidentialité

- **Zéro secret en clair** : aucun mot de passe SMTP ni clé API privée n'est stocké dans le code source (`.env` et `debug.keystore` sont ignorés via `.gitignore`).
- **Protection des données personnelles** : les coordonnées privées (nom complet, e-mail, téléphone) sont isolées dans la collection privée utilisateur et protégées par `firestore.rules`.
- **Anti-contournement des bannissements** : les identifiants bannis sont vérifiés via des empreintes SHA-256 normalisées côté Firestore sans exposer les coordonnées en clair.

---

## 📁 Structure simplifiée du projet

```text
├── app/src/main/java/com/example/
│   ├── MainActivity.kt                  # Point d'entrée Compose, navigation, autorisations & modales
│   ├── model/                           # Modèles métier, filtres, compatibilité, sécurité & bans
│   ├── data/                            # Dépôt Firestore, Google/GitHub Auth, Gemini AI, météo & parcs
│   ├── ui/
│   │   ├── DogDatingViewModel.kt        # État global (StateFlow), temps réel, modération & persistance
│   │   ├── screens/                     # Écrans (Connexion, Découverte, Proximité, Carte, Chat, Profil, Pro)
│   │   ├── components/                  # Menus, Personnalisation, Tutoriel, Console Admin, Outils & Modales
│   │   └── theme/                       # Thème Material 3 (couleurs, typographie, formes)
│   ├── notifications/                   # Canaux, rappels quotidiens, alertes surveillance & messages
│   ├── location/                        # Géolocalisation FusedLocation & calcul de distances
│   ├── utils/                           # OAuth Gmail/Sheets, stockage médias, icône adaptative
│   └── widget/                          # Widget Android Santé & Météo coussinets
├── app/src/test/                        # Tests unitaires JUnit & Robolectric
├── firestore.rules                      # Règles de sécurité Zero-Trust Firestore
├── firestore.test.js                    # Suite de tests des règles Firestore
└── firebase-blueprint.json              # Schéma documenté des collections Firestore
```

---

## 📬 Contact

Pour toute question, suggestion ou signalement : **dogdate@netc.fr**
