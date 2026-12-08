# ASCEND

Application Android locale de discipline personnelle, habitudes et sport.

## Version actuelle : V0.5
- Interface AMOLED sombre avec accent bleu
- Accueil, sport, habitudes, tâches et objectifs
- Boutique virtuelle : badges, cadres, titres, icônes, thèmes et effets
- Achats uniquement avec les pièces virtuelles gagnées dans l'application
- Inventaire local, équipement par catégorie et protection contre les achats en double
- Aucun achat en argent réel, aucun abonnement, aucune publicité et aucun avantage de gameplay acheté
- Progression XP/niveaux, pièces et indice de discipline
- Panneau Admin réservé aux builds expérimentales (debug) ; absent de la navigation des builds stables (release)
- Données conservées localement, sans compte ni serveur

## Compatibilité
Android 14 minimum (API 34), Kotlin, Jetpack Compose, JDK 17.

## Builds
GitHub Actions compile l'APK expérimental debug et vérifie aussi la variante stable release.
Le panneau Admin est activé uniquement lorsque `BuildConfig.EXPERIMENTAL_BUILD` vaut `true`.

## Confidentialité
Les données restent sur l'appareil. La boutique utilise exclusivement une monnaie virtuelle non convertible et sans valeur réelle.
