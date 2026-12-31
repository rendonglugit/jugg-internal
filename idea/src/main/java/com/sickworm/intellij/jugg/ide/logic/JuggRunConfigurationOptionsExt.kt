package com.sickworm.intellij.jugg.ide.logic

import com.sickworm.intellij.jugg.compiler.BuildTarget
import com.sickworm.intellij.jugg.ide.JuggRunConfigurationOptions
import com.sickworm.intellij.jugg.ide.bean.JuggGradleCompileOptions
import com.sickworm.intellij.jugg.ide.bean.SyncMode
import com.sickworm.intellij.jugg.project.runtime.JuggPathManager
import com.sickworm.intellij.jugg.server.protocols.RunConfigurationTemplate

fun JuggRunConfigurationOptions.toCompileOptions(
    pathManager: JuggPathManager,
): JuggGradleCompileOptions {
    val options = this
    return JuggGradleCompileOptions(
        projectRootPath = pathManager.projectDir.absolutePath,
        localClasspathStoragePath = pathManager.localClasspathStoragePathManager,
        initGradleFilePath = pathManager.initGradleFilePath.path,
        options.compileCommand ?: "",
        options.outputApkName ?: "",
        false,
        false,
        "",
        "",
        "",
        0,
        "",
        "",
        "",
        "",
        "",
        "",
        0,
        SyncMode.IFT,
        "",
        buildTarget = if (options.enableAndroidTest) BuildTarget.ANDROID_TEST else BuildTarget.APP,
        remoteSyncExcludePatterns = emptyList(),
        isRemoteSyncExcludePatternsCustomized = false,
        enableCustomApkInstallScript = options.enableCustomApkInstallScript,
        customApkInstallScript = options.customApkInstallScript ?: "",
        enableCustomApkSignScript = options.enableCustomApkSignScript,
        customApkSignScript = options.customApkSignScript ?: "",
    )
}

fun JuggRunConfigurationOptions.toRunConfigurationTemplate(): RunConfigurationTemplate {
    val options = this
    return RunConfigurationTemplate(
        templateName = "Default",
        compileCommand = options.compileCommand,
        outputApkName = options.outputApkName,
        isRemoteCompile = false,
        isSyncAllProjects = false,
        remoteSshUser = null,
        remoteSshIp = null,
        remoteSshPassword = null,
        remoteSshPort = 0,
        localToRemoteIftConfigName = null,
        localToRemoteSyncPath = null,
        remoteSyncPath = null,
        remoteToLocalIftConfigName = null,
        remoteToLocalSyncPath = null,
        httpProxyIp = null,
        httpProxyPort = 0,
        syncMode = SyncMode.IFT.modeName,
        environmentVariables = null,
        remoteSyncExcludePatterns = null,
        isRemoteSyncExcludePatternsCustomized = false,
    )
}


fun JuggRunConfigurationOptions.setDefaultRemoteOption(template: RunConfigurationTemplate) {
    isRemoteCompile = false
    remoteSshUser = null
    remoteSshPassword = null
    remoteSshIp = null
    remoteSshPort = 0
    localToRemoteIftConfigName = null
    localToRemoteSyncPath = null
    remoteSyncPath = null
    remoteToLocalIftConfigName = null
    remoteToLocalSyncPath = null
    httpProxyIp = null
    httpProxyPort = 0
    isSyncAllProjects = false
    syncMode = SyncMode.IFT.modeName
    environmentVariables = null
    remoteSyncExcludePatterns = null
    isRemoteSyncExcludePatternsCustomized = false
}
