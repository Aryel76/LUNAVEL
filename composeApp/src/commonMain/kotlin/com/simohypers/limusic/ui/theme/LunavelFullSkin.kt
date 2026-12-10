package com.simohypers.limusic.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun ThemePreset.isLunavelFullSkin() = this in setOf(ThemePreset.AURORA_GLASS, ThemePreset.NEON_PULSE, ThemePreset.RETRO_CASSETTE, ThemePreset.VINYL_STUDIO, ThemePreset.EDITORIAL_MINIMAL)
fun ThemePreset.isHardwareSkin() = this == ThemePreset.RETRO_CASSETTE || this == ThemePreset.VINYL_STUDIO

/** Shared material finish; used by actual interactive cards, navigation and player. */
@Composable
fun Modifier.lunavelPanel(skin: ThemePreset, selected: Boolean = false): Modifier {
    if (!skin.isLunavelFullSkin()) return this
    val primary = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surfaceContainerHigh
    val shape = RoundedCornerShape(when(skin) {
        ThemePreset.AURORA_GLASS -> 22.dp
        ThemePreset.NEON_PULSE -> 12.dp
        ThemePreset.EDITORIAL_MINIMAL -> 2.dp
        else -> 6.dp
    })
    val colors = when(skin) {
        ThemePreset.RETRO_CASSETTE -> listOf(Color(0xFF62564C), Color(0xFF27221E), Color(0xFF181614))
        ThemePreset.VINYL_STUDIO -> listOf(Color(0xFF49423B), Color(0xFF1E1C1A), Color(0xFF101010))
        ThemePreset.NEON_PULSE -> listOf(Color(0xFF202040), Color(0xFF090A16))
        ThemePreset.AURORA_GLASS -> listOf(surface, primary.copy(alpha=.18f), surface)
        else -> listOf(surface, surface)
    }
    return clip(shape).background(Brush.verticalGradient(colors)).drawBehind {
        if (skin.isHardwareSkin()) {
            val step = 3.dp.toPx()
            var y = 1f
            while (y < size.height) {
                drawLine(Color.White.copy(alpha=.035f),Offset(0f,y),Offset(size.width,y),strokeWidth=1f)
                y += step
            }
        }
    }.border(if(selected) 2.dp else 1.dp, primary.copy(alpha=if(selected) .9f else if(skin==ThemePreset.EDITORIAL_MINIMAL) .18f else .42f),shape)
}

@Composable
fun LunavelSectionLabel(title: String, skin: ThemePreset, modifier: Modifier = Modifier) {
    val accent = MaterialTheme.colorScheme.primary
    when(skin) {
        ThemePreset.RETRO_CASSETTE -> Row(modifier.background(Color(0xFFE5CFAC),RoundedCornerShape(2.dp)).padding(horizontal=10.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.size(5.dp,18.dp).background(Color(0xFFC94758)))
            Spacer(Modifier.width(6.dp))
            Text(title,color=Color(0xFF31251C),fontFamily=FontFamily.Cursive,fontWeight=FontWeight.Bold,fontSize=19.sp,maxLines=1)
        }
        ThemePreset.VINYL_STUDIO -> Text(title,modifier.lunavelPanel(skin).padding(horizontal=10.dp,vertical=6.dp),color=accent,fontWeight=FontWeight.Bold,maxLines=1)
        ThemePreset.EDITORIAL_MINIMAL -> Text(title,modifier.padding(vertical=5.dp),fontFamily=FontFamily.Serif,fontSize=24.sp,color=MaterialTheme.colorScheme.onSurface,maxLines=1)
        else -> Text(title,modifier.padding(vertical=5.dp),color=accent,fontWeight=FontWeight.Bold,maxLines=1)
    }
}
