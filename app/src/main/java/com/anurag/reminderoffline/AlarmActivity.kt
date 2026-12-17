package com.anurag.reminderoffline

import android.app.*
import android.os.Bundle
import android.content.*
import android.graphics.Color
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.Gravity
import android.widget.*

class AlarmActivity:Activity(){
 private var player:MediaPlayer?=null
 private var vibrator:Vibrator?=null
 private var id=-1
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
  setShowWhenLocked(true);setTurnScreenOn(true)
  id=intent.getIntExtra("id",-1)
  // AlarmReceiver may have already advanced or removed the occurrence.
  val r=ReminderStore.all(this).firstOrNull{it.id==id}
  val title=intent.getStringExtra("title")?:r?.title?:"It's reminder time"
  val prefs=getSharedPreferences("alarm_active",0)
  val sound=intent.getBooleanExtra("sound",prefs.getBoolean("sound_$id",true))
  val vibrate=intent.getBooleanExtra("vibrate",prefs.getBoolean("vibrate_$id",true))
  val box=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER;setPadding(36,60,36,60);setBackgroundColor(Color.rgb(14,23,42))}
  fun label(s:String,size:Float):TextView=TextView(this).apply{text=s;textSize=size;setTextColor(Color.WHITE);gravity=Gravity.CENTER;setPadding(10,20,10,20)}
  box.addView(label("⏰ SMART REMINDER",24f));box.addView(label(title,30f))
  box.addView(Button(this).apply{text="Snooze 5 minutes";setOnClickListener{snooze(5)}})
  box.addView(Button(this).apply{text="Snooze 10 minutes";setOnClickListener{snooze(10)}})
  box.addView(Button(this).apply{text="Snooze 15 minutes";setOnClickListener{snooze(15)}})
  box.addView(Button(this).apply{text="Dismiss";setOnClickListener{stop();finish()}})
  setContentView(box)
  if(sound)try{val uri=RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);player=MediaPlayer.create(this,uri);player?.isLooping=true;player?.start()}catch(_:Exception){}
  if(vibrate)try{vibrator=if(Build.VERSION.SDK_INT>=31)getSystemService(VibratorManager::class.java).defaultVibrator else @Suppress("DEPRECATION") (getSystemService(VIBRATOR_SERVICE) as Vibrator);vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0,500,400),0))}catch(_:Exception){}
 }
 private fun snooze(minutes:Int){
  val title=intent.getStringExtra("title")?:"Snoozed reminder"
  val now=System.currentTimeMillis()+minutes*60000L
  ReminderStore.put(this,Reminder(System.currentTimeMillis().toInt() and 0x7fffffff,title,now,"Once",true,true))
  stop();finish()
 }
 private fun stop(){player?.stop();player?.release();player=null;vibrator?.cancel();getSystemService(NotificationManager::class.java).cancel(id)}
 override fun onDestroy(){stop();super.onDestroy()}
}
