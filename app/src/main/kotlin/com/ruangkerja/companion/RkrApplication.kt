package com.ruangkerja.companion

import android.app.Application

class RkrApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
