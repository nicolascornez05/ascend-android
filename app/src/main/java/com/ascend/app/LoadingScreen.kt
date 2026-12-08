package com.ascend.app

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AscendLoadingScreen(progress:Float) {
    val transition= rememberInfiniteTransition(label="ascend-loader")
    val rotation by transition.animateFloat(0f,360f,infiniteRepeatable(tween(1800,easing=FastOutSlowInEasing),RepeatMode.Restart),label="rotation")
    val pulse by transition.animateFloat(0.82f,1.12f,infiniteRepeatable(tween(950),RepeatMode.Reverse),label="pulse")
    val orbit by transition.animateFloat(0.88f,1.08f,infiniteRepeatable(tween(1400),RepeatMode.Reverse),label="orbit")
    Box(Modifier.fillMaxSize().background(Color(0xFF05070C)),contentAlignment=Alignment.Center) {
        Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(18.dp)) {
            Box(Modifier.size(160.dp),contentAlignment=Alignment.Center) {
                Box(Modifier.size(148.dp).scale(pulse).background(Color(0xFF10213A),CircleShape))
                Box(Modifier.size(116.dp).rotate(rotation),contentAlignment=Alignment.TopCenter) {
                    Box(Modifier.size(12.dp).background(Color(0xFF3987FF),CircleShape))
                }
                Box(Modifier.size(88.dp).scale(orbit).background(Color(0xFF17345A),RoundedCornerShape(28.dp)),contentAlignment=Alignment.Center) {
                    Text("A",color=Color.White,fontSize=48.sp,fontWeight=FontWeight.Black)
                }
            }
            Text("ASCEND",color=Color(0xFF3987FF),fontSize=25.sp,fontWeight=FontWeight.Black,letterSpacing=5.sp)
            Text("Construis ta constance.",color=Color(0xFF929EAF),fontSize=12.sp)
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(progress={progress.coerceIn(0f,1f)},modifier=Modifier.width(210.dp),color=Color(0xFF3987FF),trackColor=Color(0xFF263244))
            Text("Préparation de ton espace  ·  ${(progress*100).toInt()} %",color=Color(0xFF929EAF),fontSize=10.sp)
        }
    }
}
