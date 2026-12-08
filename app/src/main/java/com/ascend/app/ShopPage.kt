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

private val ShopNight = Color(0xFF05070C)
private val ShopPanel = Color(0xFF111722)
private val ShopBlue = Color(0xFF3987FF)
private val ShopMuted = Color(0xFF929EAF)

private val shopCatalog = listOf(
    StoreItem("badge_focus","Badges","Concentration","Badge virtuel pour les périodes de travail régulier.",80,"◆"),
    StoreItem("badge_streak","Badges","Régularité","Un badge qui représente la constance.",120,"✦"),
    StoreItem("frame_neon","Cadres","Néon bleu","Cadre lumineux autour du profil.",100,"▣"),
    StoreItem("frame_minimal","Cadres","Minimal","Cadre discret et épuré.",60,"□"),
    StoreItem("title_runner","Titres","Athlète constant","Titre affiché sur ton profil.",90,"⚡"),
    StoreItem("title_builder","Titres","Bâtisseur","Titre virtuel de progression.",90,"▲"),
    StoreItem("icon_flame","Icônes","Flamme","Icône de profil enflammée.",70,"♨"),
    StoreItem("icon_star","Icônes","Étoile","Icône de profil étoilée.",70,"★"),
    StoreItem("theme_ocean","Thèmes","Océan","Variante bleue pour l'apparence du profil.",150,"◈"),
    StoreItem("theme_violet","Thèmes","Violet","Variante violette pour l'apparence du profil.",150,"◇"),
    StoreItem("effect_pulse","Effets","Pulse","Effet visuel symbolique sur le profil.",180,"◎"),
    StoreItem("effect_spark","Effets","Étincelle","Effet décoratif pour le profil.",180,"✧")
)

@Composable
fun ShopPage(modifier: Modifier, repo: LocalRepository, progression: Progression, onBalanceChanged: () -> Unit) {
    val owned = remember { mutableStateListOf<String>().apply { addAll(repo.ownedItems()) } }
    var equipped by remember { mutableStateOf(repo.equippedItems()) }
    var message by remember { mutableStateOf("") }
    LazyColumn(modifier.fillMaxSize().background(ShopNight), contentPadding=PaddingValues(18.dp), verticalArrangement=Arrangement.spacedBy(13.dp)) {
        item {
            Text("ASCEND COLLECTION", color=ShopBlue, fontSize=11.sp, fontWeight=FontWeight.Bold, letterSpacing=1.5.sp)
            Text("Boutique", color=Color.White, fontSize=27.sp, fontWeight=FontWeight.Bold)
            Text("Personnalise ton profil avec tes pièces virtuelles.", color=ShopMuted, fontSize=12.sp)
        }
        item {
            Card(colors=CardDefaults.cardColors(containerColor=ShopPanel), shape=RoundedCornerShape(20.dp)) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("TON SOLDE", color=ShopMuted, fontSize=10.sp, fontWeight=FontWeight.Bold)
                        Text("${progression.coins} pièces", color=Color.White, fontSize=24.sp, fontWeight=FontWeight.Bold)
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
                Card(colors=CardDefaults.cardColors(containerColor=ShopPanel), shape=RoundedCornerShape(18.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment=Alignment.CenterVertically) {
                        Box(Modifier.size(48.dp).background(Color(0xFF1B2A40), RoundedCornerShape(14.dp)), contentAlignment=Alignment.Center) {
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
        item { Text("Les articles sont uniquement cosmétiques. Aucun achat en argent réel, aucun avantage de gameplay et aucune connexion Internet.", color=ShopMuted, fontSize=10.sp) }
    }
}
