# ASCEND

Application Android locale de discipline personnelle, habitudes et sport.

## V0.1 — Fondations
- Android 14 minimum (API 34)
- Kotlin, Jetpack Compose et Material 3
- Interface sombre AMOLED avec accent bleu
- Navigation de base : Accueil, Activités, Objectifs, Profil
- Aucune connexion, aucun serveur, aucune publicité

## Compiler
Ouvrir le dépôt dans Android Studio, laisser Gradle synchroniser, puis lancer la configuration **app** sur un appareil Android 14 ou supérieur.

Le workflow GitHub Actions **Android CI** compile automatiquement l'APK de débogage à chaque push sur `main`. L'APK est publié comme artefact du workflow.

## Principes
ASCEND est conçu pour fonctionner hors ligne. Les fonctionnalités de suivi et de sauvegarde locale seront ajoutées progressivement. Cette V0.1 constitue le socle technique et visuel, pas encore une version complète.
