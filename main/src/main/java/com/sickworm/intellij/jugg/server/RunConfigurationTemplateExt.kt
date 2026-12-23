package com.sickworm.intellij.jugg.server

import com.google.gson.TypeAdapter
import com.google.gson.reflect.TypeToken
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonWriter
import com.sickworm.intellij.jugg.ide.bean.JuggGradleCompileOptions
import com.sickworm.intellij.jugg.server.protocols.RunConfigurationTemplate
import java.lang.reflect.Type

fun JuggGradleCompileOptions.toRunConfigurationTemplate(): RunConfigurationTemplate {
    return RunConfigurationTemplate.default.copy(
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
        environmentVariables = null,
        remoteSyncExcludePatterns = null,
        isRemoteSyncExcludePatternsCustomized = false,
    )
}


val RunConfigurationTemplate.Companion.listType: Type get() = object : TypeToken<List<RunConfigurationTemplate>>() {}.type

private val userHome = System.getProperty("user.home")

val RunConfigurationTemplate.Companion.typeAdapter get() = object : TypeAdapter<String?>() {
    override fun write(p0: JsonWriter?, p1: String?) {
        p0?.value(p1)
    }

    override fun read(p0: JsonReader?): String? {
        val string = p0?.nextString()
        return string?.replace("\$HOME", userHome)
    }
}
