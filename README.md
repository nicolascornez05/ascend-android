# ASCEND

Application Android locale de discipline personnelle, habitudes et sport.

## Version actuelle : V0.2
- Interface AMOLED sombre avec accent bleu
- Navigation Accueil / Habitudes / Tâches / Objectifs
- Création, validation quotidienne et suppression d'habitudes
- Création, validation et suppression de tâches
- Objectifs avec cible, progression par étapes et échéance facultative
- Sauvegarde persistante locale avec SharedPreferences et JSON
- Fonctionnement hors ligne, sans compte, serveur, publicité ni abonnement

## Compatibilité
Android 14 minimum (API 34), Kotlin, Jetpack Compose, JDK 17.

## Compiler
Lancer le workflow **Android CI** depuis GitHub Actions. L'APK debug est publié comme artefact du workflow.

## Confidentialité
Les données fonctionnelles sont conservées sur l'appareil. Aucune permission réseau n'est déclarée. L'export chiffré et le verrouillage biométrique seront ajoutés ultérieurement.


Build validation requested for V0.2.
