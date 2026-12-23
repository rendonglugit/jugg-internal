package com.sickworm.intellij.jugg.cmdline

import org.junit.Assert.assertFalse
import org.junit.Test

class DisabledCmdLineTest {
    @Test fun `standalone CLI refuses build requests`() {
        assertFalse(CmdLine().run(arrayOf("cmd=buildGradleBase", "projectDir=synthetic")))
    }
}
