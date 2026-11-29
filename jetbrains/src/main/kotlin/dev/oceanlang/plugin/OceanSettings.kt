package dev.oceanlang.plugin

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage

@Service(Service.Level.APP)
@State(
    name = "OceanPluginSettings",
    storages = [Storage("ocean.xml")]
)
class OceanSettings : PersistentStateComponent<OceanSettings.State> {
    data class State(
        var oceanPath: String = "ocean",
        var lspArgs: String = "check --lsp",
        var oceanSrc: String = ""
    )

    private var state = State()

    override fun getState(): State = state

    override fun loadState(state: State) {
        this.state = state
    }

    companion object {
        @JvmStatic
        fun getInstance(): OceanSettings =
            ApplicationManager.getApplication().getService(OceanSettings::class.java)
    }
}
