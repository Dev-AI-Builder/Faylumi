package app.faylumi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.faylumi.core.navigation.FaylumiApp
import app.faylumi.design.theme.FaylumiTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as FaylumiApplication).container
        val versionName = try {
            packageManager.getPackageInfo(packageName, 0).versionName ?: "0.1.0"
        } catch (_: Exception) {
            "0.1.0"
        }

        setContent {
            val themeMode by container.themeMode.collectAsStateWithLifecycle()
            val windowSizeClass = calculateWindowSizeClass(this)

            FaylumiTheme(themeMode = themeMode) {
                FaylumiApp(
                    widthSizeClass = windowSizeClass.widthSizeClass,
                    themeMode = themeMode,
                    onThemeModeChange = container::setThemeMode,
                    versionName = versionName
                )
            }
        }
    }
}
