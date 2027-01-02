package com.simohypers.limusic.ui.screen.home

import org.junit.Test
import org.junit.Assert.assertEquals

class SessionPlannerTest {
    private val rows=listOf(SessionItem("x","a",60,true),SessionItem("y","a",60,true),SessionItem("z","b",60,true),SessionItem("x","a",60,true),SessionItem("u","c",0,true),SessionItem("h","d",10,false))
    @Test fun alternateArtists(){ assertEquals(listOf(0,2,1),planSession(rows,emptySet(),true,3,true,emptySet())) }
    @Test fun excludesQueued(){ assertEquals(listOf(1,2,4),planSession(rows,emptySet(),true,null,false,setOf("x"))) }
    @Test fun skipsUnknownOnBudget(){ assertEquals(listOf(2,3),planSession(rows,setOf(0,1),true,5,false,emptySet())) }
    @Test fun keepsLongLists(){ assertEquals(5000,planSession(List(5000){rows[0]},emptySet(),false,null,true,emptySet()).size) }

    @Test fun smartCap(){assertEquals(listOf(0,2),smartSelection(rows,60,1,true,emptySet()))}
    @Test fun smartReplacement(){assertEquals(listOf(1,2),smartSelection(rows,2,0,false,setOf("x")))}
    @Test fun smartSkipsOversized(){
        val items=listOf(SessionItem("1","a",301,true),SessionItem("2","a",300,true))
        assertEquals(listOf(1),smartSelection(items,5,0,true,emptySet()))
    }

    @Test fun sizeFromText(){assertEquals(1234,listSize9("1.234 canciones · 2 h"));assertEquals(0,listSize9("Sin datos"))}
    @Test fun multipleSelection(){
        val both=toggleList9(setOf("A"),"B",true)
        assertEquals(setOf("B"),toggleList9(both,"A",false))
    }
}