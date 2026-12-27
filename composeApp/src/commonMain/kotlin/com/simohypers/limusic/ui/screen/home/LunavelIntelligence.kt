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

@Composable
fun LunavelIntelligenceCard(navController: NavController) {
    var page by remember { mutableStateOf("") }
    Column(Modifier.fillMaxWidth().padding(vertical=8.dp).lunavelPanel(LocalLunavelSkin.current).padding(12.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            val cassy=when(LocalLunavelSkin.current){
                ThemePreset.AURORA_GLASS -> Res.drawable.cassy_aurora
                ThemePreset.RETRO_CASSETTE -> Res.drawable.cassy_retro
                ThemePreset.VINYL_STUDIO -> Res.drawable.cassy_vinyl
                ThemePreset.NEON_PULSE -> Res.drawable.cassy_neon
                ThemePreset.EDITORIAL_MINIMAL -> Res.drawable.cassy_editorial
                else -> Res.drawable.mono
            }
            Image(painterResource(cassy),contentDescription="Cassy",modifier=Modifier.size(52.dp))
            Column(Modifier.weight(1f)) {
                Text("LUNAVEL · 7.1",style=MaterialTheme.typography.titleMedium)
                Text("Cassy · Tu universo musical",style=MaterialTheme.typography.bodySmall)
            }
        }
        Button(onClick={page="audio"},modifier=Modifier.fillMaxWidth()){Text("Sonido · Biblioteca · Descargas")}
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick={page="mix"},modifier=Modifier.weight(1f)) { Text("DJ Automix") }
            OutlinedButton(onClick={page="smart"},modifier=Modifier.weight(1f)) { Text("Listas Smart") }
        }
        OutlinedButton(onClick={page="radio"},modifier=Modifier.fillMaxWidth()){Text("Radio mundial · AM / FM online")}
    }
    if(page=="audio") LunavelAudioTools {page=""}
    if(page=="radio") LunavelRadioDialog {page=""}
    if(page=="mix") LunavelMixDialog { page="" }
    if(page=="smart") LunavelSmartPlaylistDialog(navController) { page="" }
}

@Composable
fun LunavelMixDialog(onClose: () -> Unit) {
    val store = koinInject<DataStoreManager>()
    val scope = rememberCoroutineScope()
    val handler = koinInject<MediaPlayerHandler>()
    val decks by LunavelMixState.decks.collectAsStateWithLifecycle()
    val curve by store.getString(LunavelMixState.CURVE_KEY).collectAsStateWithLifecycle(initialValue=null)
    val economy by store.getString(LunavelMixState.ECONOMY_KEY).collectAsStateWithLifecycle(initialValue=null)
    val outputs by handler.player.audioOutputs.collectAsStateWithLifecycle()
    val output=outputs.firstOrNull{it.isActive}
    var feedback by remember {mutableStateOf("")}
    val crossfade by store.crossfadeEnabled.collectAsStateWithLifecycle(initialValue=DataStoreManager.FALSE)
    val duration by store.crossfadeDuration.collectAsStateWithLifecycle(initialValue=5000)
    val normalize by store.normalizeVolume.collectAsStateWithLifecycle(initialValue=DataStoreManager.FALSE)
    val endless by store.endlessQueue.collectAsStateWithLifecycle(initialValue=DataStoreManager.FALSE)
    val eq by store.equalizerEnabled.collectAsStateWithLifecycle(initialValue=DataStoreManager.FALSE)
    var showEq by remember { mutableStateOf(false) }
    val levels by LunavelAudioLevels.levels.collectAsStateWithLifecycle()
    val sound by LunavelAudioLevels.settings.collectAsStateWithLifecycle()
    val autoProfile by store.getString("lunavel_auto_profiles").collectAsStateWithLifecycle(initialValue=null)
    fun saveSound(next:LunavelSoundSettings) {
        val key=if(autoProfile=="true" && output!=null) LunavelMixState.profileKey(output.kind.name+"_"+output.name) else LunavelSoundSettings.KEY
        LunavelAudioLevels.configure(next)
        scope.launch { store.putString(key,next.encode()) }
    }
    AlertDialog(onDismissRequest=onClose,title={Text("LUNAVEL · DJ Automix")},text={
        Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text("BPM estimado del audio local: "+(levels.bpm?.toString() ?: "analizando…"))
            Text("Bandeja A · "+(decks.outgoing.ifBlank{"Sin mezcla activa"}))
            Text("Bandeja B · "+(decks.incoming.ifBlank{"Siguiente canción preparada por el motor"}))
            Slider(value=decks.progress,onValueChange={handler.player.setLunavelManualMix(it)},enabled=decks.active&&decks.manual)
            Row(horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                OutlinedButton(onClick={feedback=if(handler.player.startLunavelManualMix())"Mezcla iniciada" else "Esperá a que la siguiente pista esté preparada."},enabled=!decks.active,modifier=Modifier.weight(1f)){Text("Mezclar")}
                OutlinedButton(onClick={handler.player.finishLunavelManualMix()},enabled=decks.active&&decks.manual,modifier=Modifier.weight(1f)){Text("Finalizar")}
            }
            Text("Mezcla manual acotada a 15 s, sin beatmatching.",style=MaterialTheme.typography.bodySmall)
            if(feedback.isNotBlank()) Text(feedback)
            LunavelSwitch("Curva de potencia constante",curve=="equal_power"){scope.launch{store.putString(LunavelMixState.CURVE_KEY,if(it)"equal_power" else "linear")}}
            LunavelSwitch("Ahorro de batería",economy=="true"){scope.launch{store.putString(LunavelMixState.ECONOMY_KEY,it.toString())}}
            Button(onClick={scope.launch { store.setCrossfadeDuration(8000);store.setCrossfadeEnabled(true);store.setNormalizeVolume(true);store.setEndlessQueue(true) }},modifier=Modifier.fillMaxWidth()) { Text("Activar modo Fiesta") }
            LunavelSwitch("Fundido entre canciones",crossfade==DataStoreManager.TRUE) { scope.launch { store.setCrossfadeEnabled(it) } }
            Text("Duración: ${duration/1000} segundos")
            Slider(value=duration.coerceIn(1000,10000).toFloat(),onValueChange={v->scope.launch{store.setCrossfadeDuration((v/1000).toInt().coerceIn(1,10)*1000)}},valueRange=1000f..10000f,steps=8)
            LunavelSwitch("Normalizar volumen",normalize==DataStoreManager.TRUE) { scope.launch{store.setNormalizeVolume(it)} }
            LunavelSwitch("Cola continua",endless==DataStoreManager.TRUE) { scope.launch{store.setEndlessQueue(it)} }
            LunavelSwitch("Ecualizador integrado",eq==DataStoreManager.TRUE) { scope.launch{store.setEqualizerType(DataStoreManager.EQUALIZER_TYPE_BUILT_IN);store.setEqualizerEnabled(it)} }
            OutlinedButton(onClick={showEq=!showEq}) { Text(if(showEq) "Ocultar ecualizador" else "Sound Studio") }
            if(showEq) {
                LunavelSwitch("Omitir efectos PCM",sound.bypass){ saveSound(sound.copy(bypass=it)) }
                LunavelSwitch("Compresor estéreo",sound.compressor){ saveSound(sound.copy(compressor=it)) }
                LunavelSwitch("Modo noche",sound.night){ saveSound(sound.copy(night=it)) }
                Text("Presencia vocal · "+(100*sound.presence).toInt()+"%")
                Slider(value=sound.presence,onValueChange={saveSound(sound.copy(presence=it))})
                Text("Balance estéreo")
                Slider(value=sound.balance,onValueChange={saveSound(sound.copy(balance=it))},valueRange=-1f..1f)
                OutlinedButton(onClick={saveSound(sound.copy(normalize=!sound.normalize))}) { Text(if(sound.normalize) "Volumen uniforme: activado" else "Volumen uniforme: desactivado") }
                Text("Graves: "+sound.bassDb.toInt()+" dB")
                Slider(value=sound.bassDb,onValueChange={saveSound(sound.copy(bassDb=it))},valueRange=0f..6f,steps=5)
                Text("Amplitud estéreo: "+(sound.width*100).toInt()+"%")
                Slider(value=sound.width,onValueChange={saveSound(sound.copy(width=it))},valueRange=0f..1.5f)
                Text("Efectos para PCM estéreo local. No se aplican al audio remoto.",style=MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick={saveSound(LunavelSoundSettings())}){Text("Restablecer sonido")}
                Text("Salida: "+(output?.name ?: "Predeterminada"),style=MaterialTheme.typography.bodySmall)
                if(output!=null) {
                    val key=LunavelMixState.profileKey(output.kind.name+"_"+output.name)
                    Row(horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                        OutlinedButton(onClick={scope.launch{store.putString(key,sound.encode());feedback="Perfil guardado para "+output.name}},modifier=Modifier.weight(1f)){Text("Guardar perfil")}
                        OutlinedButton(onClick={scope.launch{val raw=store.getString(key).first();if(raw==null)feedback="No hay perfil guardado" else {saveSound(LunavelSoundSettings.parse(raw));feedback="Perfil aplicado"}}},modifier=Modifier.weight(1f)){Text("Aplicar perfil")}
                    }
                }
                EqualizerSection()
            }
        }
    },confirmButton={TextButton(onClick=onClose){Text("Cerrar")}})
}

@Composable
private fun LunavelSwitch(label:String,value:Boolean,onChange:(Boolean)->Unit) {
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) { Text(label,Modifier.weight(1f));Switch(checked=value,onCheckedChange=onChange) }
}

@Composable
private fun LunavelSmartPlaylistDialog(navController:NavController,onClose:()->Unit) {
    val search=koinInject<SearchRepository>()
    val library=koinInject<LocalPlaylistRepository>()
    val scope=rememberCoroutineScope()
    var genre by remember { mutableStateOf("Cuarteto") }
    var decade by remember { mutableStateOf("") }
    var mood by remember { mutableStateOf("Fiesta") }
    var minutes by remember { mutableStateOf(60f) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var playlistId by remember { mutableStateOf<Long?>(null) }
    AlertDialog(onDismissRequest={if(!busy)onClose()},title={Text("Crear lista inteligente")},text={
        Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(genre,{genre=it},label={Text("Género o artista")},singleLine=true)
            OutlinedTextField(decade,{decade=it},label={Text("Década o idioma (opcional)")},singleLine=true)
            OutlinedTextField(mood,{mood=it},label={Text("Ambiente")},singleLine=true)
            Text("Duración objetivo: ${minutes.toInt()} min")
            Slider(value=minutes,onValueChange={minutes=it},valueRange=15f..180f,steps=10,enabled=!busy)
            Text("Usa resultados musicales y duración conocida; no analiza BPM ni garantiza una duración exacta.",style=MaterialTheme.typography.bodySmall)
            if(busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if(message.isNotEmpty()) Text(message)
        }
    },confirmButton={
        TextButton(enabled=!busy&&genre.isNotBlank(),onClick={
            if(playlistId!=null){ val id=playlistId!!;onClose();navController.navigate(LocalPlaylistDestination(id)) }
            else scope.launch {
                busy=true
                message=""
                try {
                    val query=listOf(genre,decade,mood).map{it.trim()}.filter{it.isNotEmpty()}.joinToString(" ")
                    val queries=listOf(query,genre.trim()+" "+decade.trim(),genre.trim()+" "+mood.trim()).map{it.trim()}.distinct()
                    val hits=queries.flatMap{search.getSearchDataSong(it).lastOrNull()?.data.orEmpty()}.distinctBy{it.videoId}.distinctBy{(it.title.orEmpty().trim().lowercase()+"|"+it.artists.orEmpty().joinToString{a->a.name}.lowercase())}
                    val chosen=mutableListOf<com.simohypers.limusic.domain.data.entities.SongEntity>()
                    var seconds=0
                    for(hit in hits) {
                        val length=hit.durationSeconds ?: 0
                        if(length<=0||seconds+length>minutes.toInt()*60) continue
                        chosen.add(hit.toTrack().toSongEntity())
                        seconds+=length
                    }
                    if(chosen.isEmpty()) message="No se encontraron canciones con duración conocida. Probá otra búsqueda."
                    else {
                        val id=library.createLocalPlaylist("Smart · "+query)
                        var saved=0
                        for(song in chosen) {
                            val result=library.addTrackToLocalPlaylist(id,song,"OK","OK","Error").lastOrNull()
                            if(result is LocalResource.Success) saved++
                        }
                        playlistId=id
                        message="Lista creada: $saved de ${chosen.size} canciones. Selección prevista: ${seconds/60} min."
                    }
                } catch(e:CancellationException){throw e} catch(e:Exception){message="No se pudo completar la lista. Revisá la conexión y la biblioteca."} finally {busy=false}
            }
        }) { Text(if(playlistId!=null) "Abrir lista" else "Generar") }
    },dismissButton={TextButton(onClick=onClose,enabled=!busy){Text("Cerrar")}})
}
