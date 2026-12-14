package com.github.juliush15.musicplayer

import android.app.Application
import com.github.juliush15.musicplayer.data.AppContainer
import com.github.juliush15.musicplayer.data.DefaultAppContainer

class MusicPlayerApplication: Application() {
    /**
     * AppContainer instance used by the rest of classes to obtain dependencies
     */

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}