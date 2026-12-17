package com.anurag.reminderoffline

import android.Manifest
import android.app.*
import android.content.*
import android.graphics.Color
import android.os.*
import android.provider.Settings
import android.view.*
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity:Activity(){
 private lateinit var root:LinearLayout
 private var theme=0
 private val formatter=SimpleDateFormat("EEE, dd MMM yyyy • hh:mm a",Locale.getDefault())
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
  theme=getPreferences(MODE_PRIVATE).getInt("theme",0)
  if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS),10)
  show()
 }
 override fun onResume(){super.onResume();if(::root.isInitialized)show()}
 private fun txt(s:String,size:Float=16f)=TextView(this).apply{text=s;textSize=size;setTextColor(if(theme==0)Color.rgb(26,40,62) else Color.WHITE);setPadding(12,12,12,12)}
 private fun btn(s:String,action:()->Unit)=Button(this).apply{text=s;setOnClickListener{action()}}
 private fun show(){
  val scroll=ScrollView(this);root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(20,32,20,32);setBackgroundColor(when(theme){1->Color.rgb(17,24,39);2->Color.BLACK;else->Color.rgb(244,247,252)})};scroll.addView(root);setContentView(scroll)
  root.addView(txt("✦ Smart Reminder",28f));root.addView(txt("Anurag R&D  •  V3 Offline",14f))
  root.addView(txt("Your reminders stay on this phone. No internet or Firebase needed.",13f))
  root.addView(btn("+ Add Reminder"){add()})
  root.addView(btn("Theme: ${listOf("Light","Dark","Battery Saving")[theme]}"){theme=(theme+1)%3;getPreferences(MODE_PRIVATE).edit().putInt("theme",theme).apply();show()})
  if(Build.VERSION.SDK_INT>=31)root.addView(btn("Allow precise alarms in Android settings"){
   startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply{data=android.net.Uri.parse("package:$packageName")})
  })
  root.addView(txt("Upcoming alarms",21f))
  val entries=ReminderStore.all(this).sortedBy{it.time}
  if(entries.isEmpty())root.addView(txt("No reminders yet. Add one above."))
  entries.forEach{r->
   val row=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(4,12,4,12)}
   row.addView(txt("🔔 ${r.title}",19f));row.addView(txt("${formatter.format(Date(r.time))} • ${r.repeat}",13f))
   row.addView(btn("Delete") { ReminderStore.remove(this,r.id);show() });root.addView(row)
  }
 }
 private fun add(){
  val title=EditText(this).apply{hint="Reminder title"}
  val options=arrayOf("Once","Daily","Weekly","Monthly","Yearly")
  val repeat=Spinner(this).apply{adapter=ArrayAdapter(this@MainActivity,android.R.layout.simple_spinner_dropdown_item,options)}
  val vibrate=CheckBox(this).apply{text="Vibration";isChecked=true}
  val sound=CheckBox(this).apply{text="Ringtone";isChecked=true}
  val layout=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(24,12,24,8);addView(title);addView(repeat);addView(vibrate);addView(sound)}
  AlertDialog.Builder(this).setTitle("New reminder").setView(layout).setNegativeButton("Cancel",null).setPositiveButton("Choose date and time"){_,_->
   val name=title.text.toString().trim();if(name.isEmpty()){Toast.makeText(this,"Enter a reminder title",Toast.LENGTH_SHORT).show();return@setPositiveButton}
   val cal=Calendar.getInstance()
   DatePickerDialog(this,{_,year,month,day->
    TimePickerDialog(this,{_,hour,minute->
     cal.set(year,month,day,hour,minute,0);cal.set(Calendar.MILLISECOND,0)
     if(cal.timeInMillis<=System.currentTimeMillis()){Toast.makeText(this,"Select a future time",Toast.LENGTH_LONG).show();return@TimePickerDialog}
     val id=(System.currentTimeMillis()%Int.MAX_VALUE).toInt()
     val r=Reminder(id,name,cal.timeInMillis,repeat.selectedItem.toString(),vibrate.isChecked,sound.isChecked)
     getSharedPreferences("alarm_active",0).edit().putBoolean("sound_$id",r.sound).putBoolean("vibrate_$id",r.vibrate).putString("title_$id",r.title).apply()
     ReminderStore.put(this,r);show();Toast.makeText(this,"Offline alarm scheduled",Toast.LENGTH_SHORT).show()
    },cal.get(Calendar.HOUR_OF_DAY),cal.get(Calendar.MINUTE),false).show()
   },cal.get(Calendar.YEAR),cal.get(Calendar.MONTH),cal.get(Calendar.DAY_OF_MONTH)).show()
  }.show()
 }
}
