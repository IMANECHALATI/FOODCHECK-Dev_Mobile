# FoodCheck

FoodCheck est une application Android qui aide à mieux comprendre ce que l'on mange. On scanne le code-barres d'un produit alimentaire, et l'application affiche ses ingrédients, ses valeurs nutritionnelles et son Nutri-Score, puis signale les allergènes que l'on souhaite éviter.

Projet de Développement Mobile, EMSI 2026-2027.

| Accueil | Analyse nutritionnelle | Mes alertes | Allergènes |
|:---:|:---:|:---:|:---:|
| <img src="docs/images/accueil.png" width="200" alt="Écran d'accueil"> | <img src="docs/images/analyse.png" width="200" alt="Analyse nutritionnelle d'un produit"> | <img src="docs/images/alertes.png" width="200" alt="Liste des alertes"> | <img src="docs/images/allergenes.png" width="200" alt="Paramètres des allergènes"> |

## Fonctionnalités

- **Compte utilisateur** : inscription, connexion, session mémorisée, modification du profil et déconnexion.
- **Scan** : lecture des codes EAN-13, EAN-8 et UPC-A avec la caméra, ou saisie manuelle du code.
- **Fiche produit** : nom, marque, photo, ingrédients, allergènes déclarés et Nutri-Score, fournis par Open Food Facts.
- **Analyse nutritionnelle** : valeurs pour 100 g et liste des données manquantes.
- **Allergènes** : choix parmi 8 allergènes, avec un bandeau et une boîte de dialogue quand un produit en contient.
- **Alertes et notifications** : liste d'alertes enregistrées, notification à la recherche d'un produit et rappel quotidien.
- **Historique** : produits enregistrés sur le téléphone, avec recherche, filtre par date, modification, suppression et partage. Leurs informations restent consultables sans connexion.

> Les informations viennent d'une base collaborative et peuvent être incomplètes. L'absence d'un allergène dans l'application ne garantit pas son absence dans le produit : vérifiez toujours l'étiquette.

## Installation

Il faut une version d'Android Studio compatible avec Android Gradle Plugin 9.4.1, le SDK Android 37, et un téléphone ou un émulateur sous Android 7.0 (API 24) ou plus. Un vrai téléphone est préférable pour tester le scan.

```bash
git clone https://github.com/IMANECHALATI/FOODCHECK-Dev_Mobile.git
```

1. Ouvrir le dossier dans Android Studio et attendre la fin de la synchronisation Gradle.
2. Choisir un appareil, puis cliquer sur **Run**.
3. Créer un compte dans l'application et se connecter.

Aucune clé d'API n'est nécessaire. Pour essayer sans produit sous la main, saisir le code `7622210449283` (biscuits Prince).

### Générer l'APK

```bash
sh gradlew assembleDebug
```

Sous Windows, dans l'invite de commandes, utiliser `gradlew.bat assembleDebug`. L'APK est créé dans `app/build/outputs/apk/debug/app-debug.apk`.

### Lancer les tests unitaires

```bash
sh gradlew testDebugUnitTest
```

## Technologies

| Besoin | Solution |
|---|---|
| Langage et interface | Java 11, layouts XML, Material Components |
| Caméra et lecture du code-barres | CameraX, ML Kit Barcode Scanning |
| Données des produits | API REST Open Food Facts (v3), `HttpURLConnection`, `org.json` |
| Stockage des produits et des comptes | SQLite (`SQLiteOpenHelper`) |
| Préférences, session et alertes | `SharedPreferences` |
| Traitements en arrière-plan | `ExecutorService` et `Handler` |
| Rappel quotidien | `AlarmManager` et `BroadcastReceiver` |

## Fonctionnement

```mermaid
flowchart LR
    A[Scan ou saisie du code] --> B{Produit dans<br/>l'historique ?}
    B -- Oui --> D[Fiche produit]
    B -- Non --> C[API Open Food Facts]
    C --> D
    D --> E[Analyse nutritionnelle<br/>et allergènes]
    D --> F[(Historique SQLite)]
```

Les accès à la base et au réseau se font hors du thread principal, avec une `ProgressBar` pendant le chargement. L'application distingue l'absence de connexion, le délai dépassé, l'erreur du serveur et le produit introuvable.

Les mots de passe ne sont jamais enregistrés en clair : ils sont hachés avec PBKDF2 et un sel aléatoire.

### Organisation du code

```text
app/src/main/java/com/example/foodcheck/
├── FoodCheckApp.java   protection des écrans réservés aux utilisateurs connectés
├── adapter/            affichage des produits dans la ListView
├── api/                requêtes Open Food Facts et lecture du JSON
├── data/               SQLite, session, préférences et analyses
├── model/              classes Product et User
└── ui/
    ├── auth/           démarrage, connexion, inscription, profil
    ├── common/         éléments partagés entre les écrans
    ├── history/        historique
    ├── home/           accueil
    ├── nutrition/      analyse, alertes, notifications
    ├── product/        fiche produit
    └── scanner/        caméra et saisie manuelle
```

### Permissions

| Permission | Utilisation |
|---|---|
| `INTERNET` | Rechercher un produit et charger sa photo |
| `CAMERA` | Scanner un code-barres (facultative, la saisie manuelle reste possible) |
| `POST_NOTIFICATIONS` | Envoyer les alertes et le rappel, à partir d'Android 13 |
| `RECEIVE_BOOT_COMPLETED` | Rétablir le rappel après un redémarrage du téléphone |

## Limites connues

- L'historique est commun à tous les comptes créés sur le même téléphone.
- Le bouton favori de la fiche produit n'est pas encore sauvegardé.

## Équipe

| Membre | Responsabilité |
|---|---|
| Youssef Ouhammou | Accueil, base SQLite, CRUD et historique |
| Douha El Hanbali | Scanner et caméra |
| Imane Chalati | API Open Food Facts, JSON et fiche produit |
| Salma El Angui | Authentification et gestion des utilisateurs |
| Hiba Dahrouj | Analyse nutritionnelle, allergènes et notifications |

## Source des données

Les données des produits proviennent d'[Open Food Facts](https://world.openfoodfacts.org), une base libre et collaborative publiée sous licence [ODbL](https://opendatacommons.org/licenses/odbl/1-0/).
