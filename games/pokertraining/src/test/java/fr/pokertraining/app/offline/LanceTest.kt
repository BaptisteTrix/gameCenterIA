package fr.pokertraining.app.offline

import android.os.Looper
import androidx.test.core.app.ActivityScenario
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Le poker hors ligne s'ouvre, puis une partie démarre, sans planter. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LanceTest {
    @Test fun ouvreEtCommence() {
        ActivityScenario.launch(OfflineActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                shadowOf(Looper.getMainLooper()).idle()
                val field = OfflineActivity::class.java.declaredFields.first { it.name.contains("vm") }
                field.isAccessible = true
                ((field.get(activity) as Lazy<*>).value as OfflineViewModel).start()
                shadowOf(Looper.getMainLooper()).idle()
                assertFalse(activity.isFinishing)
            }
        }
    }
}
