package app.faylumi.core.di

import android.content.Context
import app.faylumi.design.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manual dependency injection container for Faylumi.
 * Phase 2 will add Room database, repositories, and DataStore persistence here.
 */
class AppContainer(context: Context) {
    val appContext: Context = context.applicationContext

    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
    }
}
