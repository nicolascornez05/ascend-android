# ASCEND

Application Android locale de discipline personnelle, habitudes et sport.

## Version actuelle : V0.4
- Interface AMOLED sombre avec accent bleu
- Accueil, sport, habitudes, tâches, objectifs et panneau d'administration local
- Habitudes quotidiennes, tâches et progression des objectifs
- Espace sport : marche, course, vélo, musculation, cardio, natation, randonnée, étirements et sport à domicile
- Chronomètre avec démarrage, pause, reprise et réinitialisation
- Enregistrement des séances et historique local
- Estimation indicative des calories selon l'activité, la durée et le poids saisi
- Système de progression : XP, niveaux (100 XP par niveau) et pièces virtuelles
- Récompenses paramétrables pour habitudes, tâches, étapes d'objectifs et séances sportives
- Attribution anti-doublon des récompenses d'habitudes quotidiennes, tâches, étapes et séances
- Administration : consultation et suppression des données de chaque module, réglage des récompenses, ajustement XP/pièces, réinitialisation partielle ou totale
- Données persistantes sur l'appareil, sans compte ni serveur

## Compatibilité
Android 14 minimum (API 34), Kotlin, Jetpack Compose, JDK 17.

## Compiler
Le workflow **Android CI** compile l'APK debug et le publie comme artefact GitHub Actions.

## Confidentialité
Aucune permission réseau n'est déclarée. Les données restent sur l'appareil. Les calories sont des estimations indicatives. Le panneau admin V0.4 est local et n'est pas protégé par un PIN.
