package com.zeroos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val bg = Color(0xFF100D14)
private val panel = Color(0xFF211A29)
private val pink = Color(0xFFFF83B7)
private val muted = Color(0xFFAA9EAF)
private val white = Color(0xFFF9F4FA)
private data class OsApp(val name:String,val glyph:String)
private val apps = listOf(OsApp("Messages","✉"),OsApp("Browser","◎"),OsApp("Gallery","▧"),OsApp("Music","♫"),OsApp("Files","▤"),OsApp("Calculator","＋"),OsApp("Notes","▧"),OsApp("Terminal",">_"),OsApp("Settings","⚙"))

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
  window.statusBarColor=android.graphics.Color.rgb(16,13,20)
  window.navigationBarColor=android.graphics.Color.rgb(16,13,20)
  setContent { FemboyOS() }
 }
}

@Composable private fun FemboyOS(){
 var page by rememberSaveable { mutableStateOf("Home") }
 var shade by rememberSaveable { mutableStateOf(false) }
 var notifications by rememberSaveable { mutableStateOf(false) }
 var accentIndex by rememberSaveable { mutableIntStateOf(0) }
 var wallpaper by rememberSaveable { mutableIntStateOf(0) }
 var wifi by rememberSaveable { mutableStateOf(true) }
 var bluetooth by rememberSaveable { mutableStateOf(false) }
 var airplane by rememberSaveable { mutableStateOf(false) }
 var brightness by rememberSaveable { mutableFloatStateOf(.72f) }
 var now by remember { mutableStateOf(Date()) }
 val accents=listOf(pink,Color(0xFFC5A8FF),Color(0xFF8FD9D0),Color(0xFFFFB86B))
 val accent=accents[accentIndex]
 val walls=listOf(listOf(Color(0xFF17111D),Color(0xFF2C1B30),bg),listOf(Color(0xFF111725),Color(0xFF1D2941),bg),listOf(Color(0xFF171B19),Color(0xFF1D342D),bg))
 LaunchedEffect(Unit){while(true){now=Date();delay(1000)}}
 MaterialTheme(colorScheme=darkColorScheme(primary=accent,onPrimary=bg,background=bg,surface=panel,onSurface=white)){
  Box(Modifier.fillMaxSize().background(Brush.verticalGradient(walls[wallpaper]))){
   Column(Modifier.fillMaxSize().padding(horizontal=22.dp,vertical=14.dp)){
    Row(Modifier.fillMaxWidth().padding(top=4.dp,bottom=22.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
     Text("FEMBOY OS",color=accent,fontSize=12.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=2.sp)
     Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)){
      Text("◈  ▮  ▰",color=white,modifier=Modifier.clickable{shade=!shade})
      Text(SimpleDateFormat("HH:mm",Locale.getDefault()).format(now),color=white,fontSize=13.sp,modifier=Modifier.clickable{shade=!shade})
      Text("●",color=accent,modifier=Modifier.clickable{notifications=!notifications})
     }
    }
    AnimatedContent(page,label="pages",modifier=Modifier.weight(1f)){screen->
     when(screen){
      "Home"->Home(now,accent,{page=it},{page="Apps"})
      "Apps"->Drawer(accent){page=it}
      "Settings"->Settings(accent,accentIndex,{accentIndex=it},wallpaper,{wallpaper=it},brightness,{brightness=it})
      "Control Center"->Controls(accent,wifi,{wifi=it},bluetooth,{bluetooth=it},airplane,{airplane=it},brightness,{brightness=it})
      else->AppPage(screen,accent){page="Home"}
     }
    }
    if(page=="Home"){
     Row(Modifier.fillMaxWidth().padding(top=14.dp,bottom=4.dp).clip(RoundedCornerShape(24.dp)).background(Color(0xCC211A29)).padding(14.dp),horizontalArrangement=Arrangement.SpaceEvenly){
      listOf("Messages" to "✉","Browser" to "◎","Apps" to "⠿","Music" to "♫","Settings" to "⚙").forEach{(n,g)->Column(horizontalAlignment=Alignment.CenterHorizontally,modifier=Modifier.clickable{page=if(n=="Apps")"Apps" else n}){Text(g,color=accent,fontSize=21.sp);Text(n,color=muted,fontSize=8.sp)}}
     }
    }else{Text("‹  BACK TO HOME",color=accent,fontSize=11.sp,fontWeight=FontWeight.Bold,modifier=Modifier.align(Alignment.CenterHorizontally).clickable{page="Home"}.padding(12.dp))}
   }
   if(shade&&page=="Home") Overlay(accent,wifi,{wifi=it},bluetooth,{bluetooth=it},airplane,{airplane=it},brightness,{brightness=it},{shade=false},{shade=false;page="Settings"})
   if(notifications&&page=="Home") Box(Modifier.fillMaxSize().background(Color(0xCC09070D)).clickable{notifications=false}.padding(18.dp),contentAlignment=Alignment.TopCenter){
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(panel).padding(20.dp)){
     Text("NOTIFICATIONS     ✕",color=accent,fontSize=10.sp,fontWeight=FontWeight.Bold,modifier=Modifier.clickable{notifications=false})
     Spacer(Modifier.height(20.dp));Text("You're all caught up.",color=white,fontSize=20.sp,fontWeight=FontWeight.SemiBold);Text("New notifications will appear here.",color=muted,fontSize=12.sp)
    }
   }
  }
 }
}

@Composable private fun Home(now:Date,accent:Color,open:(String)->Unit,drawer:()->Unit){
 Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.SpaceBetween){
  Column{
   Spacer(Modifier.height(18.dp));Text(SimpleDateFormat("EEEE, d MMMM",Locale.getDefault()).format(now).uppercase(),color=muted,fontSize=10.sp,letterSpacing=1.8.sp)
   Text(SimpleDateFormat("HH:mm",Locale.getDefault()).format(now),color=white,fontSize=62.sp,fontWeight=FontWeight.Light,letterSpacing=(-2).sp)
   Text("A little space that's yours.",color=muted,fontSize=14.sp);Spacer(Modifier.height(26.dp))
   Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(Color(0xFF302438),panel))).padding(20.dp),verticalAlignment=Alignment.CenterVertically){
    Column(Modifier.weight(1f)){Text("GOOD TO SEE YOU",color=accent,fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp);Spacer(Modifier.height(7.dp));Text("Make today\nfeel like yours.",color=white,fontSize=22.sp,lineHeight=27.sp,fontWeight=FontWeight.SemiBold);Spacer(Modifier.height(8.dp));Text("FemboyOS • Preview 0.2",color=muted,fontSize=10.sp)}
    Box(Modifier.size(66.dp).clip(CircleShape).background(accent.copy(alpha=.14f)),contentAlignment=Alignment.Center){Text("✦",color=accent,fontSize=34.sp)}
   }
   Spacer(Modifier.height(24.dp));Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("YOUR APPS",color=white,fontSize=12.sp,fontWeight=FontWeight.Bold);Text("VIEW ALL ↗",color=accent,fontSize=10.sp,fontWeight=FontWeight.Bold,modifier=Modifier.clickable{drawer()})}
   Spacer(Modifier.height(12.dp))
   LazyVerticalGrid(columns=GridCells.Fixed(3),modifier=Modifier.height(222.dp),horizontalArrangement=Arrangement.spacedBy(10.dp),verticalArrangement=Arrangement.spacedBy(10.dp),userScrollEnabled=false){items(apps.take(6)){AppIcon(it,accent){open(it.name)}}}
  }
  Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(panel.copy(alpha=.9f)).padding(14.dp),verticalAlignment=Alignment.CenterVertically){
   Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF83D6A5)));Spacer(Modifier.width(10.dp))
   Column{Text("SYSTEM STATUS",color=white,fontSize=10.sp,fontWeight=FontWeight.Bold);Text("All systems running smoothly",color=muted,fontSize=10.sp)}
   Spacer(Modifier.weight(1f));Text("● ONLINE",color=Color(0xFF83D6A5),fontSize=9.sp,fontWeight=FontWeight.Bold)
  }
 }
}

@Composable private fun AppIcon(app:OsApp,accent:Color,click:()->Unit){
 Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(panel.copy(alpha=.92f)).clickable{click()}.padding(vertical=12.dp),horizontalAlignment=Alignment.CenterHorizontally){
  Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(accent.copy(alpha=.13f)),contentAlignment=Alignment.Center){Text(app.glyph,color=accent,fontSize=21.sp,fontWeight=FontWeight.SemiBold)}
  Spacer(Modifier.height(7.dp));Text(app.name,color=white,fontSize=10.sp,fontWeight=FontWeight.Medium)
 }
}
@Composable private fun Drawer(accent:Color,open:(String)->Unit){
 Column(Modifier.fillMaxSize()){Text("Application library",color=white,fontSize=28.sp,fontWeight=FontWeight.SemiBold);Text("Everything in one place.",color=muted,fontSize=13.sp);Spacer(Modifier.height(22.dp))
  LazyVerticalGrid(columns=GridCells.Fixed(3),horizontalArrangement=Arrangement.spacedBy(10.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){items(apps){AppIcon(it,accent){open(it.name)}}}
 }
}
@Composable private fun AppPage(name:String,accent:Color,back:()->Unit){
 Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally){
  Box(Modifier.size(86.dp).clip(RoundedCornerShape(28.dp)).background(accent.copy(alpha=.14f)),contentAlignment=Alignment.Center){Text(apps.firstOrNull{it.name==name}?.glyph?:"✦",color=accent,fontSize=38.sp)}
  Spacer(Modifier.height(20.dp));Text(name,color=white,fontSize=28.sp,fontWeight=FontWeight.SemiBold);Spacer(Modifier.height(8.dp))
  Text(when(name){"Messages"->"Your conversations will live here.";"Browser"->"A calm place to explore the web.";"Gallery"->"Your photos and memories.";"Music"->"Your music library.";"Files"->"A home for your documents.";"Calculator"->"Quick calculations, coming soon.";"Notes"->"Capture an idea before it disappears.";"Terminal"->"FemboyOS shell • simulated environment";else->"This app is part of the FemboyOS preview."},color=muted,fontSize=13.sp)
  if(name=="Terminal"){Spacer(Modifier.height(24.dp));Text("femboy@mobile:~$ help\nAvailable: help, about, date, clear",color=Color(0xFF9FE3BC),fontSize=11.sp,lineHeight=19.sp)}
  Spacer(Modifier.height(26.dp));OutlinedButton(onClick=back){Text("BACK TO HOME",color=accent)}
 }
}
@Composable private fun Settings(accent:Color,accentId:Int,setAccent:(Int)->Unit,wallpaper:Int,setWallpaper:(Int)->Unit,brightness:Float,setBrightness:(Float)->Unit){
 Column(Modifier.fillMaxSize()){
  Text("Settings",color=white,fontSize=30.sp,fontWeight=FontWeight.SemiBold);Text("Personalise your FemboyOS experience.",color=muted,fontSize=12.sp);Spacer(Modifier.height(22.dp))
  Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(panel).padding(17.dp)){
   Text("APPEARANCE",color=accent,fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp);Spacer(Modifier.height(16.dp));Text("Accent colour",color=white,fontSize=13.sp);Spacer(Modifier.height(12.dp))
   Row(horizontalArrangement=Arrangement.spacedBy(14.dp)){listOf(pink,Color(0xFFC5A8FF),Color(0xFF8FD9D0),Color(0xFFFFB86B)).forEachIndexed{i,c->Box(Modifier.size(34.dp).clip(CircleShape).background(c).clickable{setAccent(i)},contentAlignment=Alignment.Center){if(accentId==i)Text("✓",color=bg,fontWeight=FontWeight.Bold)}}}
   Spacer(Modifier.height(18.dp));Text("Wallpaper atmosphere",color=white,fontSize=13.sp);Spacer(Modifier.height(10.dp))
   Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf("Plum","Midnight","Forest").forEachIndexed{i,n->FilterChip(selected=wallpaper==i,onClick={setWallpaper(i)},label={Text(n)})}}
   Spacer(Modifier.height(16.dp));Text("Display brightness: "+(brightness*100).toInt()+"%",color=white,fontSize=13.sp)
   Slider(value=brightness,onValueChange=setBrightness,colors=SliderDefaults.colors(thumbColor=accent,activeTrackColor=accent))
  }
  Spacer(Modifier.height(14.dp));Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(panel).padding(17.dp)){
   Text("ABOUT",color=accent,fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp)
   Info("Operating system","FemboyOS");Info("Version","0.2.0 preview");Info("Platform","Android application");Info("Build","Community prototype")
  }
  Spacer(Modifier.weight(1f));Text("Settings are saved for this session.",color=muted,fontSize=10.sp,modifier=Modifier.align(Alignment.CenterHorizontally))
 }
}
@Composable private fun Info(a:String,b:String){Row(Modifier.fillMaxWidth().padding(top=10.dp),horizontalArrangement=Arrangement.SpaceBetween){Text(a,color=muted,fontSize=12.sp);Text(b,color=white,fontSize=12.sp,fontWeight=FontWeight.Medium)}}
@Composable private fun Toggle(title:String,glyph:String,value:Boolean,accent:Color,change:(Boolean)->Unit){
 Row(Modifier.fillMaxWidth().padding(vertical=5.dp).clip(RoundedCornerShape(16.dp)).background(if(value)accent.copy(alpha=.15f) else panel).clickable{change(!value)}.padding(15.dp),verticalAlignment=Alignment.CenterVertically){
  Text(glyph,color=accent,fontSize=19.sp);Spacer(Modifier.width(14.dp));Text(title,color=white,fontSize=13.sp,modifier=Modifier.weight(1f))
  Switch(checked=value,onCheckedChange=change,colors=SwitchDefaults.colors(checkedThumbColor=accent,checkedTrackColor=accent.copy(alpha=.35f)))
 }
}
@Composable private fun Controls(accent:Color,wifi:Boolean,setWifi:(Boolean)->Unit,bluetooth:Boolean,setBluetooth:(Boolean)->Unit,airplane:Boolean,setAirplane:(Boolean)->Unit,brightness:Float,setBrightness:(Float)->Unit){
 Column(Modifier.fillMaxSize()){
  Text("Control center",color=white,fontSize=28.sp,fontWeight=FontWeight.SemiBold);Text("Quick controls for your simulated device.",color=muted,fontSize=12.sp);Spacer(Modifier.height(24.dp))
  Toggle("Wi-Fi","◉",wifi,accent){setWifi(it);if(it)setAirplane(false)}
  Toggle("Bluetooth","ᛒ",bluetooth,accent,setBluetooth)
  Toggle("Airplane mode","✈",airplane,accent){setAirplane(it);if(it)setWifi(false)}
  Spacer(Modifier.height(20.dp));Text("Brightness",color=white,fontSize=13.sp);Slider(value=brightness,onValueChange=setBrightness,colors=SliderDefaults.colors(thumbColor=accent,activeTrackColor=accent))
 }
}
@Composable private fun Overlay(accent:Color,wifi:Boolean,setWifi:(Boolean)->Unit,bluetooth:Boolean,setBluetooth:(Boolean)->Unit,airplane:Boolean,setAirplane:(Boolean)->Unit,brightness:Float,setBrightness:(Float)->Unit,dismiss:()->Unit,settings:()->Unit){
 Box(Modifier.fillMaxSize().background(Color(0xCC09070D)).clickable{dismiss()}.padding(18.dp),contentAlignment=Alignment.TopCenter){
  Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Color(0xFF251D2C)).clickable(enabled=false){}.padding(20.dp)){
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("CONTROL CENTER",color=accent,fontSize=10.sp,fontWeight=FontWeight.Bold);Text("✕",color=white,modifier=Modifier.clickable{dismiss()})}
   Spacer(Modifier.height(18.dp));Toggle("Wi-Fi","◉",wifi,accent){setWifi(it);if(it)setAirplane(false)}
   Toggle("Bluetooth","ᛒ",bluetooth,accent,setBluetooth)
   Toggle("Airplane mode","✈",airplane,accent){setAirplane(it);if(it)setWifi(false)}
   Spacer(Modifier.height(12.dp));Text("Brightness",color=white,fontSize=12.sp);Slider(value=brightness,onValueChange=setBrightness,colors=SliderDefaults.colors(thumbColor=accent,activeTrackColor=accent))
   Text("OPEN SETTINGS ↗",color=accent,fontSize=11.sp,fontWeight=FontWeight.Bold,modifier=Modifier.clickable{settings()}.padding(top=10.dp))
  }
 }
}
