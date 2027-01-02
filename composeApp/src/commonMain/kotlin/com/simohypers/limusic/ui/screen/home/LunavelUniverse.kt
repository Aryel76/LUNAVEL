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
import com.simohypers.limusic.ui.theme.ThemePreset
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
import androidx.navigation.NavController
import com.simohypers.limusic.domain.manager.DataStoreManager
import com.simohypers.limusic.domain.repository.SearchRepository
import com.simohypers.limusic.domain.repository.LocalPlaylistRepository
import com.simohypers.limusic.domain.utils.LocalResource
import com.simohypers.limusic.domain.utils.toTrack
import com.simohypers.limusic.domain.utils.toSongEntity
import com.simohypers.limusic.ui.navigation.destination.list.LocalPlaylistDestination
import com.simohypers.limusic.ui.theme.LocalLunavelSkin
import com.simohypers.limusic.ui.theme.lunavelPanel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

import com.simohypers.limusic.domain.repository.SongRepository
import com.simohypers.limusic.common.QUALITY
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class UniverseFiles(val export:()->Unit,val importList:()->Unit)
val LocalUniverseFiles=staticCompositionLocalOf<UniverseFiles?> { null }

@Composable
fun LunavelAudioTools(tab:Int=0,close:()->Unit) {
    val handler=koinInject<MediaPlayerHandler>()
    val store=koinInject<DataStoreManager>()
    val files=LocalUniverseFiles.current
    val scope=rememberCoroutineScope()
    val sound by LunavelAudioLevels.settings.collectAsStateWithLifecycle()
    val routes by handler.player.audioOutputs.collectAsStateWithLifecycle()
    val route=routes.firstOrNull{it.isActive}
    val auto by remember{store.getString("lunavel_auto_profiles")}.collectAsStateWithLifecycle(initialValue=null)
    val profileKey=if(auto=="true" && route!=null) LunavelMixState.profileKey(route.kind.name+"_"+route.name) else LunavelSoundSettings.KEY
    fun save(value:LunavelSoundSettings) {
        LunavelAudioLevels.configure(value)
        scope.launch {store.putString(profileKey,value.encode())}
    }
    var feedback by remember{mutableStateOf("")}
    AlertDialog(onDismissRequest=close,title={Text(listOf("Sonido","Biblioteca","Descargas")[tab])},text={
        Column(verticalArrangement=Arrangement.spacedBy(6.dp)){
            key(tab) {
                Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(6.dp)){
                    when(tab){
                        0->{
                            Text("Salida · "+(route?.name?:"Predeterminada"))
                            AudioToggle("Perfil por dispositivo",auto=="true"){v->scope.launch{store.putString("lunavel_auto_profiles",v.toString())}}
                            AudioToggle("Procesamiento estéreo",!sound.bypass){save(sound.copy(bypass=!it))}
                            val music=LunavelSoundSettings.MUSIC
                            val presets=listOf("Música" to music, "Voces" to music.copy(presence=.48f,bassDb=0f,width=1f,trebleDb=.5f),
                                "Graves" to music.copy(bassDb=4f,gainDb=0f), "Noche" to music.copy(night=true,gainDb=0f,bassDb=0f),
                                "Auto" to music.copy(compressor=true,presence=.32f,width=1f), "Plano" to LunavelSoundSettings())
                            presets.chunked(2).forEach { pair->
                                Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
                                    pair.forEach { (name,preset)->OutlinedButton(onClick={save(preset)},modifier=Modifier.weight(1f),contentPadding=PaddingValues(4.dp)){Text(if(sound==preset)"✓ "+name else name)} }
                                }
                            }
                            var panel by remember{mutableStateOf("")}
                            listOf("Tono y estéreo","Dinámica y karaoke","Ecualizador","Perfiles de salida","Calidad y consumo").forEach { section->
                                OutlinedButton(onClick={panel=if(panel==section)"" else section},modifier=Modifier.fillMaxWidth()){
                                    Text(section+if(panel==section)"  −" else "  +")
                                }
                                if(panel==section)when(section){
                                    "Tono y estéreo"->{
                            AudioDb("Ganancia",sound.gainDb,-6f..6f){save(sound.copy(gainDb=it,bypass=false))}
                            AudioDb("Graves",sound.bassDb,0f..6f){save(sound.copy(bassDb=it,bypass=false))}
                            AudioDb("Agudos",sound.trebleDb,-4f..4f){save(sound.copy(trebleDb=it,bypass=false))}
                                        Text("Presencia vocal")
                                        Slider(sound.presence,{save(sound.copy(presence=it))})
                                        Text("Balance")
                                        Slider(sound.balance,{save(sound.copy(balance=it))},valueRange=-1f..1f)
                                        Text("Amplitud estéreo")
                                        Slider(sound.width,{save(sound.copy(width=it))},valueRange=0f..1.5f)
                                    }
                                    "Dinámica y karaoke"->{
                                        AudioToggle("Modo noche",sound.night){save(sound.copy(night=it))}
                            AudioToggle("Nivel automático",sound.normalize){save(sound.copy(normalize=it))}
                            AudioToggle("Graves dinámicos y compresión de 3 bandas",sound.adaptive){save(sound.copy(adaptive=it,bypass=false))}
                            AudioToggle("Karaoke · reducir centro vocal",sound.karaoke){save(sound.copy(karaoke=it,bypass=false))}
                            if(sound.karaoke)Text("También atenúa instrumentos centrados. El resultado depende de la mezcla.")
                            AudioToggle("Compresor",sound.compressor){save(sound.copy(compressor=it))}
                            Text("El ajuste actúa en audio PCM estéreo del teléfono. El ecualizador es independiente.",style=MaterialTheme.typography.bodySmall)
                                    }
                                    "Ecualizador"->{
                            val enabled by remember{store.equalizerEnabled}.collectAsStateWithLifecycle(initialValue=DataStoreManager.FALSE)
                            AudioToggle("Ecualizador de 10 bandas",enabled==DataStoreManager.TRUE){v->scope.launch{
                                store.setEqualizerType(DataStoreManager.EQUALIZER_TYPE_BUILT_IN)
                                store.setEqualizerEnabled(v)
                            }}
                            if(enabled==DataStoreManager.TRUE) EqualizerSection()
                                    }
                                    "Perfiles de salida"->{
                if(route!=null) {
                    val key=LunavelMixState.profileKey(route.kind.name+"_"+route.name)
                    Row(horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                        OutlinedButton(onClick={scope.launch{store.putString(key,sound.encode());feedback="Perfil guardado para "+route.name}},modifier=Modifier.weight(1f)){Text("Guardar perfil")}
                        OutlinedButton(onClick={scope.launch{val raw=store.getString(key).first();if(raw==null)feedback="No hay perfil guardado" else {save(LunavelSoundSettings.parse(raw));feedback="Perfil aplicado"}}},modifier=Modifier.weight(1f)){Text("Aplicar perfil")}
                    }
                }

                                        if(feedback.isNotEmpty())Text(feedback)
                                    }
                                    else->{
                                        val quality by remember{store.quality}.collectAsStateWithLifecycle(initialValue="")
                                        val economy by remember{store.getString(LunavelMixState.ECONOMY_KEY)}.collectAsStateWithLifecycle(initialValue=null)
                                        AudioToggle("Ahorro de batería",economy=="true"){v->scope.launch{store.putString(LunavelMixState.ECONOMY_KEY,v.toString())}}
                                        com.simohypers.limusic.common.STREAM_QUALITY.items.forEachIndexed{n,item->
                                            TextButton(onClick={scope.launch{store.setQuality(item.toString())}}){
                                                Text((if(item.toString()==com.simohypers.limusic.common.STREAM_QUALITY.normalize(quality))"✓ " else "")+listOf("Ahorro · 66 kbps","Normal · 129 kbps","Alta · Premium")[n])
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        1->{
                            val repo=koinInject<SongRepository>()
                            var editing by remember {mutableStateOf<com.simohypers.limusic.domain.data.entities.SongEntity?>(null)}
                            var revision by remember {mutableStateOf(0)}
                            val songs by remember(repo,revision){repo.getAllSongs(Int.MAX_VALUE)}.collectAsStateWithLifecycle(initialValue=emptyList())
                            var query by remember{mutableStateOf("")}
                            var duplicates by remember{mutableStateOf(false)}
                            var message by remember{mutableStateOf("")}
                            var limit by remember(query,duplicates){mutableStateOf(25)}
                            OutlinedTextField(value=query,onValueChange={query=it},label={Text("Tema, álbum o artista")},singleLine=true)
                            AudioToggle("Posibles duplicados",duplicates){duplicates=it}
                            editing?.let { song ->
                                var title by remember(song){mutableStateOf(song.title)}
                                var album by remember(song){mutableStateOf(song.albumName.orEmpty())}
                                var artist by remember(song){mutableStateOf(song.artistName.orEmpty().joinToString("; "))}
                                val names=artist.split(';').map{it.trim()}.filter{it.isNotEmpty()}
                                val valid=title.isNotBlank() && (song.artistId.isNullOrEmpty() || names.size==song.artistName.orEmpty().size)
                                var busy by remember {mutableStateOf(false)}
                                var error by remember {mutableStateOf(false)}
                                AlertDialog(onDismissRequest={if(!busy)editing=null},title={Text("Editar en la biblioteca")},text={
                                    Column(Modifier.verticalScroll(rememberScrollState())) {
                                        OutlinedTextField(title,{title=it.take(240)},label={Text("Título")},singleLine=true)
                                        OutlinedTextField(artist,{artist=it.take(500)},label={Text("Artistas separados por ;")},singleLine=true)
                                        OutlinedTextField(album,{album=it.take(240)},label={Text("Álbum")},singleLine=true)
                                        Text("Conservá el orden de los artistas vinculados. Solo cambia la ficha local.")
                                        if(!valid)Text("Revisá el título y la cantidad de artistas.")
                                        if(error)Text("No se guardaron los cambios.")
                                    }
                                },confirmButton={TextButton(enabled=valid && !busy,onClick={
                                    busy=true
                                    scope.launch {
                                        try {
                                            val changed=repo.editLocalMetadata(song.videoId,title.trim(),album.trim().ifBlank{null},names)
                                            if(changed==1){revision++;editing=null;message="Ficha guardada"} else error=true
                                        } catch(e:CancellationException){throw e} catch(e:Exception){error=true} finally {busy=false}
                                    }
                                }){Text("Guardar")}},dismissButton={TextButton(enabled=!busy,onClick={editing=null}){Text("Cancelar")}})
                            }
                            val index by produceState(emptyList<Pair<com.simohypers.limusic.domain.data.entities.SongEntity,String>>(),songs){
                                value=withContext(Dispatchers.Default){songs.map{it to clean71(it.title+" "+it.artistName.orEmpty().joinToString(" ")+" "+it.albumName.orEmpty())}}
                            }
                            val matches=remember(index,duplicates,query){
                                val words=clean71(query).split(" ").filter{it.isNotEmpty()}
                                val selected=index.filter{row->words.all{it in row.second}}.map{it.first}
                                if(!duplicates) selected else selected.groupBy{clean71(it.title)+"|"+clean71(it.artistName.orEmpty().joinToString())}.values.filter{it.size>1}.flatten()
                            }
                            Text("${matches.size} resultados · tocá para agregar a la cola")
                            if(message.isNotEmpty()) Text(message)
                            matches.take(limit).forEach { song->
                                Row(verticalAlignment=Alignment.CenterVertically){
                                TextButton(modifier=Modifier.weight(1f),onClick={scope.launch{
                                    if(handler.queueData.value?.data?.listTracks?.any{it.videoId==song.videoId}==true) message="Ya está en la cola"
                                    else {handler.addToQueue(listOf(song.toTrack()));message="Agregado · "+song.title}
                                }}) {Text(song.title+" · "+song.artistName.orEmpty().joinToString())}
                                TextButton(onClick={editing=song}){Text("Editar")}
                                }
                            }
                            if(limit<matches.size) TextButton(onClick={limit+=25}){Text("Ver más")}
                        }
                        else->{
                            val count by remember{store.getString("lunavel_parallel")}.collectAsStateWithLifecycle(initialValue=null)
                            val download by remember{store.downloadQuality}.collectAsStateWithLifecycle(initialValue="")
                            val quality by remember{store.quality}.collectAsStateWithLifecycle(initialValue="")
                            Text("Descargas simultáneas · "+(count?:"3"))
                            Row{(1..4).forEach{i->OutlinedButton(onClick={scope.launch{store.putString("lunavel_parallel",i.toString())}},modifier=Modifier.weight(1f),contentPadding=PaddingValues(2.dp)){Text(i.toString())}}}
                            Text("Calidad según disponibilidad. Las opciones de 256 requieren Premium.")
                            listOf("Descargas nuevas").forEach{label->
                                val i=1
                                Text(label,style=MaterialTheme.typography.titleMedium)
                                (if(i==0) com.simohypers.limusic.common.STREAM_QUALITY.items else QUALITY.items).forEachIndexed{n,item->
                                    val v=item.toString()
                                    TextButton(onClick={scope.launch{if(i==0)store.setQuality(v) else store.setDownloadQuality(v)}}){
                                        Text((if(v==(if(i==0)com.simohypers.limusic.common.STREAM_QUALITY.normalize(quality) else QUALITY.normalize(download)))"✓ " else "")+listOf("Ahorro · 66 kbps","Normal · 129 kbps","Opus · 256 kbps","AAC · 256 kbps")[n])
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    },confirmButton={TextButton(onClick=close){Text("Cerrar")}})
}

private fun clean71(s:String)=s.trim().lowercase().replace('á','a').replace('é','e').replace('í','i').replace('ó','o').replace('ú','u').replace('ü','u')

@Composable private fun AudioToggle(name:String,value:Boolean,change:(Boolean)->Unit){
    Row(verticalAlignment=Alignment.CenterVertically){Text(name,Modifier.weight(1f));Switch(checked=value,onCheckedChange=change)}
}
@Composable private fun AudioDb(name:String,v:Float,range:ClosedFloatingPointRange<Float>,change:(Float)->Unit){
    var local by remember(v){mutableStateOf(v)}
    Text("$name · $local dB")
    Slider(value=local,onValueChange={local=kotlin.math.round(it*2)/2f},onValueChangeFinished={change(local)},valueRange=range)
}
