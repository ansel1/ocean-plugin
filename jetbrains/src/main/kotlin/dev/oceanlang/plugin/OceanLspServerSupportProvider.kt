package dev.oceanlang.plugin

import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.platform.lsp.api.LspServerSupportProvider
import com.intellij.platform.lsp.api.ProjectWideLspServerDescriptor

class OceanLspServerSupportProvider : LspServerSupportProvider {
    override fun fileOpened(
        project: Project,
        file: VirtualFile,
        serverStarter: LspServerSupportProvider.LspServerStarter
    ) {
        if (file.fileType == OceanFileType || file.extension == "oc") {
            serverStarter.ensureServerStarted(OceanLspServerDescriptor(project))
        }
    }
}

private class OceanLspServerDescriptor(project: Project) :
    ProjectWideLspServerDescriptor(project, "Ocean") {

    override fun isSupportedFile(file: VirtualFile): Boolean =
        file.fileType == OceanFileType || file.extension == "oc"

    override fun createCommandLine(): GeneralCommandLine = OceanCommandLine.create(project)
}
