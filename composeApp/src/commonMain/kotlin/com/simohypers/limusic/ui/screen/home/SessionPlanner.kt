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

internal fun smartSelection(pool:List<SessionItem>,minutes:Int,cap:Int,alternate:Boolean,excluded:Set<String>):List<Int>{
    val eligible=pool.indices.filter{pool[it].id !in excluded && pool[it].playable && pool[it].seconds>0}.distinctBy{pool[it].id}
    val order=planSession(eligible.map{pool[it]},emptySet(),true,null,alternate,emptySet())
    val count=mutableMapOf<String,Int>()
    var left=minutes*60
    val result=mutableListOf<Int>()
    for(j in order){
        val i=eligible[j]
        val t=pool[i]
        val n=count[t.artist]?:0
        if(t.seconds>left || (cap>0 && t.artist.isNotBlank() && n>=cap))continue
        result.add(i)
        count[t.artist]=n+1
        left-=t.seconds
        if(left==0)break
    }
    return result
}

internal fun listSize9(raw:String):Int {
    val number=Regex("""[0-9]+(?:[., ]+[0-9]{3})*""").find(raw)?.value ?: return 0
    return number.filter{it.isDigit()}.toIntOrNull()?:0
}
internal fun toggleList9(old:Set<String>,id:String,checked:Boolean)=if(checked)old+id else old-id
