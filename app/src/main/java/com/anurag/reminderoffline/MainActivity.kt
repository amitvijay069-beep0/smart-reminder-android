package com.anurag.reminderoffline

import android.Manifest
import android.app.*
import android.content.*
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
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
 private fun dp(n:Int)=(n*resources.displayMetrics.density).toInt()
 private fun colors():IntArray=when(theme){
  1->intArrayOf(Color.rgb(12,20,35),Color.rgb(26,37,57),Color.WHITE,Color.rgb(164,180,203),Color.rgb(105,129,255))
  2->intArrayOf(Color.BLACK,Color.rgb(13,13,13),Color.WHITE,Color.rgb(190,190,190),Color.rgb(118,169,255))
  else->intArrayOf(Color.rgb(242,246,253),Color.WHITE,Color.rgb(25,39,64),Color.rgb(99,115,140),Color.rgb(57,98,236))
 }
 private fun rounded(color:Int,radius:Int=20):GradientDrawable=GradientDrawable().apply{setColor(color);cornerRadius=dp(radius).toFloat()}
 private fun label(s:String,size:Float=16f,bold:Boolean=false,muted:Boolean=false)=TextView(this).apply{
  text=s;textSize=size;setTextColor(if(muted)colors()[3] else colors()[2]);
  if(bold)setTypeface(null,Typeface.BOLD)
  gravity=Gravity.CENTER_HORIZONTAL
  setPadding(dp(8),dp(5),dp(8),dp(5))
 }
 private fun action(s:String,color:Int,click:()->Unit)=TextView(this).apply{
  text=s;textSize=16f;setTypeface(null,Typeface.BOLD);setTextColor(Color.WHITE);gravity=Gravity.CENTER
  background=rounded(color,16);setPadding(dp(15),dp(16),dp(15),dp(16))
  isClickable=true;isFocusable=true;setOnClickListener{click()}
  val lp=LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(12);layoutParams=lp
 }
 private fun show(){
  val entries=ReminderStore.all(this).sortedBy{it.time}
  val scroll = ScrollView(this).apply {
    isFillViewport = true
}

  root=LinearLayout(this).apply{
   orientation=LinearLayout.VERTICAL;gravity=if(entries.isEmpty())Gravity.CENTER else Gravity.TOP
   setPadding(dp(22),dp(30),dp(22),dp(32));setBackgroundColor(colors()[0])
  }
  scroll.addView(root);setContentView(scroll)
  val header=LinearLayout(this).apply{
   orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER
   background=rounded(colors()[1],24);setPadding(dp(14),dp(25),dp(14),dp(24))
  }
  header.addView(label("⏰",42f))
  header.addView(label("Smart Reminder",27f,true))
  header.addView(label("ANURAG R&D  •  OFFLINE V3",12f,false,true))
  header.addView(label("Simple reminders. Right on time.",14f,false,true))
  root.addView(header,LinearLayout.LayoutParams(-1,-2))
  root.addView(action("＋  Add Reminder",colors()[4]){add()})
  root.addView(action("◐  Theme: ${listOf("Light","Dark","Battery Saving")[theme]}",Color.rgb(114,79,185)){
   theme=(theme+1)%3;getPreferences(MODE_PRIVATE).edit().putInt("theme",theme).apply();show()
  })
  if(Build.VERSION.SDK_INT>=31){
   val am=getSystemService(AlarmManager::class.java)
   if(!am.canScheduleExactAlarms())root.addView(action("⚙  Enable Precise Alarms",Color.rgb(18,139,137)){
    startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply{data=android.net.Uri.parse("package:$packageName")})
   })
  }
  val section=LinearLayout(this).apply{
   orientation=LinearLayout.VERTICAL;background=rounded(colors()[1],20)
   setPadding(dp(14),dp(17),dp(14),dp(17))
  }
  val sectionLp=LinearLayout.LayoutParams(-1,-2);sectionLp.topMargin=dp(18)
  root.addView(section,sectionLp)
  section.addView(label("Upcoming Reminders  •  ${entries.size}",18f,true))
  if(entries.isEmpty())section.addView(label("No reminders yet. Tap Add Reminder to begin.",14f,false,true))
  entries.forEach { r ->
   val card=LinearLayout(this).apply{
    orientation=LinearLayout.VERTICAL;background=rounded(colors()[0],14)
    setPadding(dp(12),dp(12),dp(12),dp(12))
   }
   val lp=LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(10);section.addView(card,lp)
   card.addView(label("🔔  ${r.title}",17f,true))
   card.addView(label("${formatter.format(Date(r.time))}  •  ${r.repeat}",13f,false,true))
   card.addView(action("Delete",Color.rgb(191,67,82)){ReminderStore.remove(this,r.id);show()})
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
