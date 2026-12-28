package app.meridian

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import app.meridian.ui.FamilyTheme
import app.meridian.ui.MeridianApp

/** Meridian's accent: a deep teal, one of the family's accents. */
val MeridianAccent = androidx.compose.ui.graphics.Color(0xFF1F6F6B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            FamilyTheme(accent = MeridianAccent) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MeridianApp(accent = MeridianAccent)
                }
            }
        }
    }
}
