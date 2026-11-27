package com.example.test1

import android.app.Application
import com.example.test1.di.AppContainer

class PatientsApplication : Application() {
    // Le conteneur reçoit le Context : il en a besoin pour DataStore et Room
    val container by lazy { AppContainer(this) }
}
