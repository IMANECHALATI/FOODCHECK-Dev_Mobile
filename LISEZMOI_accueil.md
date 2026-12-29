# Accueil FoodCheck : version créative

Base : `main` de l'équipe (6e227dd). Aucun fichier Java n'est modifié. Ce zip remplace celui de la première version, qui n'est pas à installer.

## Installer

1. Mettre `main` à jour et créer une branche :

```
cd ~/AndroidStudioProjects/FOODCHECK-Dev_Mobile
git checkout main
git pull origin main
git checkout -b feature/accueil-design
```

2. Extraire le zip à la racine du projet (le dossier `app` du zip se superpose au dossier `app` du projet) et accepter de remplacer les fichiers.
3. Dans Android Studio : Build > Clean Project, puis Run.
4. Si le rendu te convient :

```
git add app/src/main/res
git status
git commit -m "Accueil : nouveau design"
git push -u origin feature/accueil-design
```

`git status` doit montrer 2 fichiers modifiés (`activity_home.xml`, `strings_home.xml`) et 23 nouveaux fichiers.
Puis ouvrir la pull request :
https://github.com/IMANECHALATI/FOODCHECK-Dev_Mobile/compare/main...feature/accueil-design

## IDs conservés

| ID | Rôle | Type de vue |
|---|---|---|
| `root` | racine (marges système) | LinearLayout, inchangé |
| `toolbar` | titre et menu à trois points | MaterialToolbar, inchangé |
| `tv_welcome` | « Bonjour, [Nom] » | TextView, inchangé |
| `card_scan` | Scanner un produit | LinearLayout -> MaterialCardView |
| `card_manual` | Saisir le code-barres | LinearLayout -> MaterialCardView |
| `progress_last` | chargement SQLite | ProgressBar, inchangé |
| `card_last` | dernier produit | LinearLayout -> MaterialCardView |
| `tv_last_letter` | lettre du Nutri-Score | TextView, inchangé |
| `tv_last_name` | nom du produit | TextView, inchangé |
| `tv_last_brand` | marque | TextView, inchangé |
| `tv_no_history` | état vide | TextView -> MaterialCardView |
| `btn_alerts` | Mes alertes | Button -> MaterialCardView |
| `bottom_nav` | barre du bas | BottomNavigationView, inchangé |
| `nav_scan`, `nav_history`, `nav_profile` | onglets | inchangés |

`HomeActivity` utilise les vues dont le type change comme de simples `View` (clic, afficher, cacher), donc rien n'est à modifier.
Attention pour la suite : ne pas écrire `(Button) findViewById(R.id.btn_alerts)` ni `(TextView) findViewById(R.id.tv_no_history)`, l'application planterait.

## Fichiers

- `layout/activity_home.xml` : l'écran complet
- `drawable/ic_home_garden.xml` : l'illustration (code-barres dont les barres portent des aliments)
- `drawable/anim_home_garden.xml`, `animator/home_laser.xml` : l'animation du trait de scan. Un `ProgressBar` la lance tout seul, donc aucun code Java.
- `drawable/bg_home_printer.xml`, `bg_home_slot.xml`, `bg_home_zigzag.xml`, `bg_home_dash.xml` : le ticket de caisse
- `layout/bottom_nav_home.xml`, `drawable/bg_home_nav.xml`, `menu/menu_home_bottom_nav.xml`, `color/home_nav_*.xml` : barre du bas flottante
- `values/colors_home.xml`, `values/styles_home.xml` : palette et styles de l'accueil
- `values/strings_home.xml` : 4 textes ajoutés (`home_ticket_title`, `home_manual_digits`, `home_no_history_hint`, `home_alerts_sub`)
- autres `drawable/bg_home_*.xml` et `ic_home_*.xml` : fonds et icônes

`colors.xml` et `themes.xml` sont communs à toute l'équipe : les changer modifierait aussi les autres écrans. Les couleurs et les styles de l'accueil sont donc dans des fichiers séparés.

## Barre du bas sur Historique et Profil

Ces deux écrans gardent l'ancienne barre. Pour la même barre partout, remplacer dans `activity_history.xml` et `activity_profile.xml` (Salma) :
`@layout/bottom_nav` par `@layout/bottom_nav_home`
