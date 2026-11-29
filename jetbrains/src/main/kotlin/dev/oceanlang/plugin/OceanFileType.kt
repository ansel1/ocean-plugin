package dev.oceanlang.plugin

import com.intellij.openapi.fileTypes.LanguageFileType
import javax.swing.Icon

object OceanFileType : LanguageFileType(OceanLanguage) {
    override fun getName(): String = "Ocean"
    override fun getDescription(): String = "Ocean programming language file"
    override fun getDefaultExtension(): String = "oc"
    override fun getIcon(): Icon = OceanIcons.FILE
}
