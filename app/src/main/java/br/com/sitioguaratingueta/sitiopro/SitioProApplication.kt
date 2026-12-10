package br.com.sitioguaratingueta.sitiopro

import android.app.Application

class SitioProApplication : Application() {
    val container: AppContainer by lazy { AppContainer(applicationContext) }
}
