package dev.oceanlang.plugin

import com.intellij.lang.Language

object OceanLanguage : Language("Ocean") {
    private fun readResolve(): Any = OceanLanguage
}
