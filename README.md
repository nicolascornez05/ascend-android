# ASCEND

Application Android locale de discipline personnelle, habitudes, sport et planification.

## Version actuelle : V0.13
- V0.10 — Accueil personnalisable : widgets activables/désactivables, indicateur de progression, résumé quotidien et raccourcis vers les modules
- V0.11 — Habitudes avancées : historique de validation, série actuelle et suivi sur les sept derniers jours
- V0.12 — Défis personnels : création de défis, progression par étapes et récompenses XP/pièces attribuées une seule fois
- V0.13 — Personnalisation : quatre accents visuels, configuration des widgets, export et restauration d'une sauvegarde JSON locale
- Écran de démarrage animé d'une durée de cinq secondes, avec progression, pulsation et rotation
- Panneau Beta Profile dans l'administration expérimentale : Explorateur, Débutant, Sportif, Organisé et Testeur complet
- Statistiques, planning hebdomadaire, routines et profil complet
- Boutique cosmétique financée uniquement avec les pièces virtuelles gagnées
- Administration visible uniquement dans la variante expérimentale ; non affichée dans la variante stable

## Confidentialité et fonctionnement
- Aucune inscription, aucun serveur obligatoire et aucune synchronisation distante
- Les données sont stockées localement sur l'appareil
- La sauvegarde est exportée sous forme de texte JSON ; la restauration remplace les données locales et demande un redémarrage de l'application
- Aucun abonnement, achat intégré ou paiement réel

## Compatibilité
Android 14 minimum (API 34), Kotlin, Jetpack Compose, JDK 17.

## Builds
GitHub Actions compile l'APK expérimental debug et vérifie aussi la variante stable release.
Le panneau Admin est activé uniquement lorsque `BuildConfig.EXPERIMENTAL_BUILD` vaut `true`.
