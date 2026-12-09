package com.ascend.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ShopNight = AscendTheme.background
private val ShopPanel = AscendTheme.surface
private val ShopBlue = AscendTheme.accent
private val ShopMuted = AscendTheme.muted

private val shopCatalog = listOf(
    StoreItem("avatar_lightning","Avatars","Éclair","Avatar affiché sur ta fiche de profil.",60,"ϟ"),
    StoreItem("avatar_star","Avatars","Étoile","Avatar affiché sur ta fiche de profil.",60,"★"),
    StoreItem("avatar_leaf","Avatars","Feuille","Avatar affiché sur ta fiche de profil.",60,"❖"),
    StoreItem("avatar_flame","Avatars","Flamme","Avatar affiché sur ta fiche de profil.",80,"♨"),
    StoreItem("frame_neon","Cadres","Néon bleu","Contour lumineux appliqué à ta carte de profil.",100,"▣"),
    StoreItem("frame_gold","Cadres","Or","Contour doré appliqué à ta carte de profil.",140,"◇"),
    StoreItem("frame_minimal","Cadres","Minimal","Contour discret appliqué à ta carte de profil.",60,"□"),
    StoreItem("title_runner","Titres","Athlète constant","Titre affiché sous ton nom de profil.",90,"⚡"),
    StoreItem("title_builder","Titres","Bâtisseur","Titre affiché sous ton nom de profil.",90,"▲"),
    StoreItem("title_focus","Titres","Esprit concentré","Titre affiché sous ton nom de profil.",90,"◆"),
    StoreItem("title_creator","Titres","Créateur de progrès","Titre affiché sous ton nom de profil.",120,"✦"),
    StoreItem("icon_flame","Icônes","Flamme","Style d'icône présenté sur ton profil.",70,"♨"),
    StoreItem("icon_star","Icônes","Étoile","Style d'icône présenté sur ton profil.",70,"★"),
    StoreItem("icon_leaf","Icônes","Feuille","Style d'icône présenté sur ton profil.",70,"❖"),
    StoreItem("theme_ocean","Thèmes","Océan","Thème de profil affiché sur ta fiche personnelle.",150,"◈"),
    StoreItem("theme_violet","Thèmes","Violet","Thème de profil affiché sur ta fiche personnelle.",150,"◇"),
    StoreItem("theme_sunset","Thèmes","Crépuscule","Thème de profil affiché sur ta fiche personnelle.",150,"☼"),
    StoreItem("nala_classic","Nala","Nala classique","Apparence complète de Nala, style d’origine.",0,"🐈"),
    StoreItem("nala_cyber","Nala","Nala Cyber","Combinaison futuriste et détails lumineux bleus.",180,"✧"),
    StoreItem("nala_sport","Nala","Nala Sport","Tenue sportive pour ta compagne.",140,"⚡"),
    StoreItem("nala_gold","Nala","Nala Dorée","Finitions dorées et collier premium.",240,"◇"),
    StoreItem("nala_winter","Nala","Nala Hiver","Écharpe et accessoires d’hiver.",160,"❄"),
    StoreItem("nala_royal","Nala","Nala Royale","Cape et couronne de collection.",320,"♛"),
    StoreItem("nala_hoodie","Nala","Nala Hoodie","Sweat ample et baskets.",190,"◉"),
    StoreItem("nala_neon","Nala","Nala Neon","Liserés lumineux et oreilles néon.",220,"✦"),
    StoreItem("nala_forest","Nala","Nala Forêt","Cape végétale et détails naturels.",175,"❖"),
    StoreItem("nala_pilot","Nala","Nala Pilote","Veste d’aviateur et lunettes.",260,"✈"),
    StoreItem("nala_astronaut","Nala","Nala Astronaute","Combinaison spatiale et casque stylisé.",350,"◌"),
    StoreItem("nala_pajamas","Nala","Nala Détente","Pyjama doux pour les moments calmes.",125,"☾"),
    StoreItem("nala_detective","Nala","Nala Détective","Manteau et petit chapeau.",230,"⌕"),
    StoreItem("nala_rainbow","Nala","Nala Arc-en-ciel","Palette multicolore et accessoires.",280,"✧")
)

@Composable
fun ShopPage(modifier: Modifier, repo: LocalRepository, progression: Progression, onBalanceChanged: () -> Unit) {
    val owned = remember { mutableStateListOf<String>().apply { addAll(repo.ownedItems()) } }
    var equipped by remember { mutableStateOf(repo.equippedItems()) }
    var message by remember { mutableStateOf("") }
    LazyColumn(modifier.fillMaxSize().background(ShopNight), contentPadding=PaddingValues(18.dp), verticalArrangement=Arrangement.spacedBy(13.dp)) {
        item {
            Text("ASCEND  /  COLLECTION", color=ShopBlue, fontSize=9.sp, fontWeight=FontWeight.Bold, letterSpacing=1.5.sp)
            Text("Personnalise ton univers", color=Color.White, fontSize=27.sp, fontWeight=FontWeight.Bold)
            Text("Personnalise ton profil et l’apparence complète de Nala avec tes pièces virtuelles.", color=ShopMuted, fontSize=12.sp)
        }
        item {
            Card(colors=CardDefaults.cardColors(containerColor=ShopPanel), shape=RoundedCornerShape(24.dp)) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("TON SOLDE", color=ShopMuted, fontSize=10.sp, fontWeight=FontWeight.Bold)
                        Text("${progression.coins} pièces", color=Color.White, fontSize=29.sp, fontWeight=FontWeight.Bold)
                    }
                    Text("◆", color=ShopBlue, fontSize=28.sp)
                }
            }
        }
        if (message.isNotBlank()) item { Text(message, color=ShopBlue, fontSize=12.sp) }
        shopCatalog.groupBy { it.category }.forEach { (category, categoryItems) ->
            item { Text(category.uppercase(), color=ShopMuted, fontSize=11.sp, fontWeight=FontWeight.Bold, letterSpacing=1.2.sp) }
            items(categoryItems, key={it.id}) { product ->
                val isOwned = product.id in owned
                val isEquipped = equipped[product.category] == product.id
                Card(colors=CardDefaults.cardColors(containerColor=ShopPanel), shape=RoundedCornerShape(21.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment=Alignment.CenterVertically) {
                        Box(Modifier.size(58.dp).background(AscendTheme.selected, RoundedCornerShape(18.dp)), contentAlignment=Alignment.Center) {
                            Text(product.symbol, color=ShopBlue, fontSize=24.sp, fontWeight=FontWeight.Bold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement=Arrangement.spacedBy(3.dp)) {
                            Text(product.title, color=Color.White, fontWeight=FontWeight.SemiBold)
                            Text(product.description, color=ShopMuted, fontSize=10.sp)
                            Text(if(isOwned) "Possédé" else "${product.cost} pièces", color=ShopBlue, fontSize=11.sp, fontWeight=FontWeight.Bold)
                        }
                        if (isOwned) {
                            OutlinedButton(onClick={
                                repo.equipItem(product)
                                equipped = repo.equippedItems()
                                message = "${product.title} équipé."
                            }, enabled=!isEquipped) { Text(if(isEquipped) "Équipé" else "Équiper", fontSize=10.sp) }
                        } else {
                            Button(onClick={
                                if(repo.purchaseItem(product)) {
                                    owned.add(product.id)
                                    onBalanceChanged()
                                    message = "${product.title} acheté. Tu peux maintenant l'équiper."
                                } else {
                                    message = "Pièces insuffisantes ou article déjà possédé."
                                }
                            }, colors=ButtonDefaults.buttonColors(containerColor=ShopBlue), contentPadding=PaddingValues(horizontal=10.dp, vertical=7.dp)) {
                                Text("Acheter", fontSize=10.sp)
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(colors=CardDefaults.cardColors(containerColor=ShopPanel),shape=RoundedCornerShape(21.dp)) {
                Column(Modifier.padding(15.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    Text("UNE BOUTIQUE QUI SERT À QUELQUE CHOSE",color=Color.White,fontWeight=FontWeight.Bold,fontSize=12.sp)
                    Text("Chaque achat débloque un élément réellement appliqué à ta fiche Profil : avatar, cadre, titre, icône ou thème. Équipe tes objets depuis la boutique, puis retrouve le résultat dans ton profil.",color=ShopMuted,fontSize=11.sp)
                    Text("Les achats utilisent uniquement les pièces gagnées dans ASCEND. Aucun paiement réel.",color=ShopBlue,fontSize=10.sp)
                }
            }
        }
    }
}
