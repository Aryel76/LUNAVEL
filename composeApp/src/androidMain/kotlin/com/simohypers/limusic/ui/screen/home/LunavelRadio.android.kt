package com.simohypers.limusic.ui.screen.home

import android.content.Context
import android.content.Intent
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.simohypers.limusic.domain.mediaservice.handler.MediaPlayerHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.koin.compose.koinInject
import java.net.URL
import java.net.URLEncoder
import javax.net.ssl.HttpsURLConnection

private data class Station(val id:String,val name:String,val url:String,val country:String,val tags:String) {
    fun json()=JSONObject().put("stationuuid",id).put("name",name).put("url_resolved",url).put("country",country).put("tags",tags)
}
private fun parseStations(json:String):List<Station> {
    val a=JSONArray(json)
    return (0 until a.length()).mapNotNull { i ->
        val o=a.optJSONObject(i) ?: return@mapNotNull null
        val url=o.optString("url_resolved")
        if(!url.startsWith("https://")) return@mapNotNull null
        val id=o.optString("stationuuid");val name=o.optString("name").trim()
        if(id.isBlank()||name.isBlank()) null else Station(id,name,url,o.optString("country"),o.optString("tags"))
    }.distinctBy{it.id}
}
private suspend fun stations(country:String,query:String,tag:String):List<Station> = withContext(Dispatchers.IO) {
    fun esc(s:String)=URLEncoder.encode(s,"UTF-8")
    val path="/json/stations/search?hidebroken=true&order=clickcount&reverse=true&limit=100&countrycode=${esc(country)}&name=${esc(query)}&tag=${esc(tag)}"
    var error:Exception?=null
    for(host in listOf("de1.api.radio-browser.info","de2.api.radio-browser.info","nl1.api.radio-browser.info")) {
        try {
            val conn=URL("https://"+host+path).openConnection() as HttpsURLConnection
            conn.connectTimeout=6000;conn.readTimeout=8000
            conn.setRequestProperty("User-Agent","LUNAVEL/4.0 (ARIELMOON)")
            try { return@withContext parseStations(conn.inputStream.bufferedReader().use{it.readText()}) } finally { conn.disconnect() }
        } catch(e:CancellationException){throw e} catch(e:Exception){error=e}
    }
    throw error ?: IllegalStateException("Radio no disponible")
}

/** Radio keeps playing in a dedicated Android foreground service. */
@Composable
actual fun LunavelRadioDialog(onClose:()->Unit) {
    val context=LocalContext.current
    val handler=koinInject<MediaPlayerHandler>()
    val prefs=remember{context.getSharedPreferences("lunavel_radio",Context.MODE_PRIVATE)}
    val scope=rememberCoroutineScope()
    var country by remember{mutableStateOf("AR")}
    var query by remember{mutableStateOf("")}
    var tag by remember{mutableStateOf("")}
    var results by remember{mutableStateOf<List<Station>>(emptyList())}
    var favorites by remember{mutableStateOf(runCatching{parseStations(prefs.getString("favorites","[]") ?: "[]")}.getOrDefault(emptyList()))}
    var onlyFav by remember{mutableStateOf(false)}
    var loading by remember{mutableStateOf(false)}
    var directoryStatus by remember{mutableStateOf("Elegí una emisora")}
    val status by LunavelRadioService.status.collectAsStateWithLifecycle()
    fun stop() {context.stopService(Intent(context,LunavelRadioService::class.java))}
    fun play(s:Station) {
        try {
            handler.player.pause()
            val intent=Intent(context,LunavelRadioService::class.java).putExtra("station_name",s.name).putExtra("station_url",s.url)
            context.startForegroundService(intent)
        } catch(e:Exception){directoryStatus="No se pudo iniciar la radio"}
    }
    fun load(){scope.launch{loading=true;try{results=stations(country.trim().uppercase(),query,tag);directoryStatus=if(results.isEmpty())"Sin resultados HTTPS" else "${results.size} emisoras"}catch(e:CancellationException){throw e}catch(e:Exception){directoryStatus="No se pudo consultar el directorio"}finally{loading=false}}}
    LaunchedEffect(Unit){load()}
    AlertDialog(onDismissRequest=onClose,title={Text("Cassy · Radio mundial")},text={
        Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(6.dp)){
            OutlinedTextField(country,{country=it.take(2)},label={Text("País ISO (AR, ES, US o vacío)")},singleLine=true)
            OutlinedTextField(query,{query=it},label={Text("Emisora")},singleLine=true)
            OutlinedTextField(tag,{tag=it},label={Text("Género")},singleLine=true)
            Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
                Button(onClick={onlyFav=false;load()},enabled=!loading){Text("Buscar")}
                OutlinedButton(onClick={onlyFav=!onlyFav}){Text(if(onlyFav)"Todas" else "Favoritas")}
            }
            if(loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            Text(directoryStatus,style=MaterialTheme.typography.bodySmall)
            Text(status,style=MaterialTheme.typography.bodySmall)
            LazyColumn(Modifier.heightIn(max=240.dp)){
                items(if(onlyFav)favorites else results,key={it.id}){s->
                    Row(Modifier.fillMaxWidth()){
                        TextButton(onClick={play(s)},modifier=Modifier.weight(1f)){Text(s.name,maxLines=2)}
                        TextButton(onClick={
                            favorites=if(favorites.any{it.id==s.id})favorites.filterNot{it.id==s.id} else favorites+s
                            val a=JSONArray();favorites.forEach{a.put(it.json())};prefs.edit().putString("favorites",a.toString()).apply()
                        }){Text(if(favorites.any{it.id==s.id})"♥" else "♡")}
                    }
                }
            }
            Text("Radio Browser · solo emisiones HTTPS. La radio continúa al cerrar el panel; podés detenerla aquí o desde su notificación.",style=MaterialTheme.typography.bodySmall)
        }
    },confirmButton={TextButton(onClick={stop()}){Text("Detener")}},dismissButton={TextButton(onClick=onClose){Text("Cerrar")}})
}
