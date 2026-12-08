# ASCEND

Application Android locale de discipline personnelle, habitudes et sport.

## Version actuelle : V0.3
- Interface AMOLED sombre avec accent bleu
- Accueil, habitudes, tâches et objectifs
- Habitudes quotidiennes, tâches et progression des objectifs
- Espace sport : marche, course, vélo, musculation, cardio, natation, randonnée, étirements et sport à domicile
- Chronomètre avec démarrage, pause, reprise et réinitialisation
- Enregistrement des séances et historique local
- Estimation indicative des calories selon l'activité, la durée et le poids saisi
- Données persistantes sur l'appareil, sans compte ni serveur

## Compatibilité
Android 14 minimum (API 34), Kotlin, Jetpack Compose, JDK 17.

## Compiler
Le workflow **Android CI** compile l'APK debug et le publie comme artefact GitHub Actions.

## Confidentialité
Aucune permission réseau n'est déclarée. Les données restent sur l'appareil. Les calories sont des estimations indicatives.
