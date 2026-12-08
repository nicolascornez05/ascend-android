# ASCEND

Application Android locale de discipline personnelle, habitudes, sport et planification.

## Version actuelle : V0.9
- Nouveau tableau de bord Statistiques : bilan global, progression du jour et récapitulatif sportif de la semaine
- Graphique hebdomadaire des minutes de sport, avec détail des séances récentes
- Indicateurs des habitudes, tâches, objectifs, routines et événements à venir
- Données calculées à partir des informations locales existantes, sans compte ni serveur
- Interface AMOLED sombre avec accent bleu et menu latéral repensé, compact et scrollable
- Accueil, sport, habitudes, tâches et objectifs
- Routines hebdomadaires personnalisables par jour, avec validation quotidienne
- Planning hebdomadaire : création, consultation et suppression d'événements datés et horaires
- Navigation par semaine et sélection de journée, avec notes personnelles
- Profil local complet : nom affiché, identifiant, présentation, priorité et objectif quotidien
- Page Profil unique avec aperçu, statistiques personnelles et formulaire de modification intégré
- Boutique fonctionnelle : avatars, cadres, titres, icônes et thèmes équipables réellement visibles sur le profil
- Récompenses de routines : 8 XP et 2 pièces virtuelles par validation quotidienne
- Boutique virtuelle : avatars, cadres, titres, icônes et thèmes
- Achats uniquement avec les pièces virtuelles gagnées dans l'application
- Inventaire local, équipement par catégorie et protection contre les achats en double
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
