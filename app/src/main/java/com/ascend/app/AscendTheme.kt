package com.ascend.app
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
object AscendTheme {
 var background by mutableStateOf(Color(0xFF05070B))
 var surface by mutableStateOf(Color(0xFF0D1420))
 var elevated by mutableStateOf(Color(0xFF111D2D))
 var accent by mutableStateOf(Color(0xFF246BFF))
 var text by mutableStateOf(Color(0xFFF4F7FF))
 var muted by mutableStateOf(Color(0xFF8795A8))
 var outline by mutableStateOf(Color(0xFF1C2A3D))
 var hero by mutableStateOf(Color(0xFF10233B))
 var selected by mutableStateOf(Color(0xFF17345A))
 fun apply(name:String) {
  val p=when(name) {
   "Minuit" -> listOf(0xFF080B13,0xFF111827,0xFF182235,0xFF8B9CFF,0xFFF2F4FF,0xFF9BA8BF,0xFF29364C,0xFF18243A,0xFF25395B)
   "Clair" -> listOf(0xFFF2F5FA,0xFFFFFFFF,0xFFE7EDF5,0xFF315FCB,0xFF172235,0xFF63718A,0xFFD5DEEA,0xFFE2EAF5,0xFFD8E5F8)
   "Forêt" -> listOf(0xFF07110E,0xFF0D1C17,0xFF142820,0xFF55C995,0xFFEAF8F0,0xFF91AD9E,0xFF244638,0xFF10291F,0xFF194633)
   "Violet" -> listOf(0xFF0D0915,0xFF171022,0xFF211831,0xFFB18AFF,0xFFF7F0FF,0xFFAA9BB9,0xFF392A4E,0xFF211633,0xFF35244F)
   "Océan" -> listOf(0xFF061116,0xFF0B1C24,0xFF102A35,0xFF35C4D5,0xFFEAFBFF,0xFF91AEB8,0xFF214451,0xFF0D2833,0xFF164253)
   else -> listOf(0xFF05070B,0xFF0D1420,0xFF111D2D,0xFF3987FF,0xFFF4F7FF,0xFF8795A8,0xFF1C2A3D,0xFF10233B,0xFF17345A)
  }
  background=Color(p[0]);surface=Color(p[1]);elevated=Color(p[2]);accent=Color(p[3]);text=Color(p[4]);muted=Color(p[5]);outline=Color(p[6]);hero=Color(p[7]);selected=Color(p[8])
 }
}