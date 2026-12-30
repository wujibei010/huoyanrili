package com.daycal.app.ui.theme

import androidx.compose.ui.graphics.Color

val IndigoPrimary = Color(0xFF4F5BD5)
val IndigoOnPrimary = Color(0xFFFFFFFF)
val IndigoContainer = Color(0xFFE3E5FF)
val IndigoOnContainer = Color(0xFF1B2470)

val CoralAccent = Color(0xFFFF8A5B)
val MintAccent = Color(0xFF2FB79A)
val VioletAccent = Color(0xFF9A6BE0)
val SkyAccent = Color(0xFF3C9FE0)
val RoseAccent = Color(0xFFE05B8F)

val DarkPrimary = Color(0xFFB9C2FF)
val DarkOnPrimary = Color(0xFF202A80)
val DarkContainer = Color(0xFF333C93)
val DarkOnContainer = Color(0xFFE3E5FF)

data class EventColor(val name: String, val color: Color)

/** 事件主题色，colorIndex 即下标，与小组件/数据层共用。 */
val EventPalette = listOf(
    EventColor("靛蓝", IndigoPrimary),
    EventColor("珊瑚", CoralAccent),
    EventColor("薄荷", MintAccent),
    EventColor("紫罗兰", VioletAccent),
    EventColor("天蓝", SkyAccent),
    EventColor("玫红", RoseAccent)
)

fun eventColor(index: Int): Color = EventPalette.getOrElse(index) { EventPalette[0] }.color
