package io.github.terlingua.books

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.rules.ExternalResource

/** Leaves touch mode so buttons and options can take focus; must run before the Compose rule launches its activity. */
class KeyboardModeRule : ExternalResource() {
    override fun before() = InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
    override fun after() = InstrumentationRegistry.getInstrumentation().setInTouchMode(true)
}
