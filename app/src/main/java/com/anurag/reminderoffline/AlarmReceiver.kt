package com.anurag.reminderoffline

import android.app.*
import android.content.*
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat

class AlarmReceiver:BroadcastReceiver(){
 override fun onReceive(c:Context,intent:Intent){
  val id=intent.getIntExtra("id",-1)
  val r=ReminderStore.all(c).firstOrNull{it.id==id}?:return
  val nm=c.getSystemService(NotificationManager::class.java)
  val channelId=if(r.sound)"alarm_sound_v1" else "alarm_silent_v1"
  val channel=NotificationChannel(channelId,if(r.sound)"Reminder alarms" else "Silent reminder alarms",NotificationManager.IMPORTANCE_HIGH)
  channel.enableVibration(r.vibrate)
  if(!r.sound)channel.setSound(null,null)
  nm.createNotificationChannel(channel)
  val open=Intent(c,AlarmActivity::class.java).putExtra("id",id).putExtra("title",r.title).putExtra("sound",r.sound).putExtra("vibrate",r.vibrate).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
  val full=PendingIntent.getActivity(c,id,open,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
  val n=NotificationCompat.Builder(c,channelId).setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
   .setContentTitle("⏰ Smart Reminder").setContentText(r.title).setPriority(NotificationCompat.PRIORITY_MAX)
   .setCategory(NotificationCompat.CATEGORY_ALARM).setAutoCancel(true).setContentIntent(full).setFullScreenIntent(full,true).build()
  try{nm.notify(id,n)}catch(_:SecurityException){}
  // Advance recurring reminder immediately so it survives process termination.
  val next=ReminderStore.next(r.time,r.repeat,System.currentTimeMillis())
  if(next>0)ReminderStore.put(c,r.copy(time=next)) else ReminderStore.remove(c,id)
 }
}
class BootReceiver:BroadcastReceiver(){override fun onReceive(c:Context,intent:Intent){ReminderStore.restore(c)}}
