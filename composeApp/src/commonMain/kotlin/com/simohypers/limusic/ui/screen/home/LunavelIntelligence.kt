package com.simohypers.limusic.ui.screen.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.simohypers.limusic.domain.repository.PlaylistRepository
import com.simohypers.limusic.domain.data.model.browse.album.Track
import kotlinx.coroutines.delay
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
                Text("LUNAVEL · 9.0",style=MaterialTheme.typography.titleMedium)
                Text("Cassy · Tu universo musical",style=MaterialTheme.typography.bodySmall)
            }
        }
        Button(onClick={page="lists"},modifier=Modifier.fillMaxWidth()){Text("Explorar listas")}
        OutlinedButton(onClick={page="audio"},modifier=Modifier.fillMaxWidth()){Text("Sonido · Biblioteca · Descargas")}
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick={page="mix"},modifier=Modifier.weight(1f)) { Text("DJ · Mezcla") }
            OutlinedButton(onClick={page="smart"},modifier=Modifier.weight(1f)) { Text("Listas Smart") }
        }
        OutlinedButton(onClick={page="radio"},modifier=Modifier.fillMaxWidth()){Text("Radio mundial · AM / FM online")}
    }
    if(page=="lists") ListExplorer({page=""},{page="mix"})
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
    AlertDialog(onDismissRequest=onClose,title={Text("LUNAVEL · DJ · Mezcla")},text={
        Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            DjMonitor(handler)
            Slider(value=decks.progress,onValueChange={handler.player.setLunavelManualMix(it)},enabled=decks.active&&decks.manual)
            Row(horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                OutlinedButton(onClick={feedback=if(handler.player.startLunavelManualMix())"Mezcla iniciada" else "Esperá a que la siguiente pista esté preparada."},enabled=!decks.active,modifier=Modifier.weight(1f)){Text("Mezclar")}
                OutlinedButton(onClick={handler.player.finishLunavelManualMix()},enabled=decks.active&&decks.manual,modifier=Modifier.weight(1f)){Text("Finalizar")}
            }
            Text("Hasta 30 s de mezcla manual. El cierre es automático al final del intervalo.",style=MaterialTheme.typography.bodySmall)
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

private data class Collection8(val id:String,val title:String,val author:String,val count:String,val image:String?,val local:Long?=null)
private fun norm8(s:String)=s.lowercase().trim().replace('á','a').replace('é','e').replace('í','i').replace('ó','o').replace('ú','u')
private fun Track.label8()=artists.orEmpty().joinToString{it.name}
private fun time8(seconds:Long)="${seconds/3600} h ${seconds/60%60} min ${seconds%60} s"

@Composable private fun ListExplorer(close:()->Unit,dj:()->Unit){
    val online=koinInject<SearchRepository>()
    val remote=koinInject<PlaylistRepository>()
    val local=koinInject<LocalPlaylistRepository>()
    val store=koinInject<DataStoreManager>()
    val handler=koinInject<MediaPlayerHandler>()
    val scope=rememberCoroutineScope()
    val own by remember{local.getAllLocalPlaylists()}.collectAsStateWithLifecycle(initialValue=emptyList())
    val past by remember{store.getString("list_history8")}.collectAsStateWithLifecycle(initialValue=null)
    val history=past.orEmpty().lines().filter{it.isNotBlank()}
    var q by remember{mutableStateOf("")}
    var tags by remember{mutableStateOf(setOf<String>())}
    var source by remember{mutableStateOf(0)}
    var results by remember{mutableStateOf(emptyList<Collection8>())}
    var selected by remember{mutableStateOf(setOf<String>())}
    var tracks by remember{mutableStateOf(emptyList<Track>())}
    var skip by remember{mutableStateOf(setOf<Int>())}
    var filter by remember{mutableStateOf("")}
    var name by remember{mutableStateOf("")}
    var busy by remember{mutableStateOf(false)}
    var message by remember{mutableStateOf("")}
    var order by remember{mutableStateOf(0)}
    var unique by remember{mutableStateOf(true)}
    var details by remember{mutableStateOf(false)}
    var showHistory by remember{mutableStateOf(false)}
    var maxMinutes by remember{mutableStateOf("")}
    var creator by remember{mutableStateOf("")}
    var minCount by remember{mutableStateOf("")}
    fun work(action:suspend ()->Unit){
        if(busy)return
        busy=true
        scope.launch{
            try{action()}catch(e:CancellationException){throw e}
            catch(e:Exception){message="Operación interrumpida. Revisá la conexión y las listas guardadas."}
            finally{busy=false}
        }
    }
    val liveQueue by handler.queueData.collectAsStateWithLifecycle()
    var alternate by remember{mutableStateOf(false)}
    var avoidQueue by remember{mutableStateOf(false)}
    val input=remember(tracks){tracks.map{SessionItem(it.videoId,norm8(it.artists?.firstOrNull()?.name.orEmpty()),it.durationSeconds?:0,it.isAvailable)}}
    val planned=remember(input,skip,unique,maxMinutes,alternate,avoidQueue,liveQueue){
        planSession(input,skip,unique,maxMinutes.toIntOrNull(),alternate,if(avoidQueue)liveQueue?.data?.listTracks.orEmpty().map{it.videoId}.toSet() else emptySet())
    }
    val chosen=remember(tracks,planned){planned.map{tracks[it]}}
    val positions=remember(planned){planned.withIndex().associate{it.value to it.index+1}}
    val visible=remember(tracks,filter){tracks.indices.filter{i->norm8(tracks[i].title+" "+tracks[i].label8()).contains(norm8(filter))}}
    val rows=remember(results,creator,minCount,order){
        fun count(c:Collection8)=c.count.filter{it.isDigit()}.toIntOrNull()?:0
        val matches=results.filter{norm8(it.author).contains(norm8(creator)) && count(it)>=(minCount.toIntOrNull()?:0)}
        when(order){1->matches.sortedBy{norm8(it.title)};2->matches.sortedByDescending{count(it)};else->matches}
    }
    fun back(){if(details){details=false;message=""}else close()}
    Dialog(onDismissRequest={if(!busy)back()},properties=DialogProperties(usePlatformDefaultWidth=false)){
        Surface(Modifier.fillMaxSize()){
            Column(Modifier.safeDrawingPadding().padding(14.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
                Row(verticalAlignment=Alignment.CenterVertically){
                    Text(if(details)"Preparar sesión" else "Explorar listas",Modifier.weight(1f),style=MaterialTheme.typography.titleLarge)
                    TextButton(onClick={back()},enabled=!busy){Text(if(details)"Volver" else "Cerrar")}
                }
                if(busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                if(message.isNotBlank())Text(message,style=MaterialTheme.typography.bodySmall)
                if(!details){
                    LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(6.dp)){
                        item{
                            OutlinedTextField(q,{q=it},Modifier.fillMaxWidth(),label={Text("Género, artista, país, año o temática")},singleLine=true)
                            Row(Modifier.horizontalScroll(rememberScrollState())){
                                listOf("Ambas","YouTube Music","Mis listas").forEachIndexed{i,s->TextButton(onClick={source=i}){Text(if(i==source)"✓ $s" else s)}}
                            }
                            Row(Modifier.horizontalScroll(rememberScrollState())){
                                listOf("Cuarteto","Cumbia","Argentina","Fiesta","2027","2026","Años 90","Años 80","Rock","Pop","Electrónica","Relax","Entrenamiento","Sesión DJ","Romántica").forEach{s->
                                    FilterChip(selected=s in tags,onClick={tags=if(s in tags)tags-s else tags+s},label={Text(s)})
                                    Spacer(Modifier.width(5.dp))
                                }
                            }
                            Row{
                                Button(enabled=!busy,onClick={
                                    val query=(listOf(q)+tags).joinToString(" ").trim()
                                    val origin=source
                                    work{
                                        message="Buscando…";selected=emptySet()
                                        val words=norm8(query).split(" ")
                                        val mine=if(origin==1)emptyList() else own.filter{p->words.all{it in norm8(p.title)}}.map{Collection8("local"+it.id,it.title,"Biblioteca",it.tracks.orEmpty().size.toString(),it.thumbnail,it.id)}
                                        results=mine
                                        val response=if(origin==2 || query.isBlank())null else online.getSearchDataPlaylist(query).lastOrNull()
                                        val found=response?.data.orEmpty().map{Collection8(it.browseId,it.title,it.author,it.itemCount,it.thumbnails.lastOrNull()?.url)}
                                        results=(mine+found).distinctBy{it.id}
                                        message=when{
                                            origin!=2 && query.isBlank()->"Escribí algo para buscar en YouTube Music."
                                            origin!=2 && response?.data==null->"No se pudo consultar YouTube Music."
                                            else->"${results.size} listas encontradas"
                                        }
                                        if(query.isNotBlank())store.putString("list_history8",(listOf(query)+history).distinct().take(20).joinToString("\n"))
                                    }
                                }){Text("Buscar")}
                                TextButton(onClick={showHistory=!showHistory}){Text("Historial")}
                                TextButton(onClick={q="";tags=emptySet();creator="";minCount=""}){Text("Limpiar")}
                            }
                            if(showHistory){
                                history.forEach{s->TextButton(onClick={q=s;tags=emptySet();showHistory=false}){Text(s)}}
                                TextButton(onClick={scope.launch{store.putString("list_history8","")}}){Text("Borrar historial")}
                            }
                            Row{
                                OutlinedTextField(creator,{creator=it},Modifier.weight(1f),label={Text("Creador")},singleLine=true)
                                OutlinedTextField(minCount,{minCount=it.filter{c->c.isDigit()}.take(6)},Modifier.weight(1f),label={Text("Mín. temas")},singleLine=true)
                            }
                            TextButton(onClick={order=(order+1)%3}){Text("Orden · "+listOf("Relevancia","Nombre","Más temas")[order]+" · "+rows.size)}
                        }
                        items(rows){p->
                            Card(onClick={selected=if(p.id in selected)selected-p.id else selected+p.id},enabled=!busy){
                                Row(Modifier.fillMaxWidth().padding(8.dp),verticalAlignment=Alignment.CenterVertically){
                                    coil3.compose.AsyncImage(model=p.image,contentDescription=null,modifier=Modifier.size(52.dp))
                                    Column(Modifier.weight(1f).padding(horizontal=8.dp)){
                                        Text(p.title,style=MaterialTheme.typography.titleMedium)
                                        Text(p.author+" · "+p.count,style=MaterialTheme.typography.bodySmall)
                                    }
                                    Checkbox(checked=p.id in selected,onCheckedChange=null)
                                }
                            }
                        }
                    }
                    Button(modifier=Modifier.fillMaxWidth(),enabled=selected.isNotEmpty()&&!busy,onClick={
                        val picks=results.filter{it.id in selected}
                        work{
                            val all=mutableListOf<Track>()
                            var failures=0
                            picks.forEachIndexed{i,p->
                                message="Leyendo lista ${i+1} de ${picks.size}"
                                val batch=try{
                                    if(p.local!=null)local.getFullPlaylistTracks(p.local).map{it.toTrack()}
                                    else remote.getFullPlaylistData(p.id,"vistas").lastOrNull()?.data?.tracks.orEmpty()
                                }catch(e:CancellationException){throw e}catch(e:Exception){emptyList()}
                                if(batch.isEmpty())failures++ else all.addAll(batch)
                            }
                            tracks=all;skip=emptySet();filter="";maxMinutes="";name=picks.first().title;details=all.isNotEmpty()
                            message=if(failures>0)"$failures listas vacías o inaccesibles" else ""
                        }
                    }){Text("Revisar selección · "+selected.size)}
                }else{
                    val total=chosen.sumOf{it.durationSeconds?.toLong()?:0L}
                    Text("${chosen.size} de ${tracks.size} temas · "+time8(total)+if(chosen.any{it.durationSeconds==null})" o más" else "")
                    LazyColumn(Modifier.weight(1f)){
                        item{
                            OutlinedTextField(name,{name=it},Modifier.fillMaxWidth(),label={Text("Nombre de la lista nueva")},singleLine=true)
                            OutlinedTextField(maxMinutes,{maxMinutes=it.filter{c->c.isDigit()}.take(5)},label={Text("Máximo en minutos · opcional")},singleLine=true)
                            OutlinedButton(onClick={alternate=true;unique=true;avoidQueue=true;message="Cassy · orden por rondas de artistas, sin repetir identificadores ni la cola actual"}){Text("Cassy · preparar fiesta")}
                            LunavelSwitch("Alternar artistas",alternate){alternate=it}
                            LunavelSwitch("Excluir temas en cola",avoidQueue){avoidQueue=it}
                            LunavelSwitch("Evitar repetidos por ID",unique){unique=it}
                            OutlinedTextField(filter,{filter=it},Modifier.fillMaxWidth(),label={Text("Buscar tema o artista")},singleLine=true)
                            Row{
                                TextButton(onClick={skip=skip-visible.toSet()}){Text("Incluir visibles")}
                                TextButton(onClick={skip=skip+visible}){Text("Excluir visibles")}
                            }
                            Text("El máximo se aplica en orden y omite duraciones desconocidas. La búsqueda solo cambia lo visible.",style=MaterialTheme.typography.bodySmall)
                        }
                        items(visible){i->
                            val t=tracks[i]
                            Row(verticalAlignment=Alignment.CenterVertically){
                                Checkbox(checked=i !in skip && t.isAvailable,enabled=t.isAvailable&&!busy,onCheckedChange={skip=if(it)skip-i else skip+i})
                                Column(Modifier.weight(1f)){Text((positions[i]?.let{"$it · "} ?: "Fuera · ")+t.title);Text(t.label8()+" · "+(t.duration?:"—"),style=MaterialTheme.typography.bodySmall)}
                            }
                        }
                    }
                    Row{
                        Button(enabled=!busy&&chosen.isNotEmpty()&&name.isNotBlank(),modifier=Modifier.weight(1f),onClick={
                            val batch=chosen
                            work{
                                val id=local.createLocalPlaylist(name.trim())
                                var saved=0
                                batch.forEachIndexed{i,t->
                                    message="Guardando ${i+1} de ${batch.size}"
                                    if(local.addTrackToLocalPlaylist(id,t.toSongEntity(),"OK","OK","Error").lastOrNull() is LocalResource.Success)saved++
                                }
                                message="Lista nueva · $saved de ${batch.size} guardados"
                            }
                        }){Text("Guardar")}
                        Button(enabled=!busy&&chosen.isNotEmpty(),modifier=Modifier.weight(1f),onClick={work{handler.addToQueue(chosen);dj()}}){Text("Cola DJ")}
                    }
                }
            }
        }
    }
}

@Composable private fun DjMonitor(handler:MediaPlayerHandler){
    val song by handler.nowPlayingState.collectAsStateWithLifecycle()
    val queue by handler.queueData.collectAsStateWithLifecycle()
    val levels by LunavelAudioLevels.levels.collectAsStateWithLifecycle()
    val decks by LunavelMixState.decks.collectAsStateWithLifecycle()
    val state by handler.controlState.collectAsStateWithLifecycle()
    val scope=rememberCoroutineScope()
    val id=song.mediaItem.mediaId
    val prefs=koinInject<DataStoreManager>()
    val markerKey="lunavel_cue9_"+id
    val marks by remember(id){prefs.getString(markerKey)}.collectAsStateWithLifecycle(initialValue=null)
    var cue by remember(id){mutableStateOf(-1L)}
    var end by remember(id){mutableStateOf(-1L)}
    var pos by remember(id){mutableStateOf(0L)}
    LaunchedEffect(id,decks.active,state.isPlaying){
        if(decks.active)end=-1L
        while(true){
            pos=handler.player.currentPosition.coerceAtLeast(0L)
            if(state.isPlaying && !decks.active && cue>=0 && end>cue && pos>=end) handler.player.seekTo(cue)
            delay(if(end>cue && cue>=0)40L else 300L)
        }
    }
    val next=queue?.data?.listTracks?.getOrNull(handler.player.currentMediaItemIndex+1)
    val violet=androidx.compose.ui.graphics.Color(0xFFC8ADFF)
    val cyan=androidx.compose.ui.graphics.Color(0xFF69EFDF)
    Card(colors=CardDefaults.cardColors(containerColor=androidx.compose.ui.graphics.Color(0xFF141526))){
        Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){
            Text("A   "+decks.outgoing.ifBlank{song.mediaItem.metadata.title?:"Sin pista"},color=violet,maxLines=2)
            Text("B   "+decks.incoming.ifBlank{next?.title?:"Sin pista siguiente"},color=cyan,maxLines=2)
            androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(48.dp)){
                val bands=if(levels.spectrum.isEmpty())listOf(levels.left,levels.right)else levels.spectrum
                val w=size.width/bands.size
                bands.forEachIndexed{i,v->
                    val h=if(state.isPlaying)size.height*v.coerceIn(0f,1f) else 0f
                    drawRect(if(i<bands.size/2)violet else cyan,androidx.compose.ui.geometry.Offset(i*w,size.height-h),androidx.compose.ui.geometry.Size(w*.8f,h))
                }
            }
            Text(time8(pos/1000)+" · "+(levels.bpm?.let{"≈ $it BPM"}?:"Sin tempo"),color=cyan)
        }
    }
    fun send(e:com.simohypers.limusic.domain.mediaservice.handler.PlayerEvent){scope.launch{handler.onPlayerEvent(e)}}
    Row{
        TextButton(onClick={send(com.simohypers.limusic.domain.mediaservice.handler.PlayerEvent.PlayPause)}){Text(if(state.isPlaying)"Pausa" else "Reproducir")}
        TextButton(onClick={send(com.simohypers.limusic.domain.mediaservice.handler.PlayerEvent.Next)},enabled=!decks.active){Text("Siguiente")}
    }
    Row(Modifier.horizontalScroll(rememberScrollState())){
        TextButton(onClick={cue=pos;end=-1},enabled=!decks.active&&id.isNotBlank()){Text("Marcar")}
        TextButton(onClick={handler.player.seekTo(cue)},enabled=cue>=0&&!decks.active){Text("Ir a CUE")}
        TextButton(onClick={end=if(end>cue)-1L else pos},enabled=!decks.active&&cue>=0&&(end>cue||pos-cue>=1000)){Text(if(end>cue)"Salir del bucle" else "Cerrar bucle")}
    }
    val slots=List(3){marks.orEmpty().split(",").getOrNull(it)?.toLongOrNull()?:-1L}
    if(id.isNotBlank()&&!decks.active){
        Text("Marcas guardadas · tocá para fijar o saltar")
        Row(Modifier.horizontalScroll(rememberScrollState())){
            slots.forEachIndexed{i,v->
                fun setSlot(n:Long){scope.launch{prefs.putString(markerKey,slots.mapIndexed{idx,s->if(i==idx)n else s}.joinToString(","))}}
                OutlinedButton(onClick={if(v<0)setSlot(handler.player.currentPosition.coerceAtLeast(0L)) else {end=-1;handler.player.seekTo(v)}}){Text(if(v<0)"CUE ${i+1}" else time8(v/1000))}
                if(v>=0)TextButton(onClick={setSlot(-1L)}){Text("Borrar")}
            }
        }
    }
    if(cue>=0)Text("CUE · "+time8(cue/1000)+if(end>cue)" → "+time8(end/1000) else "")
}
