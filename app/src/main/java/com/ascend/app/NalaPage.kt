package com.ascend.app

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class NalaReply(val question: String, val answer: (Progression, Int, Int, Int, Int) -> String)

@Composable
fun NalaMascot(modifier: Modifier = Modifier, mood: Int = 0) {
    val transition = rememberInfiniteTransition(label = "nala_idle")
    val bob by transition.animateFloat(
        initialValue = 0f, targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "nala_bob"
    )
    Canvas(modifier = modifier.offset(y = bob.dp)) {
        val w = size.width
        val h = size.height
        val fur = Color(0xFF77736F)
        val dark = Color(0xFF37383D)
        val white = Color(0xFFF0EDE7)
        val pink = Color(0xFFE95C9B)
        // Ears and head: soft shaded 2.5D silhouette.
        val leftEar = Path().apply { moveTo(w*.22f,h*.40f); lineTo(w*.25f,h*.05f); lineTo(w*.46f,h*.24f); close() }
        val rightEar = Path().apply { moveTo(w*.56f,h*.24f); lineTo(w*.79f,h*.04f); lineTo(w*.82f,h*.43f); close() }
        drawPath(leftEar, Brush.linearGradient(listOf(Color(0xFF99918A), dark), Offset(0f,0f), Offset(w*.4f,h*.4f)))
        drawPath(rightEar, Brush.linearGradient(listOf(Color(0xFF9B9289), dark), Offset(w*.5f,0f), Offset(w,h*.4f)))
        drawOval(Brush.linearGradient(listOf(Color(0xFFA9A19A), fur, dark), Offset(0f,0f), Offset(w,h)), topLeft=Offset(w*.16f,h*.20f), size=Size(w*.68f,h*.66f))
        // White face blaze and cheeks.
        drawOval(Brush.linearGradient(listOf(Color.White, white), Offset(w*.3f,h*.25f), Offset(w*.7f,h*.85f)), topLeft=Offset(w*.27f,h*.43f), size=Size(w*.46f,h*.37f))
        drawOval(white, topLeft=Offset(w*.23f,h*.57f), size=Size(w*.28f,h*.22f))
        drawOval(white, topLeft=Offset(w*.51f,h*.57f), size=Size(w*.28f,h*.22f))
        // Tabby markings.
        for (i in 0..2) {
            val x = w*(.35f + i*.12f)
            drawLine(dark.copy(alpha=.78f), Offset(x,h*.27f), Offset(x + (i-1)*w*.035f,h*.43f), w*.035f)
        }
        drawLine(dark, Offset(w*.22f,h*.48f), Offset(w*.34f,h*.56f), w*.035f)
        drawLine(dark, Offset(w*.78f,h*.48f), Offset(w*.66f,h*.56f), w*.035f)
        // Eyes and nose.
        val eyeY = h*.54f
        drawOval(Color(0xFF20252D), Offset(w*.35f,eyeY), Size(w*.085f,h*.075f))
        drawOval(Color(0xFF20252D), Offset(w*.565f,eyeY), Size(w*.085f,h*.075f))
        drawCircle(Color.White, w*.014f, Offset(w*.38f,h*.56f))
        drawCircle(Color.White, w*.014f, Offset(w*.595f,h*.56f))
        val nose = Path().apply { moveTo(w*.47f,h*.65f); lineTo(w*.53f,h*.65f); lineTo(w*.50f,h*.69f); close() }
        drawPath(nose,pink)
        drawLine(dark,Offset(w*.50f,h*.69f),Offset(w*.50f,h*.73f),w*.012f)
        drawLine(dark,Offset(w*.50f,h*.73f),Offset(w*.46f,h*.75f),w*.012f)
        drawLine(dark,Offset(w*.50f,h*.73f),Offset(w*.54f,h*.75f),w*.012f)
        // Whiskers.
        for (i in 0..1) {
            val y=h*(.68f+i*.055f)
            drawLine(dark.copy(alpha=.55f),Offset(w*.27f,y),Offset(w*.43f,y-.025f*h),w*.008f)
            drawLine(dark.copy(alpha=.55f),Offset(w*.57f,y-.025f*h),Offset(w*.73f,y),w*.008f)
        }
        // Pink collar.
        drawLine(pink,Offset(w*.29f,h*.82f),Offset(w*.71f,h*.82f),w*.055f)
        drawCircle(Color(0xFFFFA4C8),w*.045f,Offset(w*.50f,h*.86f))
        if (mood > 0) drawCircle(Color(0xFFFFD166),w*.035f,Offset(w*.83f,h*.22f))
    }
}

@Composable
fun NalaPage(
    modifier: Modifier = Modifier,
    progression: Progression,
    habits: List<Habit>,
    tasks: List<TaskItem>,
    goals: List<Goal>,
    sessions: List<SportSession>,
    routines: List<Routine>
) {
    val doneHabits = habits.count { it.completedOn == java.time.LocalDate.now().toString() }
    val openTasks = tasks.count { !it.done }
    val level = progression.xp / 100 + 1
    val replies = remember {
        listOf(
            NalaReply("Comment gagner de l'XP ?") { _,_,_,_,_ -> "Tu gagnes de l'XP en validant tes habitudes, tes tâches, tes objectifs, tes routines et tes séances de sport. Chaque action réelle compte." },
            NalaReply("Comment passer au niveau suivant ?") { p,_,_,_,_ -> "Tu es au niveau ${p.xp / 100 + 1}. Il te faut encore ${100 - (p.xp % 100)} XP pour atteindre le prochain niveau." },
            NalaReply("Comment rester régulier ?") { _,h,_,_,_ -> if (h == 0) "Commence petit : choisis une seule habitude simple aujourd'hui. La régularité se construit progressivement." else "Tu as déjà validé $h habitude(s) aujourd'hui. Garde un objectif réaliste et évite de vouloir tout faire d'un coup." },
            NalaReply("Que me conseilles-tu aujourd'hui ?") { _,h,t,g,s -> when { t > 0 -> "Tu as $t tâche(s) en attente. Choisis celle qui compte le plus et avance dessus pendant 15 minutes." ; h == 0 -> "Commence par une petite habitude. Une action simple suffit pour lancer ta journée." ; g > 0 -> "Tu avances déjà sur tes habitudes. Accorde maintenant un petit créneau à l'un de tes objectifs." ; else -> "Prends un moment pour planifier une action utile, puis pense aussi à récupérer. L'équilibre compte." } },
            NalaReply("Comment fonctionnent les pièces ?") { p,_,_,_,_ -> "Tu possèdes ${p.coins} pièces. Elles se gagnent avec tes actions et servent à débloquer des éléments cosmétiques dans la boutique. Aucun achat réel." },
            NalaReply("Où voir mes progrès ?") { _,_,_,_,_ -> "Ouvre Statistiques pour consulter ton activité, tes habitudes, tes séances et ta progression. Ton profil affiche aussi ton niveau et tes récompenses." },
            NalaReply("Que faire si je manque une journée ?") { _,_,_,_,_ -> "Ce n'est pas grave. Tu n'as pas besoin d'être parfait. Reprends simplement avec une petite action, sans chercher à compenser à l'excès." },
            NalaReply("Qui es-tu, Nala ?") { _,_,_,_,_ -> "Je suis Nala, ta petite mascotte ASCEND. Je peux répondre aux questions proposées, te rappeler comment utiliser l'application et t'encourager. Miaou !" }
        )
    }
    var selected by remember { mutableStateOf<NalaReply?>(null) }
    var showAnswer by remember { mutableStateOf(false) }
    LazyColumn(
        modifier.fillMaxSize().background(AscendTheme.background),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF101D30)),shape=RoundedCornerShape(26.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp),verticalAlignment=Alignment.CenterVertically) {
                    NalaMascot(Modifier.size(132.dp), mood=if(doneHabits>0) 1 else 0)
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        Text("TON COMPAGNON",color=Color(0xFF8EBBFF),fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp)
                        Text("Nala",color=Color.White,fontSize=27.sp,fontWeight=FontWeight.ExtraBold)
                        Text("Niveau $level · Toujours à tes côtés",color=Color(0xFFB4C2D5),fontSize=11.sp)
                        Text(if(doneHabits>0) "Je suis fière de toi !" else "On avance à ton rythme.",color=Color(0xFFFFA1C8),fontSize=12.sp,fontWeight=FontWeight.SemiBold)
                    }
                }
            }
        }
        item {
            Card(colors=CardDefaults.cardColors(containerColor=AscendTheme.surface),shape=RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                    Text("Petit bilan du jour",color=Color.White,fontWeight=FontWeight.Bold,fontSize=16.sp)
                    Text("$doneHabits habitude(s) validée(s) · $openTasks tâche(s) restante(s)",color=Color(0xFF9AA9BD),fontSize=12.sp)
                    Text("${goals.size} objectif(s) · ${sessions.size} séance(s) enregistrée(s) · ${routines.size} routine(s)",color=Color(0xFF9AA9BD),fontSize=11.sp)
                }
            }
        }
        item {
            Text("DISCUSSION AVEC NALA",color=Color(0xFF8EBBFF),fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp)
            Text("Choisis une question. Nala répond à partir d'une bibliothèque de réponses intégrée, sans connexion Internet.",color=Color(0xFF9AA9BD),fontSize=11.sp)
        }
        item {
            Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF111D2D)),shape=RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Text("Toi",color=Color(0xFF8EBBFF),fontWeight=FontWeight.Bold,fontSize=10.sp)
                    Text(selected?.question ?: "Salut Nala ! Que peux-tu m'expliquer ?",color=Color.White,fontSize=13.sp)
                    if(showAnswer && selected != null) {
                        HorizontalDivider(color=Color(0xFF26364C))
                        Row(verticalAlignment=Alignment.Top,horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                            NalaMascot(Modifier.size(48.dp))
                            Column(verticalArrangement=Arrangement.spacedBy(4.dp)) {
                                Text("Nala",color=Color(0xFFFFA1C8),fontWeight=FontWeight.Bold,fontSize=11.sp)
                                Text(selected!!.answer(progression,doneHabits,openTasks,goals.size,sessions.size),color=Color(0xFFE4EAF4),fontSize=12.sp)
                            }
                        }
                    }
                }
            }
        }
        items(replies) { reply ->
            Surface(
                modifier=Modifier.fillMaxWidth().clickable { selected=reply;showAnswer=true },
                color=if(selected==reply) AscendTheme.selected else AscendTheme.surface,
                shape=RoundedCornerShape(15.dp),
                border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFF1C2A3D))
            ) {
                Row(Modifier.padding(horizontal=14.dp,vertical=13.dp),verticalAlignment=Alignment.CenterVertically) {
                    Text(reply.question,color=Color.White,fontSize=12.sp,modifier=Modifier.weight(1f))
                    Text("›",color=Color(0xFF79AAFF),fontSize=22.sp)
                }
            }
        }
        item { Text("Les réponses de Nala sont prédéfinies et limitées à ces sujets. Elle ne consulte pas Internet et ne remplace pas un professionnel.",color=Color(0xFF77869B),fontSize=10.sp) }
    }
}
