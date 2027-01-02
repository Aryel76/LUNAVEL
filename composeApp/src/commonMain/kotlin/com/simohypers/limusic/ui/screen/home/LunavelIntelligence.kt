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
                Text("LUNAVEL · 9.1",style=MaterialTheme.typography.titleMedium)
                Text("Cassy · Tu universo musical",style=MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(Modifier.height(10.dp))
        val sections=listOf("lists" to "Listas","mix" to "DJ","audio" to "Sonido","library" to "Biblioteca","downloads" to "Descargas","radio" to "Radio")
        sections.chunked(2).forEach { pair->
            Row(Modifier.fillMaxWidth().padding(vertical=3.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                pair.forEach{(id,label)->
                    FilledTonalButton(onClick={page=id},modifier=Modifier.weight(1f).heightIn(min=48.dp),shape=MaterialTheme.shapes.medium,contentPadding=PaddingValues(6.dp)){
                        Text(label,style=MaterialTheme.typography.titleSmall)
                    }
                }
            }
        }
    }
    if(page=="lists"){
        val files=LocalUniverseFiles.current
        val library=koinInject<LocalPlaylistRepository>()
        val lists by remember{library.getAllLocalPlaylists()}.collectAsStateWithLifecycle(initialValue=emptyList())
        AlertDialog(onDismissRequest={page=""},title={Text("Listas")},text={
            LazyColumn(verticalArrangement=Arrangement.spacedBy(6.dp)){
                item{
                    Button(onClick={page="explore"},modifier=Modifier.fillMaxWidth()){Text("Explorar listas")}
                    OutlinedButton(onClick={page="smart"},modifier=Modifier.fillMaxWidth()){Text("Crear lista inteligente")}
                }
                if(files!=null)item{
                    Text("Archivos M3U8",style=MaterialTheme.typography.titleSmall)
                    TextButton(onClick=files.importList){Text("Importar desde la biblioteca")}
                    TextButton(onClick=files.export){Text("Exportar cola actual")}
                }
                item{Text("Mis listas · "+lists.size,style=MaterialTheme.typography.titleMedium)}
                items(lists){list->
                    TextButton(onClick={page="";navController.navigate(LocalPlaylistDestination(list.id))}){
                        Text(list.title+" · "+list.tracks.orEmpty().size)
                    }
                }
            }
        },confirmButton={TextButton(onClick={page=""}){Text("Cerrar")}})
    }
    if(page=="explore") ListExplorer(navController,{page="lists"},{page="mix"},{page=""})
    if(page=="audio") LunavelAudioTools(0){page=""}
    if(page=="library") LunavelAudioTools(1){page=""}
    if(page=="downloads") LunavelAudioTools(2){page=""}
    if(page=="radio") LunavelRadioDialog {page=""}
    if(page=="mix") LunavelMixDialog { page="" }
    if(page=="smart") LunavelSmartPlaylistDialog(navController,{page="lists"}) { page="" }
}

@Composable
fun LunavelMixDialog(onClose: () -> Unit) {
    val store = koinInject<DataStoreManager>()
    val scope = rememberCoroutineScope()
    val handler = koinInject<MediaPlayerHandler>()
    val decks by LunavelMixState.decks.collectAsStateWithLifecycle()
    val curve by store.getString(LunavelMixState.CURVE_KEY).collectAsStateWithLifecycle(initialValue=null)
    var feedback by remember {mutableStateOf("")}
    val crossfade by store.crossfadeEnabled.collectAsStateWithLifecycle(initialValue=DataStoreManager.FALSE)
    val duration by store.crossfadeDuration.collectAsStateWithLifecycle(initialValue=5000)
    val normalize by store.normalizeVolume.collectAsStateWithLifecycle(initialValue=DataStoreManager.FALSE)
    val endless by store.endlessQueue.collectAsStateWithLifecycle(initialValue=DataStoreManager.FALSE)
    AlertDialog(onDismissRequest=onClose,title={Text("DJ · Mezcla")},text={
        Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            var djTab by remember{mutableStateOf(0)}
            Row(Modifier.horizontalScroll(rememberScrollState())){
                listOf("Mezcla","Marcas y bucle","Automático").forEachIndexed{i,label->
                    FilterChip(selected=djTab==i,onClick={djTab=i},label={Text(label)})
                    Spacer(Modifier.width(5.dp))
                }
            }
            DjMonitor(handler,djTab)
            if(djTab==0){
            val status by LunavelMixState.status.collectAsStateWithLifecycle()
            val pending by LunavelMixState.preparing.collectAsStateWithLifecycle()
            fun start(manual:Boolean){
                feedback=if(handler.player.requestDjMix(manual))"" else "El motor de mezcla no está disponible."
            }
            if(pending){
                LinearProgressIndicator(Modifier.fillMaxWidth())
                TextButton(onClick={handler.player.cancelDjPreparation()}){Text("Cancelar preparación")}
            }
            if(status.isNotBlank())Text(status,color=MaterialTheme.colorScheme.primary)
            if(feedback.isNotBlank())Text(feedback)
            if(!decks.active && !pending){
                Button(onClick={start(false)},modifier=Modifier.fillMaxWidth()){Text("Mezclar ahora · ${duration/1000} s")}
                OutlinedButton(onClick={start(true)},modifier=Modifier.fillMaxWidth()){Text("Mezcla manual")}
                Text("La mezcla manual espera que muevas el control hacia B. Tiempo máximo de 30 segundos.",style=MaterialTheme.typography.bodySmall)
            }
            if(decks.active){
                Text("A  ·  ${(decks.progress*100).toInt()} % del recorrido  ·  B")
                Slider(value=decks.progress,onValueChange={handler.player.setLunavelManualMix(it)},enabled=decks.manual)
                if(decks.manual)Button(onClick={handler.player.finishLunavelManualMix()}){Text("Completar hacia B")}
            }
            }
            if(djTab==2){
            val skipAlbum by store.crossfadeSkipAlbum.collectAsStateWithLifecycle(initialValue=DataStoreManager.FALSE)
            Text("Curva de transición")
            Row(Modifier.horizontalScroll(rememberScrollState())){
                listOf("nova" to "NOVA","equal_power" to "Potencia constante","linear" to "Lineal").forEach{(id,label)->
                    FilterChip(selected=(curve?:"nova")==id,onClick={scope.launch{store.putString(LunavelMixState.CURVE_KEY,id)}},label={Text(label)})
                    Spacer(Modifier.width(6.dp))
                }
            }
            Text("El modo automático cruza los temas al final. Para cambiar de inmediato usá Mezclar ahora.",style=MaterialTheme.typography.bodySmall)
            LunavelSwitch("Conservar álbumes sin fundido",skipAlbum==DataStoreManager.TRUE){v->scope.launch{store.setCrossfadeSkipAlbum(v)}}
            Button(onClick={scope.launch { store.putString(LunavelMixState.CURVE_KEY,"nova");store.setCrossfadeSkipAlbum(false);store.setCrossfadeDuration(8000);store.setCrossfadeEnabled(true);store.setNormalizeVolume(true);store.setEndlessQueue(true) }},modifier=Modifier.fillMaxWidth()) { Text(if(crossfade==DataStoreManager.TRUE && duration==8000 && endless==DataStoreManager.TRUE && normalize==DataStoreManager.TRUE && (curve?:"nova")=="nova" && skipAlbum!=DataStoreManager.TRUE)"Fiesta activada" else "Activar modo Fiesta") }
            LunavelSwitch("Fundido entre canciones",crossfade==DataStoreManager.TRUE) { scope.launch { store.setCrossfadeEnabled(it) } }
            Text("Duración: ${duration/1000} segundos")
            Slider(value=duration.coerceIn(1000,10000).toFloat(),onValueChange={v->scope.launch{store.setCrossfadeDuration((v/1000).toInt().coerceIn(1,10)*1000)}},valueRange=1000f..10000f,steps=8)
            LunavelSwitch("Normalizar volumen",normalize==DataStoreManager.TRUE) { scope.launch{store.setNormalizeVolume(it)} }
            LunavelSwitch("Cola continua",endless==DataStoreManager.TRUE) { scope.launch{store.setEndlessQueue(it)} }
            }
        }
    },confirmButton={TextButton(onClick=onClose){Text("Cerrar")}})
}

@Composable
private fun LunavelSwitch(label:String,value:Boolean,onChange:(Boolean)->Unit) {
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) { Text(label,Modifier.weight(1f));Switch(checked=value,onCheckedChange=onChange) }
}

@Composable
private fun LunavelSmartPlaylistDialog(navController:NavController,toLists:()->Unit,onClose:()->Unit) {
    val search=koinInject<SearchRepository>()
    val library=koinInject<LocalPlaylistRepository>()
    val handler=koinInject<MediaPlayerHandler>()
    val store=koinInject<DataStoreManager>()
    val scope=rememberCoroutineScope()
    var step by remember{mutableStateOf(0)}
    var genre by remember{mutableStateOf("Cuarteto")}
    var artists by remember{mutableStateOf("")}
    var era by remember{mutableStateOf("")}
    var language by remember{mutableStateOf("")}
    var country by remember{mutableStateOf("")}
    var mood by remember{mutableStateOf("Fiesta")}
    var forbidden by remember{mutableStateOf("")}
    var title by remember{mutableStateOf("")}
    var duration by remember{mutableStateOf("60")}
    var limit by remember{mutableStateOf(0)}
    var alternate by remember{mutableStateOf(true)}
    var clean by remember{mutableStateOf(false)}
    var avoid by remember{mutableStateOf(false)}
    var singles by remember{mutableStateOf(false)}
    var busy by remember{mutableStateOf(false)}
    var task by remember{mutableStateOf<kotlinx.coroutines.Job?>(null)}
    var notice by remember{mutableStateOf("")}
    var pool by remember{mutableStateOf(emptyList<Track>())}
    var preview by remember{mutableStateOf(emptyList<Track>())}
    var banned by remember{mutableStateOf(setOf<String>())}
    var saved by remember{mutableStateOf<Long?>(null)}
    val template by remember{store.getString("smart_template9")}.collectAsStateWithLifecycle(initialValue=null)
    val minutes=duration.toIntOrNull()?:0
    val base=listOf(genre,artists).any{it.isNotBlank()}
    fun words(s:String)=s.split(',').map{it.trim()}.filter{it.isNotEmpty()}.distinct()
    fun generate(random:Boolean){
        val candidates=if(random)pool.shuffled() else pool
        val rows=candidates.map{SessionItem(it.videoId,norm8(it.artists?.firstOrNull()?.name.orEmpty()),it.durationSeconds?:0,it.isAvailable)}
        preview=smartSelection(rows,minutes,limit,alternate,banned).map{candidates[it]}
    }
    fun back(){if(step==0 || saved!=null)toLists() else {step--;notice=""}}
    fun searchTracks(){
        busy=true
        task=scope.launch{
            try{
                val tags=listOf(era,language,country,mood).filter{it.isNotBlank()}.joinToString(" ")
                val genres=words(genre)
                val names=words(artists)
                val queries=(names.map{listOf(it,genres.firstOrNull().orEmpty(),tags).joinToString(" ").trim()}+
                    genres.map{"$it $tags".trim()}+names+genres).distinct()
                val blocks=words(forbidden).map{norm8(it)}
                val queueIds=if(avoid)handler.queueData.value?.data?.listTracks.orEmpty().map{it.videoId}.toSet() else emptySet()
                val hits=mutableListOf<Track>()
                var failures=0
                queries.forEachIndexed{i,q->
                    notice="Buscando · ${i+1} de ${queries.size}"
                    val songs=try{search.getSearchDataSong(q).lastOrNull()?.data}
                    catch(e:CancellationException){throw e}catch(e:Exception){null}
                    if(songs==null)failures++ else hits.addAll(songs.map{it.toTrack()})
                }
                pool=hits.filter{t->
                    val text=norm8(t.title+" "+t.label8())
                    val seconds=t.durationSeconds?:0
                    t.isAvailable && t.videoId.isNotBlank() && t.videoId !in queueIds && seconds>0 &&
                        (!clean || !t.isExplicit) && (!singles || seconds in 90..480) &&
                        blocks.none{it in text}
                }.distinctBy{it.videoId}.distinctBy{norm8(it.title)+"|"+norm8(it.label8())}
                banned=emptySet()
                generate(false)
                if(preview.isEmpty())notice=if(failures==queries.size)"No se pudo consultar YouTube Music." else "Sin temas que entren en ese tiempo. Ampliá la duración o quitá filtros."
                else{
                    if(title.isBlank())title=listOf(genre.ifBlank{artists},mood,era).filter{it.isNotBlank()}.joinToString(" · ")
                    notice=if(failures>0)"$failures búsquedas incompletas" else ""
                    step=2
                }
            }catch(e:CancellationException){notice="Búsqueda cancelada";throw e}
            catch(e:Exception){notice="No se completó la búsqueda."}
            finally{busy=false}
        }
    }
    fun saveList(){
        busy=true
        task=scope.launch{
            var count=0
            try{
                val id=library.createLocalPlaylist(title.trim())
                saved=id
                preview.forEachIndexed{i,t->
                    notice="Guardando ${i+1} de ${preview.size}"
                    val result=library.addTrackToLocalPlaylist(id,t.toSongEntity(),"OK","OK","Error").lastOrNull()
                    if(result is LocalResource.Success)count++
                }
                notice="Guardados $count de ${preview.size} temas"
            }catch(e:CancellationException){throw e}
            catch(e:Exception){notice="Guardado interrumpido · $count temas confirmados"}
            finally{busy=false}
        }
    }
    Dialog(onDismissRequest={if(!busy)back()},properties=DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=false)){
        Surface(Modifier.fillMaxSize()){
            val focus=androidx.compose.ui.platform.LocalFocusManager.current
            Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding().padding(horizontal=16.dp,vertical=6.dp)){
                Row(verticalAlignment=Alignment.CenterVertically){
                    Text(listOf("Elegí la música","Armá la selección","Revisá tu lista")[step],Modifier.weight(1f),style=MaterialTheme.typography.titleLarge)
                    TextButton(enabled=!busy,onClick={onClose()}){Text("Cerrar")}
                }
                LinearProgressIndicator(progress={ (step+1)/3f },modifier=Modifier.fillMaxWidth())
                key(step,busy,saved!=null){
                    LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(10.dp),contentPadding=PaddingValues(vertical=12.dp)){
                        if(busy)item{Text(notice);LinearProgressIndicator(Modifier.fillMaxWidth())}
                        else if(step==0){
                            item{
                                Text("Lista inteligente · 1 de 3",color=MaterialTheme.colorScheme.primary)
                                if(!template.isNullOrBlank())TextButton(onClick={
                                    val f=template.orEmpty().split("\n")
                                    if(f.size==13){
                                        genre=f[0];artists=f[1];era=f[2];language=f[3];country=f[4];mood=f[5];forbidden=f[6];duration=f[7];limit=f[8].toIntOrNull()?:0
                                        alternate=f[9].toBoolean();clean=f[10].toBoolean();avoid=f[11].toBoolean();singles=f[12].toBoolean()
                                    }
                                }){Text("Usar mi configuración guardada")}
                            }
                            item{SmartField9("Géneros separados por coma",genre){genre=it}}
                            item{SmartField9("Artistas separados por coma",artists){artists=it}}
                            item{SmartField9("Ambiente",mood){mood=it}
                                SmartChips9(listOf("Fiesta","Relax","Romántico","Entrenamiento","Viaje"),mood){mood=if(it==mood)"" else it}}
                            item{SmartField9("Año o década",era){era=it}
                                SmartChips9(listOf("2027","2026","Años 2000","Años 90","Años 80"),era){era=if(it==era)"" else it}}
                            item{SmartField9("Idioma",language){language=it}}
                            item{SmartField9("País",country){country=it}}
                            item{Text("Estos datos orientan las búsquedas en YouTube Music. También se consultan los artistas y géneros por separado.",style=MaterialTheme.typography.bodySmall)}
                        }else if(step==1){
                            item{
                                SmartField9("Duración máxima en minutos",duration){duration=it.filter{c->c.isDigit()}.take(4)}
                                SmartChips9(listOf("30","60","90","120","180","240","360"),duration){duration=it}
                                Text(if(minutes in 1..1440)time8(minutes*60L) else "Ingresá entre 1 y 1440 minutos")
                            }
                            item{
                                Text("Máximo por artista principal")
                                SmartChips9(listOf("Libre","1","2","3","5","10"),if(limit==0)"Libre" else limit.toString()){limit=it.toIntOrNull()?:0}
                            }
                            item{
                                LunavelSwitch("Alternar artistas",alternate){alternate=it}
                                LunavelSwitch("Omitir temas en cola",avoid){avoid=it}
                                LunavelSwitch("Excluir contenido marcado explícito",clean){clean=it}
                                LunavelSwitch("Solo temas de 1 min 30 a 8 min",singles){singles=it}
                            }
                            item{SmartField9("Excluir títulos o artistas, por coma",forbidden){forbidden=it}}
                            item{
                                Text("Se descartan repetidos y temas sin duración. La selección puede quedar más corta.",style=MaterialTheme.typography.bodySmall)
                                TextButton(enabled=minutes in 1..1440,onClick={scope.launch{
                                    store.putString("smart_template9",listOf(genre,artists,era,language,country,mood,forbidden,duration,limit,alternate,clean,avoid,singles).joinToString("\n"))
                                    notice="Configuración guardada"
                                }}){Text("Guardar esta configuración")}
                            }
                        }else{
                            item{
                                if(saved==null)SmartField9("Nombre de la lista",title){title=it}
                                val total=preview.sumOf{it.durationSeconds?.toLong()?:0L}
                                Text("${preview.size} temas · "+time8(total),style=MaterialTheme.typography.titleMedium)
                                Text("Tiempo disponible · "+time8(minutes*60L-total))
                                if(saved==null)Row(Modifier.horizontalScroll(rememberScrollState())){
                                    TextButton(onClick={generate(true)}){Text("Otra combinación")}
                                    TextButton(onClick={banned=emptySet();generate(false)}){Text("Restaurar selección")}
                                }
                            }
                            items(preview){track->
                                Row(verticalAlignment=Alignment.CenterVertically){
                                    Column(Modifier.weight(1f)){
                                        Text(track.title,style=MaterialTheme.typography.titleSmall)
                                        Text(track.label8()+" · "+time8((track.durationSeconds?:0).toLong()),style=MaterialTheme.typography.bodySmall)
                                    }
                                    if(saved==null)TextButton(onClick={banned=banned+track.videoId;preview=preview.filterNot{it.videoId==track.videoId}}){Text("Quitar")}
                                }
                            }
                        }
                    }
                }
                if(notice.isNotBlank()&&!busy)Text(notice,style=MaterialTheme.typography.bodySmall,maxLines=2)
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                    if(busy){
                        if(step==1)TextButton(onClick={task?.cancel()}){Text("Cancelar búsqueda")}
                    }else{
                        TextButton(onClick={focus.clearFocus();back()}){Text(if(step==0 || saved!=null)"Listas" else "Atrás")}
                        Button(modifier=Modifier.weight(1f),enabled=when(step){0->base;1->minutes in 1..1440;else->preview.isNotEmpty()&&title.isNotBlank()},onClick={
                            focus.clearFocus();notice=""
                            when(step){
                                0->step=1
                                1->searchTracks()
                                else->{val id=saved;if(id==null)saveList()else{onClose();navController.navigate(LocalPlaylistDestination(id))}}
                            }
                        }){Text(when(step){0->"Continuar";1->"Ver selección";else->if(saved==null)"Guardar lista" else "Abrir lista"})}
                    }
                }
            }
        }
    }
}

@Composable private fun SmartField9(label:String,value:String,change:(String)->Unit){
    OutlinedTextField(value,{change(it.replace("\n"," ").take(160))},Modifier.fillMaxWidth(),label={Text(label)},singleLine=true)
}

@Composable private fun SmartChips9(options:List<String>,selected:String,change:(String)->Unit){
    Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)){
        options.forEach{s->FilterChip(selected=s==selected,onClick={change(s)},label={Text(s)})}
    }
}

private data class Collection8(val id:String,val title:String,val author:String,val count:String,val image:String?,val local:Long?=null)
private fun norm8(s:String)=s.lowercase().trim().replace('á','a').replace('é','e').replace('í','i').replace('ó','o').replace('ú','u')
private fun Track.label8()=artists.orEmpty().joinToString{it.name}
private fun time8(seconds:Long)="${seconds/3600} h ${seconds/60%60} min ${seconds%60} s"

@Composable private fun ListExplorer(nav:NavController,close:()->Unit,dj:()->Unit,dismiss:()->Unit){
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
    var searching by remember{mutableStateOf(false)}
    var refresh by remember{mutableStateOf(0)}
    val focus=androidx.compose.ui.platform.LocalFocusManager.current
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
    var filtersOpen by remember{mutableStateOf(false)}
    var showHistory by remember{mutableStateOf(false)}
    var maxMinutes by remember{mutableStateOf("")}
    var creator by remember{mutableStateOf("")}
    var minCount by remember{mutableStateOf("")}
    val query=(listOf(q.trim())+tags).joinToString(" ").trim()
    LaunchedEffect(query,source,own,refresh){
        val words=norm8(query).split(" ")
        val mine=if(source==1)emptyList() else own.filter{p->words.all{it in norm8(p.title)}}.map{Collection8("local"+it.id,it.title,"Biblioteca",it.tracks.orEmpty().size.toString(),it.thumbnail,it.id)}
        results=mine;selected=emptySet();searching=false
        message=if(query.isBlank() && source!=2)"Escribí o elegí un género para buscar en YouTube Music." else ""
        if(source!=2 && query.isNotBlank()){
            searching=true
            try{
                delay(500)
                val found=kotlinx.coroutines.withTimeoutOrNull(15000L){online.getSearchDataPlaylist(query).lastOrNull()?.data}
                val more=if(found.isNullOrEmpty())kotlinx.coroutines.withTimeoutOrNull(12000L){online.getSearchDataAll(query).lastOrNull()?.data?.playlists} else null
                val mapped=(found.orEmpty()+more.orEmpty()).filter{it.browseId.isNotBlank()}.map{Collection8(it.browseId,it.title,it.author,it.itemCount,it.thumbnails.lastOrNull()?.url)}
                results=(mine+mapped).distinctBy{it.id}
                message=when{
                    found==null && more==null->"YouTube Music no respondió. Tocá Buscar para reintentar."
                    results.isEmpty()->"Sin resultados. Probá con menos palabras."
                    else->""
                }
            }catch(e:CancellationException){throw e}catch(e:Exception){message="No se pudo actualizar la búsqueda. Tocá Buscar para reintentar."}
            finally{searching=false}
        }
    }
    fun submitQuery(){
        focus.clearFocus()
        refresh++
        showHistory=false
        if(query.isNotBlank())scope.launch{store.putString("list_history8",(listOf(query)+history).distinct().take(20).joinToString("\n"))}
    }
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
        fun count(c:Collection8)=listSize9(c.count)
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
                if(busy||searching) LinearProgressIndicator(Modifier.fillMaxWidth())
                if(message.isNotBlank())Text(message,style=MaterialTheme.typography.bodySmall)
                if(!details){
                    if(searching)Text("Buscando en YouTube Music…") else if(query.isNotBlank() || rows.isNotEmpty())Text("${rows.size} listas visibles",style=MaterialTheme.typography.labelLarge)
                    LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(6.dp)){
                        item{
                            OutlinedTextField(q,{q=it},Modifier.fillMaxWidth(),enabled=!busy,label={Text("Buscar listas")},singleLine=true,keyboardOptions=androidx.compose.foundation.text.KeyboardOptions(imeAction=androidx.compose.ui.text.input.ImeAction.Search),keyboardActions=androidx.compose.foundation.text.KeyboardActions(onSearch={submitQuery()}))
                            Row(Modifier.horizontalScroll(rememberScrollState())){
                                listOf("Ambas","YouTube Music","Mis listas").forEachIndexed{i,s->TextButton(enabled=!busy,onClick={source=i;focus.clearFocus()}){Text(if(i==source)"✓ $s" else s)}}
                            }
                            Row(Modifier.horizontalScroll(rememberScrollState())){
                                listOf("Cuarteto","Cumbia","Argentina","Fiesta","2027","2026","Años 90","Años 80","Rock","Pop","Electrónica","Relax","Entrenamiento","Sesión DJ","Romántica").forEach{s->
                                    FilterChip(enabled=!busy,selected=s in tags,onClick={focus.clearFocus();tags=if(s in tags)tags-s else tags+s},label={Text(s)})
                                    Spacer(Modifier.width(5.dp))
                                }
                            }
                            Row{
                                Button(enabled=!busy,onClick={submitQuery()}){Text("Buscar")}
                                TextButton(onClick={showHistory=!showHistory}){Text("Historial")}
                                TextButton(enabled=!busy,onClick={q="";tags=emptySet();creator="";minCount="";showHistory=false;refresh++}){Text("Limpiar")}
                            }
                            if(showHistory){
                                history.forEach{s->TextButton(onClick={q=s;tags=emptySet();showHistory=false}){Text(s)}}
                                TextButton(onClick={scope.launch{store.putString("list_history8","")}}){Text("Borrar historial")}
                            }
                            TextButton(onClick={filtersOpen=!filtersOpen}){Text(if(filtersOpen)"Ocultar filtros" else "Creador y cantidad de temas")}
                            if(filtersOpen)Row{
                                OutlinedTextField(creator,{creator=it},Modifier.weight(1f),label={Text("Creador")},singleLine=true)
                                OutlinedTextField(minCount,{minCount=it.filter{c->c.isDigit()}.take(6)},Modifier.weight(1f),label={Text("Mín. temas")},singleLine=true)
                            }
                            TextButton(onClick={order=(order+1)%3}){Text("Orden · "+listOf("Relevancia","Nombre","Más temas")[order]+" · "+rows.size)}
                        }
                        if(rows.isNotEmpty())item{
                            Text("Tocá una lista para abrirla. Marcá las casillas para combinar varias.",style=MaterialTheme.typography.bodySmall)
                            Row{
                                TextButton(enabled=!busy&&!searching,onClick={selected=selected+rows.map{it.id}}){Text("Marcar visibles")}
                                TextButton(enabled=!busy,onClick={selected=emptySet()}){Text("Desmarcar")}
                            }
                        }
                        if(rows.isEmpty() && results.isNotEmpty())item{Text("Los filtros ocultan todos los resultados.")}
                        items(rows){p->
                            Card(onClick={
                                focus.clearFocus()
                                if(p.local!=null)nav.navigate(LocalPlaylistDestination(p.local))
                                else nav.navigate(com.simohypers.limusic.ui.navigation.destination.list.PlaylistDestination(p.id))
                                dismiss()
                            },enabled=!busy){
                                Row(Modifier.fillMaxWidth().padding(8.dp),verticalAlignment=Alignment.CenterVertically){
                                    coil3.compose.AsyncImage(model=p.image,contentDescription=null,modifier=Modifier.size(52.dp))
                                    Column(Modifier.weight(1f).padding(horizontal=8.dp)){
                                        Text(p.title,style=MaterialTheme.typography.titleMedium)
                                        Text(p.author+" · "+p.count,style=MaterialTheme.typography.bodySmall)
                                    }
                                    Checkbox(checked=p.id in selected,enabled=!busy&&!searching,onCheckedChange={on->selected=toggleList9(selected,p.id,on)})
                                }
                            }
                        }
                    }
                    if(selected.isNotEmpty())Button(modifier=Modifier.fillMaxWidth(),enabled=!busy&&!searching,onClick={
                        val picks=results.filter{it.id in selected}
                        work{
                            val all=mutableListOf<Track>()
                            var failures=0
                            picks.forEachIndexed{i,p->
                                message="Leyendo lista ${i+1} de ${picks.size}"
                                val batch=try{
                                    if(p.local!=null)local.getFullPlaylistTracks(p.local).map{it.toTrack()}
                                    else {
                                        val full=kotlinx.coroutines.withTimeoutOrNull(30000L){remote.getFullPlaylistData(p.id,"vistas").lastOrNull()?.data?.tracks}
                                        if(!full.isNullOrEmpty())full else {
                                            val page=kotlinx.coroutines.withTimeoutOrNull(12000L){remote.getPlaylistData(p.id,"vistas").lastOrNull()?.data}
                                            if(page!=null && page.second.isNullOrBlank())page.first.tracks else emptyList()
                                        }
                                    }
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

@Composable private fun DjMonitor(handler:MediaPlayerHandler,djTab:Int){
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
    if(djTab!=1)return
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
