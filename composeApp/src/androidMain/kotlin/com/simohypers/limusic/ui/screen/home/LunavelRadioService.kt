package com.simohypers.limusic.ui.screen.home

import android.app.Service
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.IBinder
import android.os.PowerManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class LunavelRadioService : Service() {
    private var player: MediaPlayer?=null
    private var request: AudioFocusRequest?=null
    private lateinit var manager: AudioManager
    private var stationName=""
    override fun onCreate(){
        super.onCreate()
        manager=getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val nm=getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel(CHANNEL,"LUNAVEL Radio",NotificationManager.IMPORTANCE_LOW))
    }
    override fun onBind(intent:Intent?):IBinder?=null
    private fun notification(message:String):Notification {
        val stop=PendingIntent.getService(this,101,Intent(this,LunavelRadioService::class.java).setAction(STOP),PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val launch=packageManager.getLaunchIntentForPackage(packageName)
        val open=launch?.let{PendingIntent.getActivity(this,102,it,PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)}
        return Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle("LUNAVEL Radio · "+stationName).setContentText(message).setOngoing(true)
            .setContentIntent(open).addAction(Notification.Action.Builder(android.R.drawable.ic_media_pause,"Detener",stop).build()).build()
    }
    private fun releasePlayer(){
        player?.release();player=null
        request?.let{manager.abandonAudioFocusRequest(it)};request=null
    }
    override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int {
        if(intent?.action==STOP){stopSelf();return START_NOT_STICKY}
        val url=intent?.getStringExtra("station_url") ?: run {stopSelf();return START_NOT_STICKY}
        if(!url.startsWith("https://")){stopSelf();return START_NOT_STICKY}
        stationName=intent?.getStringExtra("station_name").orEmpty().take(160)
        startForeground(ID,notification("Conectando"))
        releasePlayer()
        try {
            val attrs=AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
            val focus=AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN).setAudioAttributes(attrs).setOnAudioFocusChangeListener{change->
                when(change){
                    AudioManager.AUDIOFOCUS_LOSS,AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> stopSelf()
                    AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> player?.setVolume(.2f,.2f)
                    AudioManager.AUDIOFOCUS_GAIN -> player?.setVolume(1f,1f)
                }
            }.build()
            if(manager.requestAudioFocus(focus)!=AudioManager.AUDIOFOCUS_REQUEST_GRANTED){mutable.value="No hay foco de audio";stopSelf();return START_NOT_STICKY}
            request=focus
            val p=MediaPlayer();player=p
            p.setAudioAttributes(attrs);p.setWakeMode(this,PowerManager.PARTIAL_WAKE_LOCK)
            p.setOnPreparedListener{if(player===it){it.start();mutable.value="En vivo · "+stationName;(getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify(ID,notification("En vivo"))}}
            p.setOnErrorListener{_,_,_->mutable.value="Emisora no disponible";stopSelf();true}
            mutable.value="Conectando · "+stationName
            p.setDataSource(url);p.prepareAsync()
        } catch(e:Exception){mutable.value="Emisora no disponible";stopSelf()}
        return START_NOT_STICKY
    }
    override fun onDestroy(){
        releasePlayer()
        stopForeground(STOP_FOREGROUND_REMOVE)
        if(!mutable.value.contains("no disponible")&&!mutable.value.contains("foco"))mutable.value="Radio detenida"
        super.onDestroy()
    }
    companion object{
        private const val CHANNEL="lunavel_radio_v5"
        private const val ID=5811
        private const val STOP="lunavel.radio.STOP"
        private val mutable=MutableStateFlow("Radio detenida")
        val status=mutable.asStateFlow()
    }
}
