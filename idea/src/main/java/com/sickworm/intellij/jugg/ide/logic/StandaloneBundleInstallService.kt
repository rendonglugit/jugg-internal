package com.sickworm.intellij.jugg.ide.logic
/** No CLI bundle is installed, updated or downloaded. */
object StandaloneBundleInstallService {
    fun install() { throw UnsupportedOperationException("Standalone disabled") }
    fun installIfNeeded(): Boolean = false
}
