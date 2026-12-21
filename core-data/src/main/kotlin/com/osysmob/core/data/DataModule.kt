package com.osysmob.core.data

import android.content.Context
import androidx.room.Room
import com.osysmob.core.data.apps.AppRepository
import com.osysmob.core.data.apps.SystemAppRepository
import com.osysmob.core.data.dock.AndroidDockDefaults
import com.osysmob.core.data.dock.DockDefaults
import com.osysmob.core.data.dock.DockRepository
import com.osysmob.core.data.dock.RoomDockRepository
import com.osysmob.core.data.layout.HomeLayoutRepository
import com.osysmob.core.data.layout.RoomHomeLayoutRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/** The dispatcher for reading from the system or from disk. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class IoDispatcher

@Module
@InstallIn(SingletonComponent::class)
internal interface DataModule {
    @Binds
    fun appRepository(implementation: SystemAppRepository): AppRepository

    @Binds
    fun homeLayoutRepository(implementation: RoomHomeLayoutRepository): HomeLayoutRepository

    @Binds
    fun dockRepository(implementation: RoomDockRepository): DockRepository

    @Binds
    fun dockDefaults(implementation: AndroidDockDefaults): DockDefaults

    companion object {
        @Provides
        @IoDispatcher
        fun ioDispatcher(): CoroutineDispatcher = Dispatchers.IO

        @Provides
        @Singleton
        fun database(@ApplicationContext context: Context): OSysMobDatabase =
            Room.databaseBuilder(context, OSysMobDatabase::class.java, OSysMobDatabase.FILE_NAME)
                .addCallback(OSysMobDatabase.FirstLayout)
                .build()
    }
}
