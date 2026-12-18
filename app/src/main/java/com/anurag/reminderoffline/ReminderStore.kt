package com.anurag.reminderoffline

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

data class Reminder(val id:Int,val title:String,val time:Long,val repeat:String,val vibrate:Boolean,val sound:Boolean)

object ReminderStore {
 private const val KEY="reminders_json"
 fun all(c:Context):MutableList<Reminder> {
  val array=try { JSONArray(c.getSharedPreferences("smart_reminder",0).getString(KEY,"[]")) } catch (_:Exception) { JSONArray() }
  return (0 until array.length()).mapNotNull { i ->
   try { val j=array.getJSONObject(i); Reminder(j.getInt("id"),j.getString("title"),j.getLong("time"),j.getString("repeat"),j.optBoolean("vibrate",true),j.optBoolean("sound",true)) } catch (_:Exception){null}
  }.toMutableList()
 }
 private fun save(c:Context,items:List<Reminder>){
  val a=JSONArray();items.forEach { r -> a.put(JSONObject().put("id",r.id).put("title",r.title).put("time",r.time).put("repeat",r.repeat).put("vibrate",r.vibrate).put("sound",r.sound)) }
  c.getSharedPreferences("smart_reminder",0).edit().putString(KEY,a.toString()).apply()
 }
 fun put(c:Context,r:Reminder){val a=all(c);a.removeAll{it.id==r.id};a.add(r);save(c,a);schedule(c,r)}
 fun remove(c:Context,id:Int){val a=all(c);a.removeAll{it.id==id};save(c,a);val pi=pending(c,id,PendingIntent.FLAG_NO_CREATE);if(pi!=null)c.getSystemService(AlarmManager::class.java).cancel(pi)}
 private fun pending(c:Context,id:Int,flag:Int):PendingIntent?=PendingIntent.getBroadcast(c,id,Intent(c,AlarmReceiver::class.java).putExtra("id",id),flag or PendingIntent.FLAG_IMMUTABLE)
 fun schedule(c:Context,r:Reminder){
  val am=c.getSystemService(AlarmManager::class.java)
  val pi=pending(c,r.id,PendingIntent.FLAG_UPDATE_CURRENT)?:return
  if(Build.VERSION.SDK_INT>=31&&!am.canScheduleExactAlarms())am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,r.time,pi)
  else am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,r.time,pi)
 }
 fun next(time:Long,repeat:String,now:Long):Long {
  val cal=Calendar.getInstance().apply{timeInMillis=time}
  var count=0
  while(cal.timeInMillis<=now&&count++<10000){
   when(repeat){"Daily"->cal.add(Calendar.DATE,1);"Weekly"->cal.add(Calendar.WEEK_OF_YEAR,1);"Monthly"->cal.add(Calendar.MONTH,1);"Yearly"->cal.add(Calendar.YEAR,1);else->return 0}
  }
  return if(cal.timeInMillis>now)cal.timeInMillis else 0
 }
 fun restore(c:Context){val now=System.currentTimeMillis();all(c).forEach { r ->
  val next=if(r.time>now)r.time else next(r.time,r.repeat,now)
  if(next>now){if(next!=r.time)put(c,r.copy(time=next)) else schedule(c,r)}
 }}
}
