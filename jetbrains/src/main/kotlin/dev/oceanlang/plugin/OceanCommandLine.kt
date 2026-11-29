package dev.oceanlang.plugin

import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.openapi.project.Project
import com.intellij.util.execution.ParametersListUtil

object OceanCommandLine {
    fun create(project: Project): GeneralCommandLine {
        val state = OceanSettings.getInstance().state
        val executable = state.oceanPath.trim().ifEmpty { "ocean" }
        val args = ParametersListUtil.parse(state.lspArgs).ifEmpty { listOf("check", "--lsp") }
        val cmd = GeneralCommandLine(executable)
            .withParameters(args)
            .withParentEnvironmentType(GeneralCommandLine.ParentEnvironmentType.CONSOLE)

        project.basePath?.let { cmd.withWorkDirectory(it) }
        val oceanSrc = state.oceanSrc.trim()
        if (oceanSrc.isNotEmpty()) {
            cmd.withEnvironment("OCEAN_SRC", oceanSrc)
        }
        return cmd
    }
}
