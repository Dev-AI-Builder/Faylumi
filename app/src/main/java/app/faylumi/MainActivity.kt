package app.faylumi

import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.faylumi.core.common.LocaleHelper
import app.faylumi.core.navigation.FaylumiApp
import app.faylumi.data.preferences.UserPreferences
import app.faylumi.design.theme.FaylumiTheme

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            val savedTag = LocaleHelper.readSavedLanguageTag(newBase)
            super.attachBaseContext(LocaleHelper.wrapContext(newBase, savedTag))
        } else {
            super.attachBaseContext(newBase)
        }
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as FaylumiApplication).container
        val versionName = BuildConfig.VERSION_NAME

        setContent {
            val prefs by container.preferencesRepository.userPreferences
                .collectAsStateWithLifecycle(initialValue = UserPreferences())
            val windowSizeClass = calculateWindowSizeClass(this)
            val baseDensity = LocalDensity.current

            val scaledDensity = Density(
                density = baseDensity.density,
                fontScale = (baseDensity.fontScale * prefs.textScaleBoost).coerceIn(0.85f, 2.2f)
            )

            val localizedContext = remember(this, prefs.languageTag) {
                LocaleHelper.wrapContext(this, prefs.languageTag)
            }
            val localizedConfig = remember(localizedContext) {
                localizedContext.resources.configuration
            }

            CompositionLocalProvider(
                LocalDensity provides scaledDensity,
                LocalContext provides localizedContext,
                LocalConfiguration provides localizedConfig
            ) {
                FaylumiTheme(themeMode = prefs.themeMode) {
                    FaylumiApp(
                        container = container,
                        prefs = prefs,
                        widthSizeClass = windowSizeClass.widthSizeClass,
                        versionName = versionName
                    )
                }
            }
        }
    }
}
