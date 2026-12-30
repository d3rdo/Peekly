package io.github.denis201git.tgspyglass.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiObject2
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Generates the main baseline profile for the release build by walking
 * through the most common user flows on a connected device/emulator:
 * cold start -> channel list scroll -> channel feed scroll -> back ->
 * settings -> theme sheet -> scroll.
 *
 * Run with:
 *   ./gradlew :app:generateReleaseBaselineProfile \
 *       -Pandroid.testInstrumentationRunnerArguments.class=io.github.denis201git.tgspyglass.baselineprofile.BaselineProfileGenerator
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generate() {
        rule.collect(packageName = TARGET_PACKAGE) {
            startActivityAndWait()
            device.waitForIdle()

            val width = device.displayWidth
            val height = device.displayHeight

            // Scroll the channel list (All tab).
            repeat(3) {
                device.swipe(width / 2, height * 3 / 4, width / 2, height / 4, 20)
                device.waitForIdle()
            }
            // Scroll back to the top.
            repeat(3) {
                device.swipe(width / 2, height / 4, width / 2, height * 3 / 4, 20)
                device.waitForIdle()
            }

            // Open the first channel card if present.
            device.click(width / 2, (height * 0.22f).toInt())
            device.waitForIdle()
            repeat(4) {
                device.swipe(width / 2, height * 3 / 4, width / 2, height / 4, 20)
                device.waitForIdle()
            }
            repeat(3) {
                device.swipe(width / 2, height / 4, width / 2, height * 3 / 4, 20)
                device.waitForIdle()
            }

            // Back to the channel list (system back).
            device.pressBack()
            device.waitForIdle()

            // Open settings via the top-right action.
            clickByDescOrFallback("Settings", width * 0.92f, height * 0.07f)
            device.waitForIdle()

            repeat(4) {
                device.swipe(width / 2, height * 3 / 4, width / 2, height / 4, 20)
                device.waitForIdle()
            }
            repeat(4) {
                device.swipe(width / 2, height / 4, width / 2, height * 3 / 4, 20)
                device.waitForIdle()
            }

            // Open the Appearance (theme) sheet, let it settle, close it.
            clickByTextOrFallback("Appearance", width / 2f, height * 0.14f)
            device.waitForIdle()
            device.pressBack()
            device.waitForIdle()

            // Open the Accent color sheet, let it settle, close it.
            clickByTextOrFallback("Accent color", width / 2f, height * 0.20f)
            device.waitForIdle()
            device.pressBack()
            device.waitForIdle()

            device.pressBack()
            device.waitForIdle()
        }
    }

    private fun androidx.benchmark.macro.MacrobenchmarkScope.clickByDescOrFallback(
        description: String,
        fallbackX: Float,
        fallbackY: Float
    ) {
        val node: UiObject2? = device.findObject(By.desc(description))
        if (node != null) {
            node.click()
        } else {
            device.click(fallbackX.toInt(), fallbackY.toInt())
        }
    }

    private fun androidx.benchmark.macro.MacrobenchmarkScope.clickByTextOrFallback(
        text: String,
        fallbackX: Float,
        fallbackY: Float
    ) {
        val node: UiObject2? = device.findObject(By.text(text))
        if (node != null) {
            node.click()
        } else {
            device.click(fallbackX.toInt(), fallbackY.toInt())
        }
    }

    private companion object {
        const val TARGET_PACKAGE = "io.github.denis201git.tgspyglass.fork"
    }
}
