package io.github.fate_grand_automata.scripts.modules

import io.github.fate_grand_automata.scripts.IFgoAutomataApi
import io.github.fate_grand_automata.scripts.Images
import io.github.fate_grand_automata.scripts.ScriptNotify
import io.github.fate_grand_automata.scripts.entrypoints.AutoBattle
import io.github.lib_automata.dagger.ScriptScope
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

@ScriptScope
class Refill @Inject constructor(api: IFgoAutomataApi) : IFgoAutomataApi by api {
    var timesRefilled = 0
        private set

    /**
     * Refills the AP with apples depending on preferences.
     * If needed, loops and wait for AP regeneration
     */
    private fun refillOnce(afterCompletedRun: Boolean) {
        val perServerConfigPref = prefs.selectedServerConfigPref

        if (perServerConfigPref.resources.isNotEmpty() &&
            timesRefilled < perServerConfigPref.currentAppleCount
        ) {
            // TODO check for OK image between each resource
            perServerConfigPref.resources
                .flatMap { locations.locate(it) }
                .forEach { it.click() }

            1.seconds.wait()
            locations.staminaOkClick.click()
            ++timesRefilled

            3.seconds.wait()
        } else if (perServerConfigPref.waitForAPRegen) {
            locations.staminaCloseClick.click()

            messages.notify(ScriptNotify.WaitForAPRegen(afterCompletedRun = afterCompletedRun))

            60.seconds.wait()
        } else {
            throw AutoBattle.BattleExitException(AutoBattle.ExitReason.APRanOut)
        }
    }

    fun refill(afterCompletedRun: Boolean) {
        if (images[Images.Stamina] in locations.staminaScreenRegion) {
            refillOnce(afterCompletedRun)
        }
    }

    fun autoDecrement() {
        val perServerConfigPref = prefs.selectedServerConfigPref
        // Auto-decrement apples
        perServerConfigPref.currentAppleCount -= timesRefilled
    }
}
