package com.simohypers.limusic.ui.screen.home

internal data class SessionItem(val id:String,val artist:String,val seconds:Int,val playable:Boolean)
internal fun planSession(items:List<SessionItem>,skip:Set<Int>,unique:Boolean,minutes:Int?,alternate:Boolean,queued:Set<String>):List<Int>{
    val seen=hashSetOf<String>()
    var left=minutes?.toLong()?.times(60)?:Long.MAX_VALUE
    val chosen=items.indices.filter{i->
        val t=items[i]
        if(!t.playable || i in skip || t.id in queued || (minutes!=null && t.seconds<=0) || t.seconds>left || (unique && !seen.add(t.id)))false
        else{left-=t.seconds.coerceAtLeast(0);true}
    }
    if(!alternate)return chosen
    val buckets=chosen.groupBy{items[it].artist}.values.sortedByDescending{it.size}
    val result=ArrayList<Int>(chosen.size)
    var active=buckets
    var round=0
    while(active.isNotEmpty()){
        active.forEach{result.add(it[round])}
        round++
        active=active.filter{it.size>round}
    }
    return result
}
