package app.meridian

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import app.meridian.ui.FamilyTheme
import app.meridian.ui.MeridianScreen
import app.meridian.ui.MeridianState
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w360dp-h640dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenshotTest {

    private val fixed = 1_767_225_600_000L

    @Test
    fun gridScreenRenders() {
        val presets = Zones.presets()
        val state = MeridianState(cities = listOf(presets[0], presets[1], presets[9]), nowMillis = fixed)
        render("/tmp/meridian.png", state, presets)
    }

    @Test
    fun fourCitiesRenders() {
        val presets = Zones.presets()
        val state = MeridianState(cities = listOf(presets[0], presets[5], presets[7], presets[11]), nowMillis = fixed)
        render("/tmp/meridian-four.png", state, presets)
    }

    private fun render(path: String, state: MeridianState, presets: List<Zones.City>) {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        activity.setTheme(android.R.style.Theme_Material_Light_NoActionBar)
        activity.actionBar?.hide()
        activity.setContent {
            FamilyTheme(accent = MeridianAccent) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MeridianScreen(state = state, presets = presets, accent = MeridianAccent, onToggle = {})
                }
            }
        }
        ShadowLooper.idleMainLooper()
        val root: View = activity.window.decorView
        root.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(2600, View.MeasureSpec.EXACTLY))
        root.layout(0, 0, 1080, 2600)
        val bitmap = Bitmap.createBitmap(1080, 2600, Bitmap.Config.ARGB_8888)
        root.draw(Canvas(bitmap))
        FileOutputStream(path).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertEquals(1080, bitmap.width)
    }
}
