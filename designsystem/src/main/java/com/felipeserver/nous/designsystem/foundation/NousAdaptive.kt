package com.felipeserver.nous.designsystem.foundation

enum class NousWidthClass { Compact, Medium, Expanded }
fun nousWidthClass(widthDp: Int): NousWidthClass {
    require(widthDp >= 0)
    return when {
        widthDp < 600 -> NousWidthClass.Compact
        widthDp < 840 -> NousWidthClass.Medium
        else -> NousWidthClass.Expanded
    }
}
enum class NousProductProfile { Editorial, Utility, Immersive, Workspace }
