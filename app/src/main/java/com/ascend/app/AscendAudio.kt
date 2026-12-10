package com.ascend.app

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.SystemClock
import kotlin.math.PI
import kotlin.math.sin

/** Locally synthesized soft One UI / futuristic tones; no assets, permissions or network. */
object AscendAudio {
 private const val RATE=22050
 private var lastTypingAt=0L
 private fun tone(frequencies:List<Double>,durationMs:Int,amplitude:Double=0.12) {
  try {
   val frames=(RATE*durationMs/1000).coerceAtLeast(1);val pcm=ShortArray(frames)
   for(i in 0 until frames) {
    val t=i.toDouble()/RATE;val fadeIn=(i.toDouble()/(RATE*.008)).coerceIn(0.0,1.0);val fadeOut=((frames-i).toDouble()/(RATE*.045)).coerceIn(0.0,1.0)
    var sample=0.0;frequencies.forEachIndexed{index,f->sample+=sin(2.0*PI*f*t)/(index+1)}
    pcm[i]=(sample*amplitude*minOf(fadeIn,fadeOut)*Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(),Short.MAX_VALUE.toInt()).toShort()
   }
   Thread {
    var track:AudioTrack?=null
    try {
     track=AudioTrack.Builder().setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
      .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(RATE).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
      .setBufferSizeInBytes(pcm.size*2).setTransferMode(AudioTrack.MODE_STATIC).build()
     track.write(pcm,0,pcm.size,AudioTrack.WRITE_BLOCKING);track.play()
     val end=SystemClock.elapsedRealtime()+durationMs+120
     while(track.playState==AudioTrack.PLAYSTATE_PLAYING&&SystemClock.elapsedRealtime()<end)Thread.sleep(12)
    } catch(_:Exception){} finally { try{track?.stop()}catch(_:Exception){};track?.release() }
   }.start()
  }catch(_:Exception){}
 }
 fun navigation(enabled:Boolean){if(enabled)tone(listOf(660.0,990.0),48,.075)}
 fun typing(enabled:Boolean){if(!enabled)return;val now=SystemClock.elapsedRealtime();if(now-lastTypingAt<145L)return;lastTypingAt=now;tone(listOf(740.0,1110.0),24,.035)}
 fun reward(enabled:Boolean){if(enabled)tone(listOf(523.0,659.0,784.0),190,.12)}
 fun nala(enabled:Boolean){if(enabled)tone(listOf(587.0,880.0,1175.0),150,.09)}
 fun release(){}
}