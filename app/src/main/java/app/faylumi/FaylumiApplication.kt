package app.faylumi

import android.app.Application
import app.faylumi.core.di.AppContainer

class FaylumiApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.initializeAsync()
    }
}
