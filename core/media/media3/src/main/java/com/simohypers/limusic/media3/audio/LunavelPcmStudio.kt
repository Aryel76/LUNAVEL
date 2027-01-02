package com.simohypers.limusic.media3.audio

import com.simohypers.limusic.domain.data.player.LunavelAudioLevels
import com.simohypers.limusic.domain.data.player.LunavelMixState
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.*

/** PCM16 stereo DSP; spectrum via windowed Goertzel bands, tempo from onset envelope autocorrelation. */
internal class LunavelPcmStudio {
    private val window=DoubleArray(1024){ i -> .5-.5*cos(2*PI*i/1023) }
    private val envelopes=DoubleArray(3)
    private fun bandGain(index:Int,peak:Double,threshold:Double,attack:Double,release:Double):Double{
        val old=envelopes[index]
        val env=old+(peak-old)*(if(peak>old)attack else release)
        envelopes[index]=env
        return if(env<=threshold)1.0 else .55+.45*threshold/env
    }
    private var limiterGain=1.0
    private var levelPower=0.0
    private var normalGain=1.0
    private var normalFrames=0
    private var vocalLow=0.0
    private var vocalHigh=0.0
    private var dynamics=1.0
    private var rollL=0.0
    private var rollR=0.0
    private val flat=com.simohypers.limusic.domain.data.player.LunavelSoundSettings()
    private var lowL=0.0
    private var lowR=0.0
    private val envelope=DoubleArray(1200)
    private var cursor=0
    private var count=0
    private var frame=0
    private var energy=0.0
    private var previous=0.0
    private var bpm:Int?=null
    private var nextEstimate=0
    private var analysisRate=0
    private var analysisChannels=0
    private val ring=DoubleArray(1024)
    private var ringPos=0
    private var ringCount=0
    private var lastReport=0L
    private var peakL=0f
    private var peakR=0f
    fun clear() {
        envelopes.fill(0.0);ring.fill(0.0)
        vocalLow=0.0;vocalHigh=0.0;dynamics=1.0;limiterGain=1.0;levelPower=0.0;normalGain=1.0;normalFrames=0;rollL=0.0;rollR=0.0;lowL=0.0;lowR=0.0;cursor=0;count=0;frame=0;energy=0.0;previous=0.0;bpm=null;nextEstimate=0
        ringPos=0;ringCount=0;lastReport=0;peakL=0f;peakR=0f
        analysisRate=0;analysisChannels=0
    }
    fun process(buffer:ByteBuffer,rate:Int,channels:Int) {
        if(rate<=0||channels<=0) return
        if (rate != analysisRate || channels != analysisChannels) {
            clear()
            analysisRate=rate;analysisChannels=channels
        }
        val economy=LunavelMixState.economy.value
        val settings=LunavelAudioLevels.settings.value
        val stereo=channels==2
        val effect=stereo && !settings.bypass && settings!=flat
        val normalize=settings.normalize && effect
        if(!settings.adaptive || !effect)envelopes.fill(0.0)
        if(!effect) { rollL=0.0;rollR=0.0;lowL=0.0;lowR=0.0;vocalLow=0.0;vocalHigh=0.0;dynamics=1.0;limiterGain=1.0 }
        val highAlpha=1-exp(-2*PI*3600/rate)
        val lowAlpha=1-exp(-2*PI*350/rate)
        val attack=1-exp(-1.0/(rate*.004))
        val recover=1-exp(-1.0/(rate*.18))
        val threshold=if(settings.night) .12 else .38
        val levelAlpha=1-exp(-1.0/(rate*2.0))
        val gainAlpha=1-exp(-1.0/(rate*1.5))
        if(!normalize) { levelPower=0.0;normalGain=1.0;normalFrames=0 }
        val alpha=1-exp(-2*PI*140/rate)
        val boost=10.0.pow(settings.bassDb/20.0)-1
        val airAlpha=1-exp(-2*PI*5500/rate)
        val air=10.0.pow(settings.trebleDb/20.0)-1
        val drive=10.0.pow(settings.gainDb/20.0)
        val leftGain=drive*(1-max(0f,settings.balance))
        val rightGain=drive*(1+min(0f,settings.balance))
        val release=1-exp(-1.0/(rate*.08))
        val pcm=buffer.duplicate().order(ByteOrder.nativeOrder())
        val block=max(1,rate/100)
        while(pcm.remaining()>=channels*2) {
            val pos=pcm.position()
            var l=pcm.short.toDouble()/32768
            var r=if(channels>1) pcm.short.toDouble()/32768 else l
            if(normalize) {
                val power=(l*l+r*r)*.5
                if(power>1e-6) {
                    levelPower=if(normalFrames==0) power else levelPower+levelAlpha*(power-levelPower)
                    normalFrames=min(rate*3,normalFrames+1)
                    if(normalFrames>=rate/2) {
                        val desired=(.16/sqrt(max(1e-8,levelPower))).coerceIn(.72,1.8)
                        normalGain+=gainAlpha*(desired-normalGain)
                    }
                }
                l*=normalGain;r*=normalGain
            }
            if(effect) {
                lowL+=alpha*(l-lowL); lowR+=alpha*(r-lowR)
                rollL+=airAlpha*(l-rollL);rollR+=airAlpha*(r-rollR)
                if(settings.adaptive){
                    val bass=bandGain(0,max(abs(lowL),abs(lowR)),.42,attack,recover)
                    val body=bandGain(1,max(abs(rollL-lowL),abs(rollR-lowR)),.58,attack,recover)
                    val top=bandGain(2,max(abs(l-rollL),abs(r-rollR)),.32,attack,recover)
                    val lowGain=bass*(1+boost/(1+envelopes[0]*3))
                    l=lowL*lowGain+(rollL-lowL)*body+(l-rollL)*top*(1+air)
                    r=lowR*lowGain+(rollR-lowR)*body+(r-rollR)*top*(1+air)
                }else{
                    l+=lowL*boost+(l-rollL)*air
                    r+=lowR*boost+(r-rollR)*air
                }
                val center=(l+r)/2
                vocalLow+=lowAlpha*(center-vocalLow)
                vocalHigh+=highAlpha*(center-vocalHigh)
                val mid=center+(vocalHigh-vocalLow)*(if(settings.karaoke)-.92f else settings.presence);val side=(l-r)/2*settings.width
                l=(mid+side)*leftGain
                r=(mid-side)*rightGain
                val inputPeak=max(abs(l),abs(r))
                val desiredGain=if((settings.compressor||settings.night)&&inputPeak>threshold)
                    (threshold+(inputPeak-threshold)*(if(settings.night) .12 else .33))/inputPeak else 1.0
                dynamics+=(if(desiredGain<dynamics) attack else recover)*(desiredGain-dynamics)
                l*=dynamics;r*=dynamics
                val peak=max(abs(l),abs(r))
                val target=if(peak>(if(settings.night) .32 else .98)) (if(settings.night) .32 else .98)/peak else 1.0
                limiterGain=if(target<limiterGain) target else min(target,limiterGain+release*(1-limiterGain))
                l*=limiterGain;r*=limiterGain
                pcm.putShort(pos,(l.coerceIn(-1.0,.999969)*32768).toInt().toShort())
                pcm.putShort(pos+2,(r.coerceIn(-1.0,.999969)*32768).toInt().toShort())
            }
            if(channels>2) pcm.position(pcm.position()+(channels-2)*2)
            peakL=max(peakL,abs(l).toFloat());peakR=max(peakR,abs(r).toFloat())
            val mono=(l+r)*.5
            ring[ringPos]=mono;ringPos=(ringPos+1)%ring.size;ringCount=min(ringCount+1,ring.size)
            // Channel power avoids losing transients in out-of-phase stereo.
            energy+=(l*l+r*r)*.5;frame++
            if(frame>=block) {
                val rms=sqrt(energy/frame)
                envelope[cursor]=max(0.0,rms-previous)
                previous=rms;cursor=(cursor+1)%envelope.size;count=min(count+1,envelope.size)
                frame=0;energy=0.0
                if(!economy && ++nextEstimate>=400 && count>=800) { nextEstimate=0;bpm=estimate() }
            }
        }
        val now=System.nanoTime()
        if(now-lastReport>=if(economy) 250_000_000L else 80_000_000L) {
            lastReport=now
            val bands=if(economy) emptyList() else listOf(63,125,250,500,1000,2000,4000,8000,12000).map { hz ->
                if(hz>=rate/2 || ringCount<ring.size) 0f else {
                    val c=2*cos(2*PI*hz/rate)
                    var a=0.0;var b=0.0
                    for(i in ring.indices) {
                        val x=ring[(ringPos+i)%ring.size]*window[i]
                        val n=x+c*a-b;b=a;a=n
                    }
                    val amp=sqrt(max(0.0,a*a+b*b-c*a*b))/ring.size
                    ((20*log10(max(1e-6,amp))+72)/72).coerceIn(0.0,1.0).toFloat()
                }
            }
            LunavelAudioLevels.publish(peakL,peakR,bands,if(economy)null else bpm,if(economy) emptyList() else List(128){ring[(ringPos+it*8)%ring.size].toFloat()})
            peakL=0f;peakR=0f
        }
    }
    private fun estimate():Int? {
        val n=count
        val onset=DoubleArray(n){envelope[(cursor-n+it+envelope.size)%envelope.size]}
        if(onset.sum()<.1)return null
        val mean=onset.average()
        var best=0.0;var lagBest=0
        for(lag in 30..100) {
            var xy=0.0;var xx=0.0;var yy=0.0
            for(i in lag until n) {val a=onset[i]-mean;val b=onset[i-lag]-mean;xy+=a*b;xx+=a*a;yy+=b*b}
            val score=xy/sqrt(max(1e-12,xx*yy))
            if(score>best){best=score;lagBest=lag}
        }
        return if(best>.20&&lagBest>0) (60.0*analysisRate/max(1,analysisRate/100)/lagBest).roundToInt() else null
    }
}
