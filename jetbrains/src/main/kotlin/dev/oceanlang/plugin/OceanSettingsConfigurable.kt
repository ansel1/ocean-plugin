package dev.oceanlang.plugin

import com.intellij.openapi.options.Configurable
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import javax.swing.JComponent

class OceanSettingsConfigurable : Configurable {
    private var oceanPathField: JBTextField? = null
    private var lspArgsField: JBTextField? = null
    private var oceanSrcField: JBTextField? = null

    override fun getDisplayName(): String = "Ocean"

    override fun createComponent(): JComponent {
        val pathField = JBTextField()
        val argsField = JBTextField()
        val srcField = JBTextField()
        oceanPathField = pathField
        lspArgsField = argsField
        oceanSrcField = srcField
        reset()
        return FormBuilder.createFormBuilder()
            .addLabeledComponent("Ocean executable:", pathField, 1, false)
            .addLabeledComponent("LSP arguments:", argsField, 1, false)
            .addLabeledComponent("OCEAN_SRC (optional):", srcField, 1, false)
            .addComponentFillVertically(javax.swing.JPanel(), 0)
            .panel
    }

    override fun isModified(): Boolean {
        val state = OceanSettings.getInstance().state
        return oceanPathField?.text?.trim() != state.oceanPath ||
            lspArgsField?.text?.trim() != state.lspArgs ||
            oceanSrcField?.text?.trim() != state.oceanSrc
    }

    override fun apply() {
        val state = OceanSettings.getInstance().state
        state.oceanPath = oceanPathField?.text?.trim()?.ifEmpty { "ocean" } ?: "ocean"
        state.lspArgs = lspArgsField?.text?.trim()?.ifEmpty { "check --lsp" } ?: "check --lsp"
        state.oceanSrc = oceanSrcField?.text?.trim() ?: ""
    }

    override fun reset() {
        val state = OceanSettings.getInstance().state
        oceanPathField?.text = state.oceanPath
        lspArgsField?.text = state.lspArgs
        oceanSrcField?.text = state.oceanSrc
    }

    override fun disposeUIResources() {
        oceanPathField = null
        lspArgsField = null
        oceanSrcField = null
    }
}
