@file:Suppress("UNUSED_PARAMETER")

package com.sickworm.intellij.jugg.server

import com.intellij.openapi.diagnostic.Logger
import com.sickworm.intellij.jugg.server.protocols.InteractionProcessFlow
import com.sickworm.intellij.jugg.server.protocols.InteractionStep

/** Remote provisioning is unavailable in the internal build. */
class JuggRemoteCompileApplier(logger: Logger) {
    fun getInitialProcessFlow(username: String, isWindows: Boolean): InteractionProcessFlow? = null
    fun getInteractionStep(nextStepUrl: String, token: String, args: List<String> = emptyList()): InteractionStep? = null
}
