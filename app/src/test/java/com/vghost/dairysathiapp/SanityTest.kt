package com.vghost.dairysathiapp

import org.junit.Assert.assertEquals
import org.junit.Test

class SanityTest {
    @Test
    fun package_namespace_isConfigured() {
        assertEquals("com.vghost.dairysathiapp", SanityTest::class.java.`package`?.name)
    }
}
