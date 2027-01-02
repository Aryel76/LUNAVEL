package com.simohypers.limusic.media3.audio

import com.simohypers.limusic.domain.data.player.LunavelAudioLevels
import com.simohypers.limusic.domain.data.player.LunavelSoundSettings
import com.simohypers.limusic.domain.data.player.LunavelMixState
import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.abs

class LunavelPcmStudioUniverseTest {
    @After fun reset() {
        LunavelAudioLevels.configure(LunavelSoundSettings())
        LunavelAudioLevels.clear()
    }

    private fun signal()=ByteBuffer.allocate(4800*4).order(ByteOrder.nativeOrder()).apply {
        repeat(4800){putShort(30000.toShort());putShort((-18000).toShort())}
        flip()
    }

    @Test fun bypassIsBitExact(){
        val pcm=signal()
        val original=pcm.array().copyOf()
        LunavelAudioLevels.configure(LunavelSoundSettings(bassDb=6f,normalize=true,night=true,bypass=true))
        LunavelPcmStudio().process(pcm,48000,2)
        assertArrayEquals(original,pcm.array())
        assertEquals(0,pcm.position())
    }

    @Test fun nightCapsBothChannels(){
        val pcm=signal()
        LunavelAudioLevels.configure(LunavelSoundSettings(night=true))
        LunavelPcmStudio().process(pcm,48000,2)
        assertTrue(pcm.getShort(0)>0 && pcm.getShort(2)<0)
        while(pcm.hasRemaining()) assertTrue(abs(pcm.short.toInt())<=10486)
    }

    @Test fun legacyAndExtendedProfiles(){
        val legacy=LunavelSoundSettings.parse("0.2,3,1.1,1")
        assertEquals(LunavelSoundSettings(.2f,3f,1.1f,true),legacy)
        val saved=legacy.copy(presence=.7f,compressor=true,night=true,bypass=true)
        assertEquals(saved,LunavelSoundSettings.parse(saved.encode()))
        assertEquals(0f,LunavelSoundSettings.parse("0,0,1,0,NaN").presence,0f)
    }

    @Test fun compressionReducesSustainedPeaks(){
        val pcm=signal()
        LunavelAudioLevels.configure(LunavelSoundSettings(compressor=true))
        LunavelPcmStudio().process(pcm,48000,2)
        assertTrue(pcm.getShort(pcm.limit()-4).toInt() in 15000..22000)
    }

    @Test fun musicDefaultAndLimits(){
        val music=LunavelSoundSettings.parse(null)
        assertEquals(music,LunavelSoundSettings.parse(music.encode()))
        assertTrue(music.gainDb>0 && music.normalize)
        val pcm=signal()
        LunavelAudioLevels.configure(music.copy(gainDb=6f,bassDb=6f,trebleDb=4f))
        LunavelPcmStudio().process(pcm,48000,2)
        while(pcm.hasRemaining()) assertTrue(abs(pcm.short.toInt())<=32113)
    }
    @Test fun bassBoostPreservesHighs(){
        val pcm=signal()
        repeat(4800){i-> val v=(if(i%2==0)5000 else -5000).toShort();pcm.putShort(4*i,v);pcm.putShort(4*i+2,v)}
        LunavelAudioLevels.configure(LunavelSoundSettings(bassDb=6f))
        LunavelPcmStudio().process(pcm,48000,2)
        assertTrue(abs(pcm.getShort(pcm.limit()-4).toInt())>=4900)
    }
    @Test fun musicRaisesQuietStereo(){
        val pcm=signal()
        repeat(pcm.limit()/2){pcm.putShort(it*2,3000.toShort())}
        LunavelAudioLevels.configure(LunavelSoundSettings.MUSIC)
        LunavelPcmStudio().process(pcm,48000,2)
        assertTrue(pcm.getShort(pcm.limit()-4).toInt()>3900)
    }

    @Test fun extendedSettingsRoundTrip(){
        val s=LunavelSoundSettings.MUSIC.copy(karaoke=true)
        assertTrue(s.adaptive)
        assertEquals(s,LunavelSoundSettings.parse(s.encode()))
    }
    @Test fun centerReduction(){
        val pcm=signal()
        repeat(pcm.limit()/4){i->
            val v=(8000*kotlin.math.sin(2*Math.PI*i/48)).toInt().toShort()
            pcm.putShort(4*i,v);pcm.putShort(4*i+2,v)
        }
        LunavelAudioLevels.configure(LunavelSoundSettings(karaoke=true))
        LunavelPcmStudio().process(pcm,48000,2)
        assertTrue(abs(pcm.getShort(4*4764).toInt())<5000)
        assertEquals(128,LunavelAudioLevels.levels.value.wave.size)
    }

    @Test fun novaCrossfadeIsContinuous(){
        var previous=0f
        for(i in 0..256){
            val (a,b)=LunavelMixState.gains(i/256f,"nova")
            assertEquals(1f,a*a+b*b,.00001f)
            assertTrue(b>=previous)
            assertTrue(b-previous<.02f)
            if(i in 1..255)assertTrue(a>0f && b>0f)
            previous=b
        }
        assertEquals(1f,previous,1e-6f)
    }
    @Test fun fadeFitsBothTracks(){
        assertEquals(4750L,LunavelMixState.mixLength(5000L,30000L,8000L))
        assertEquals(2000L,LunavelMixState.mixLength(10000L,4000L,8000L))
        assertEquals(8000L,LunavelMixState.mixLength(60000L,-1L,8000L))
    }
    @Test fun stereoOverlap(){
        val (a,b)=LunavelMixState.gains(.5f,"nova")
        val left=12000*a
        val right=12000*b
        assertTrue(left>8000 && right>8000)
        assertEquals(left,right,.01f)
    }
}