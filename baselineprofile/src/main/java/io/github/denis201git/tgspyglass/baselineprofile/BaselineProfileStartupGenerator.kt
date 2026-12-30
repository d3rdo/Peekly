package io.github.denis201git.tgspyglass.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Generates startup rules for the baseline profile. Kept separate from the
 * scrolling journey so only cold-start code lands in the startup profile.
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileStartupGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generateStartup() {
        rule.collect(
            packageName = "io.github.denis201git.tgspyglass.fork",
            includeInStartupProfile = true
        ) {
            startActivityAndWait()
            device.waitForIdle()
        }
    }
}
