package com.osysmob.core.data.apps

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.os.UserHandle
import android.os.UserManager
import android.util.LruCache
import androidx.core.content.getSystemService
import androidx.core.graphics.drawable.toBitmap
import com.osysmob.core.data.IoDispatcher
import dagger.hilt.android.qualifiers.ApplicationContext
import java.text.Collator
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** Reads apps through [LauncherApps], Android's official service for home screens. */
@Singleton
internal class SystemAppRepository
@Inject
constructor(
    @param:ApplicationContext private val context: Context,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : AppRepository {
    private val launcherApps = checkNotNull(context.getSystemService<LauncherApps>())
    private val userManager = checkNotNull(context.getSystemService<UserManager>())
    private val iconSize = (ICON_SIZE_DP * context.resources.displayMetrics.density).roundToInt()
    private val icons = LruCache<InstalledApp, Bitmap>(MAX_CACHED_ICONS)

    override val apps: Flow<List<InstalledApp>> =
        packageChanges()
            .conflate()
            .map { loadApps() }
            .distinctUntilChanged()
            .flowOn(ioDispatcher)

    override suspend fun icon(app: InstalledApp): Bitmap? = icons.get(app) ?: withContext(ioDispatcher) {
        findActivity(app.id)
            ?.getBadgedIcon(context.resources.displayMetrics.densityDpi)
            ?.toBitmap(iconSize, iconSize)
            ?.also { icons.put(app, it) }
    }

    override fun open(app: InstalledApp): Boolean {
        val user = userManager.getUserForSerialNumber(app.id.profile) ?: return false
        return try {
            launcherApps.startMainActivity(app.id.component(), user, null, null)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    private fun loadApps(): List<InstalledApp> {
        val byName = compareBy(Collator.getInstance(), InstalledApp::label)
        return launcherApps.profiles
            .flatMap { user -> launcherApps.getActivityList(null, user) }
            .filter { it.componentName.packageName != context.packageName }
            .map { it.toInstalledApp() }
            .sortedWith(byName)
    }

    private fun LauncherActivityInfo.toInstalledApp() = InstalledApp(
        id = AppId(componentName.packageName, componentName.className, userManager.getSerialNumberForUser(user)),
        label = label.toString(),
        // Android installs every update into a new folder.
        revision = applicationInfo.sourceDir.orEmpty()
    )

    private fun findActivity(id: AppId): LauncherActivityInfo? {
        val user = userManager.getUserForSerialNumber(id.profile) ?: return null
        return try {
            launcherApps.resolveActivity(Intent(Intent.ACTION_MAIN).setComponent(id.component()), user)
        } catch (_: SecurityException) {
            // The work profile was removed while its icons were loading.
            null
        }
    }

    private fun AppId.component() = ComponentName(packageName, activityName)

    /** Emits once at the start, then after every change to the installed apps. */
    private fun packageChanges(): Flow<Unit> = callbackFlow {
        val callback =
            object : LauncherApps.Callback() {
                override fun onPackageAdded(packageName: String, user: UserHandle) = changed()

                override fun onPackageChanged(packageName: String, user: UserHandle) = changed()

                override fun onPackageRemoved(packageName: String, user: UserHandle) = changed()

                override fun onPackagesAvailable(names: Array<out String>, user: UserHandle, replacing: Boolean) =
                    changed()

                override fun onPackagesUnavailable(names: Array<out String>, user: UserHandle, replacing: Boolean) =
                    changed()

                private fun changed() {
                    trySend(Unit)
                }
            }
        launcherApps.registerCallback(callback, Handler(Looper.getMainLooper()))
        send(Unit)
        awaitClose { launcherApps.unregisterCallback(callback) }
    }

    private companion object {
        const val ICON_SIZE_DP = 48
        const val MAX_CACHED_ICONS = 200
    }
}
