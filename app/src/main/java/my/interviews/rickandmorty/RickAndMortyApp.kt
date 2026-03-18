package my.interviews.rickandmorty

import android.app.Application
import my.interviews.rickandmorty.di.AppComponent
import my.interviews.rickandmorty.di.DaggerAppComponent

class RickAndMortyApp : Application() {

    lateinit var appComponent: AppComponent
        private set

    override fun onCreate() {
        super.onCreate()
        appComponent = DaggerAppComponent.builder()
            .application(this)
            .build()

    }
}