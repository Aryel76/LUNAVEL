package com.simohypers.limusic.ui.screen.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Image
import org.jetbrains.compose.resources.painterResource
import limusic.composeapp.generated.resources.Res
import limusic.composeapp.generated.resources.mono
import limusic.composeapp.generated.resources.cassy_aurora
import limusic.composeapp.generated.resources.cassy_retro
import limusic.composeapp.generated.resources.cassy_vinyl
import limusic.composeapp.generated.resources.cassy_neon
import limusic.composeapp.generated.resources.cassy_editorial
import com.simohypers.limusic.domain.data.player.LunavelAudioLevels
import com.simohypers.limusic.domain.data.player.LunavelSoundSettings
import com.simohypers.limusic.domain.data.player.LunavelMixState
import com.simohypers.limusic.domain.mediaservice.handler.MediaPlayerHandler
import kotlinx.coroutines.flow.first
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.simohypers.limusic.domain.manager.DataStoreManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

import androidx.compose.foundation.*
import androidx.compose.foundation.shape.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.simohypers.limusic.domain.mediaservice.handler.PlayerEvent
import kotlin.math.*

data class UniverseFiles(val image:String?,val pick:()->Unit,val clear:()->Unit,val export:()->Unit)
val LocalUniverseFiles=staticCompositionLocalOf<UniverseFiles?> { null }

private val skins7=listOf("Aurora Glass","Cyber Neon","Black Diamond","Retro Analog","Cosmic Universe","Cassy Dream")
private val modes7=listOf("Barras","Órbita","VU estéreo","Vinilo","Ondas","Partículas")
private val lights7=listOf(Color(0xFF77F4DB),Color(0xFFD4FF48),Color(0xFFEAD3A0),Color(0xFFFFAF69),Color(0xFFC5ABFF),Color(0xFFFFAAD9))
private val inks7=listOf(Color(0xFF204754),Color(0xFF163628),Color.Black,Color(0xFF502D24),Color(0xFF352467),Color(0xFF622C51))

@Composable
fun LunavelUniverse(close:()->Unit) {
    val files=LocalUniverseFiles.current
    val handler=koinInject<MediaPlayerHandler>()
    val store=koinInject<DataStoreManager>()
    val scope=rememberCoroutineScope()
    val now by handler.nowPlayingState.collectAsStateWithLifecycle()
    val ctrl by handler.controlState.collectAsStateWithLifecycle()
    val sound by LunavelAudioLevels.settings.collectAsStateWithLifecycle()
    val queue by handler.queueData.collectAsStateWithLifecycle()
    val config by store.getString("universe7").collectAsStateWithLifecycle(initialValue=null)
    val data=config.orEmpty().split(",")
    val skin=data.getOrNull(0)?.toIntOrNull()?.coerceIn(0,5)?:0
    val mode=data.getOrNull(1)?.toIntOrNull()?.coerceIn(0,5)?:0
    val mascot=data.getOrNull(2)!="0"
    val quality=data.getOrNull(3)?.toIntOrNull()?.coerceIn(0,2)?:1
    fun set(s:Int=skin,m:Int=mode,c:Boolean=mascot,q:Int=quality) {
        scope.launch {
            store.putString("universe7","$s,$m,${if(c)1 else 0},$q")
            LunavelMixState.setEconomy(q==0)
            store.putString(LunavelMixState.ECONOMY_KEY,(q==0).toString())
        }
    }
    fun event(e:PlayerEvent) { scope.launch { handler.onPlayerEvent(e) } }
    fun applyAudio(v:LunavelSoundSettings) {
        LunavelAudioLevels.configure(v)
        scope.launch {store.putString(LunavelSoundSettings.KEY,v.encode())}
    }
    val a=lights7[skin]
    val meta=now.mediaItem.metadata
    val art=now.songEntity?.thumbnails?:meta.artworkUri
    val title=meta.title?:now.track?.title?:"Elegí una canción"
    var full by remember {mutableStateOf(false)}
    var car by remember {mutableStateOf(false)}
    var tab by remember {mutableStateOf(0)}
    val shape=RoundedCornerShape(listOf(30,4,12,8,48,36)[skin].dp)
    val font=when(skin){1,3->FontFamily.Monospace;2->FontFamily.Serif;else->FontFamily.SansSerif}
    fun back(){if(full) full=false else if(car) car=false else close()}
    Dialog(onDismissRequest={back()},properties=DialogProperties(usePlatformDefaultWidth=false)) {
        Surface(Modifier.fillMaxSize(),color=Color(0xFF090A12),contentColor=Color.White){
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(inks7[skin],Color(0xFF090A12)))).safeDrawingPadding()){
                if(files?.image!=null) AsyncImage(model=files.image,contentDescription=null,contentScale=ContentScale.Crop,modifier=Modifier.fillMaxSize().alpha(.28f))
                else if(art!=null && quality==2 && skin!=2) AsyncImage(model=art,contentDescription=null,contentScale=ContentScale.Crop,modifier=Modifier.fillMaxSize().alpha(.13f).blur(24.dp))
                if(full) {
                    UniverseScope(mode,a,ctrl.isPlaying,quality,Modifier.fillMaxSize().clickable{full=false})
                    Text(title,Modifier.align(Alignment.TopStart).padding(20.dp),maxLines=1)
                    TextButton(onClick={full=false},modifier=Modifier.align(Alignment.BottomCenter)){Text("Volver al reproductor",color=a)}
                } else Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=18.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(10.dp)){
                    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                        Text("LUNAVEL  /  07",Modifier.weight(1f),fontFamily=font,color=a,letterSpacing=2.sp,fontSize=12.sp)
                        TextButton(onClick={car=!car}){Text(if(car)"Normal" else "Auto",color=a)}
                        TextButton(onClick=close){Text("Cerrar",color=Color.White)}
                    }
                    if(!car) Box(Modifier.fillMaxWidth().height(if(skin==3) 175.dp else 238.dp).clip(shape).background(Color.Black.copy(.32f)).border(1.dp,a.copy(.28f),shape),contentAlignment=Alignment.Center){
                        val coverShape=if(skin==4 || skin==5) CircleShape else shape
                        if(art!=null) AsyncImage(model=art,contentDescription=title,contentScale=ContentScale.Crop,modifier=Modifier.fillMaxSize().clip(coverShape))
                        if(mascot) {
                            val res=when(skin){0->Res.drawable.cassy_aurora;1->Res.drawable.cassy_neon;2->Res.drawable.cassy_editorial;3->Res.drawable.cassy_retro;4->Res.drawable.cassy_vinyl;else->Res.drawable.mono}
                            val meter by LunavelAudioLevels.levels.collectAsStateWithLifecycle()
                            val pulse=if(ctrl.isPlaying && quality>0) meter.left else 0f
                            Image(painterResource(res),"Cassy",Modifier.align(if(art==null) Alignment.Center else Alignment.BottomEnd).padding(12.dp).size(if(art==null) 110.dp else 64.dp).graphicsLayer{rotationZ=pulse*20f-8f;translationY=-pulse*15f})
                        }
                    }
                    Text(title,Modifier.fillMaxWidth(),fontSize=if(car) 30.sp else 23.sp,lineHeight=34.sp,fontFamily=font,maxLines=2,overflow=TextOverflow.Ellipsis)
                    Text(meta.artist.orEmpty(),Modifier.fillMaxWidth(),color=a,maxLines=1,overflow=TextOverflow.Ellipsis)
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                        listOf(PlayerEvent.Previous,PlayerEvent.PlayPause,PlayerEvent.Next).forEachIndexed{i,e->
                            Button(onClick={event(e)},modifier=Modifier.weight(if(i==1)1.35f else 1f).height(if(car)92.dp else 58.dp),shape=shape,contentPadding=PaddingValues(2.dp),colors=ButtonDefaults.buttonColors(containerColor=if(i==1)a else Color.White.copy(.13f),contentColor=if(i==1)Color.Black else Color.White)){
                                Text(when(i){0->"Anterior";1->if(ctrl.isPlaying)"Pausa" else "Reproducir";else->"Siguiente"},fontSize=if(car)16.sp else 14.sp)
                            }
                        }
                    }
                    if(!car){
                        UniverseSeek(handler,now.mediaItem.mediaId,a)
                        UniverseScope(mode,a,ctrl.isPlaying,quality,Modifier.fillMaxWidth().height(100.dp).clip(shape).background(Color.Black.copy(.28f)).clickable{full=true})
                        Row(Modifier.horizontalScroll(rememberScrollState())){
                            listOf("Diseño","Sonido","Cola","Dormir").forEachIndexed{i,label-> TextButton(onClick={tab=i}){Text(label,color=if(tab==i)a else Color.LightGray)} }
                        }
                        when(tab){
                            0->{
                                UniverseOptions(skins7,skin,a){set(s=it)}
                                UniverseOptions(modes7,mode,a){set(m=it)}
                                UniverseOptions(listOf("Ahorro","Normal","Alta"),quality,a){set(q=it)}
                                if(files!=null) Row {
                                    TextButton(onClick=files.pick){Text("Elegir fondo",color=a)}
                                    if(files.image!=null) TextButton(onClick=files.clear){Text("Quitar fondo",color=a)}
                                }
                                TextButton(onClick={set(c=!mascot)}){Text(if(mascot)"Ocultar a Cassy" else "Mostrar a Cassy",color=a)}
                            }
                            1->{
                                Text("Procesamiento PCM estéreo local")
                                val presets=listOf(LunavelSoundSettings(),LunavelSoundSettings(presence=.8f,compressor=true),LunavelSoundSettings(bassDb=4f,width=1.18f),LunavelSoundSettings(night=true,presence=.4f))
                                UniverseOptions(listOf("Plano","Voces","Graves","Noche"),presets.indexOf(sound),a){applyAudio(presets[it])}
                                OutlinedButton(onClick={applyAudio(sound.copy(bypass=!sound.bypass))}){Text(if(sound.bypass)"Activar efectos" else "Escuchar sin efectos PCM",color=a)}
                            }
                            2->{
                                val songs=queue?.data?.listTracks.orEmpty()
                                val repeated=remember(songs){songs.groupingBy{it.videoId}.eachCount().filterValues{it>1}}
                                var limit by remember {mutableStateOf(30)}
                                if(files!=null && songs.isNotEmpty()) TextButton(onClick=files.export){Text("Exportar enlaces · M3U8",color=a)}
                                Text("${songs.size} en cola · ${repeated.size} títulos repetidos")
                                songs.take(limit).forEachIndexed{i,song->
                                    TextButton(onClick={handler.playMediaItemInMediaSource(i)}){Text(song.title+if(song.videoId in repeated)" · repetido" else "",color=a)}
                                }
                                if(limit<songs.size) TextButton(onClick={limit+=30}){Text("Ver más",color=a)}
                            }
                            else->{
                                val timer by handler.sleepTimerState.collectAsStateWithLifecycle()
                                Text(if(timer.timeRemaining>0)"Temporizador activo" else "Apagar la música en…")
                                val times=listOf(15,30,45,60)
                                UniverseOptions(times.map{"$it min"},-1,a){handler.sleepStart(times[it])}
                                TextButton(onClick={handler.sleepStop()}){Text("Cancelar temporizador",color=a)}
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable private fun UniverseOptions(names:List<String>,current:Int,a:Color,select:(Int)->Unit){
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)){
        names.forEachIndexed{i,n->Text(n,color=if(current==i)Color.Black else Color.White,modifier=Modifier.clip(CircleShape).background(if(current==i)a else Color.White.copy(.11f)).clickable{select(i)}.padding(horizontal=14.dp,vertical=14.dp))}
    }
}

@Composable private fun UniverseScope(mode:Int,a:Color,playing:Boolean,quality:Int,modifier:Modifier){
    val level by LunavelAudioLevels.levels.collectAsStateWithLifecycle()
    val economy by LunavelMixState.economy.collectAsStateWithLifecycle()
    Box(modifier,contentAlignment=Alignment.Center){
        if(!playing || !level.available) Text(if(playing)"Esperando audio PCM" else "En pausa",color=a)
        else Canvas(Modifier.fillMaxSize().padding(12.dp)){
            val w=size.width
            val h=size.height
            val radius=size.minDimension*.45f
            val bands=level.spectrum
            fun amp(i:Int)=bands.getOrNull(i%9)?:0f
            fun polar(i:Int,n:Int,r:Float):Offset {
                val t=2*PI*i/n
                return center+Offset(cos(t).toFloat()*r,sin(t).toFloat()*r)
            }
            when(if(economy || bands.isEmpty())2 else mode){
                0->repeat(9){i->
                    val v=amp(i)*h
                    drawRoundRect(a.copy(.45f+.55f*amp(i)),Offset(w*(i+.1f)/9,h-v),Size(w*.8f/9,v),CornerRadius(5f))
                }
                1->repeat(54){i->drawLine(a,polar(i,54,radius*.4f),polar(i,54,radius*(.42f+.58f*amp(i))),radius*.034f)}
                2->listOf(level.left,level.right).forEachIndexed{i,v->
                    repeat(32){j->drawRect(if(j>=v*32)Color.White.copy(.1f) else if(j>27) Color(0xFFFF9654) else a,Offset(j*w/32,(.14f+i*.4f)*h),Size(w/38,h*.3f))}
                }
                3->{
                    repeat(9){i->drawCircle(a.copy(.15f+.85f*amp(i)),radius*(.2f+i*.1f),style=Stroke(radius*.04f))}
                    drawCircle(a,radius*(.1f+.08f*amp(0)))
                }
                4->repeat(2){k->
                    val path=Path()
                    path.moveTo(0f,h/2)
                    repeat(9){i->path.quadraticTo(w*(i+.5f)/9,h*(.5f+amp(i)*(if((i+k)%2==0) .95f else -.95f)),w*(i+1)/9,h/2)}
                    drawPath(path,a,style=Stroke(3f))
                }
                else->repeat(if(quality==2)180 else 72){i->
                    val v=amp(i)
                    drawCircle(a.copy(.2f+.8f*v),radius*(.008f+.025f*v),polar(i*37,181,radius*(.06f+.91f*v*((i%17)+1)/17)))
                }
            }
        }
    }
}

@Composable private fun UniverseSeek(handler:MediaPlayerHandler,id:String,a:Color){
    var duration by remember(id){mutableStateOf(0L)}
    var elapsed by remember(id){mutableStateOf(0L)}
    var drag by remember(id){mutableStateOf<Float?>(null)}
    LaunchedEffect(id,handler){
        while(true){
            duration=handler.player.duration.coerceAtLeast(0L)
            elapsed=handler.player.currentPosition.coerceIn(0L,duration)
            kotlinx.coroutines.delay(500)
        }
    }
    fun stamp(ms:Long)=(ms/60000).toString()+":"+(ms/1000%60).toString().padStart(2,'0')
    if(duration>0){
        val value=drag?: (elapsed.toFloat()/duration).coerceIn(0f,1f)
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
            Text(stamp((value*duration).toLong()),color=a,fontSize=12.sp)
            Slider(value=value,onValueChange={drag=it},modifier=Modifier.weight(1f),onValueChangeFinished={
                drag?.let{elapsed=(it*duration).toLong();handler.player.seekTo(elapsed)}
                drag=null
            })
            Text(stamp(duration),color=a,fontSize=12.sp)
        }
    }
}
