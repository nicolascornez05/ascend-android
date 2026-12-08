package com.ascend.app

data class BetaProfilePreset(
    val name: String,
    val description: String,
    val displayName: String,
    val username: String,
    val bio: String,
    val focus: String,
    val dailyTarget: Int
)

object BetaProfiles {
    val all = listOf(
        BetaProfilePreset("Explorateur","Profil vierge pour tester une première installation","Explorateur","@explorateur","Découverte d'ASCEND.","Équilibre personnel",3),
        BetaProfilePreset("Débutant","Petit volume d'habitudes et objectifs accessibles","Débutant","@starter","Je construis mes premières habitudes.","Habitudes",2),
        BetaProfilePreset("Sportif","Priorité aux séances et à la régularité sportive","Sportif","@athlete","Progression sportive et récupération.","Sport",5),
        BetaProfilePreset("Organisé","Planning, tâches et routines au premier plan","Organisé","@planner","Une journée structurée, sans surcharge.","Organisation",6),
        BetaProfilePreset("Testeur complet","Profil de test pour parcourir les principaux modules","Testeur QA","@betaqa","Profil expérimental de validation fonctionnelle.","Tests complets",10)
    )
}
