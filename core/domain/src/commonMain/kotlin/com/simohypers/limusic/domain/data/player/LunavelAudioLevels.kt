package com.simohypers.limusic.domain.data.player

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LunavelStereoLevel(
    val left: Float = 0f, val right: Float = 0f, val available: Boolean = false,
    val spectrum: List<Float> = emptyList(), val bpm: Int? = null,val wave:List<Float> = emptyList(),
)

data class LunavelSoundSettings(val balance: Float = 0f, val bassDb: Float = 0f, val width: Float = 1f, val normalize: Boolean = false, val presence: Float = 0f, val compressor: Boolean = false, val night: Boolean = false, val bypass: Boolean = false, val gainDb: Float = 0f, val trebleDb: Float = 0f, val adaptive:Boolean=false, val karaoke:Boolean=false) {
    fun encode() = "$balance,$bassDb,$width,${if (normalize) 1 else 0},$presence,${if(compressor) 1 else 0},${if(night) 1 else 0},${if(bypass) 1 else 0},$gainDb,$trebleDb,${if(adaptive)1 else 0},${if(karaoke)1 else 0}"
    companion object {
        const val KEY = "lunavel_sound_studio_v4"
        val MUSIC=LunavelSoundSettings(bassDb=2f,width=1.05f,presence=.12f,normalize=true,gainDb=1.5f,trebleDb=1.25f,adaptive=true)
        fun parse(raw: String?): LunavelSoundSettings {
            if(raw.isNullOrBlank()) return MUSIC
            val p = raw.orEmpty().split(",").map { it.toFloatOrNull()?.takeIf { n -> n.isFinite() } }
            return LunavelSoundSettings(
                (p.getOrNull(0) ?: 0f).coerceIn(-1f,1f),
                (p.getOrNull(1) ?: 0f).coerceIn(0f,6f),
                (p.getOrNull(2) ?: 1f).coerceIn(0f,1.5f),
                p.getOrNull(3) == 1f,
                (p.getOrNull(4) ?: 0f).coerceIn(0f,1f),
                p.getOrNull(5)==1f, p.getOrNull(6)==1f, p.getOrNull(7)==1f,
                (p.getOrNull(8)?:0f).coerceIn(-6f,6f),
                (p.getOrNull(9)?:0f).coerceIn(-4f,4f),
                p.getOrNull(10)==1f,p.getOrNull(11)==1f,
            )
        }
    }
}

object LunavelAudioLevels {
    private val mutable = MutableStateFlow(LunavelStereoLevel())
    val levels = mutable.asStateFlow()
    private val sound = MutableStateFlow(LunavelSoundSettings.MUSIC)
    val settings = sound.asStateFlow()
    fun configure(value: LunavelSoundSettings) { sound.value = value }
    fun publish(left: Float, right: Float, spectrum: List<Float> = emptyList(), bpm: Int? = null,wave:List<Float> = emptyList()) {
        mutable.value = LunavelStereoLevel(left.coerceIn(0f, 1f), right.coerceIn(0f, 1f), true, spectrum, bpm,wave)
    }
    fun clear() { mutable.value = LunavelStereoLevel() }
}

data class LunavelDeckState(val outgoing:String="",val incoming:String="",val progress:Float=0f,val active:Boolean=false,val manual:Boolean=false)

object LunavelMixState {
    private val notice=MutableStateFlow("")
    val status=notice.asStateFlow()
    private val pending=MutableStateFlow(false)
    val preparing=pending.asStateFlow()
    fun report(message:String,loading:Boolean=false){notice.value=message;pending.value=loading}
    fun mixLength(left:Long,incoming:Long,requested:Long):Long =
        minOf((left-250L).coerceAtLeast(0L),if(incoming>0)incoming/2 else 30000L,requested)
    fun gains(progress:Float,style:String):Pair<Float,Float>{
        val t=progress.coerceIn(0f,1f).toDouble()
        if(style=="linear")return (1-t).toFloat() to t.toFloat()
        val nova=style=="nova"
        val a=kotlin.math.cos(kotlin.math.PI*.5*(if(nova)((t-.25)/.75).coerceIn(0.0,1.0) else t))
        val b=kotlin.math.sin(kotlin.math.PI*.5*(if(nova)(t/.75).coerceIn(0.0,1.0) else t))
        val norm=kotlin.math.sqrt(a*a+b*b)
        return (a/norm).toFloat() to (b/norm).toFloat()
    }
    private val mutable=MutableStateFlow(LunavelDeckState())
    val decks=mutable.asStateFlow()
    fun show(value:LunavelDeckState){mutable.value=value}
    fun clear(){mutable.value=LunavelDeckState()}
    const val CURVE_KEY="lunavel_mix_curve_v5"
    private val economyState=MutableStateFlow(false)
    val economy=economyState.asStateFlow()
    fun setEconomy(value:Boolean){economyState.value=value}
    const val ECONOMY_KEY="lunavel_economy_v5"
    fun profileKey(kind:String)="lunavel_studio_profile_"+kind
}
