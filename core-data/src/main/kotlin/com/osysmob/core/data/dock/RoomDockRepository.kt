package com.osysmob.core.data.dock

import com.osysmob.core.data.OSysMobDatabase
import com.osysmob.core.data.apps.AppRepository
import com.osysmob.core.data.apps.InstalledApp
import com.osysmob.core.data.dock.DockRepository.Companion.SIZE
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first

internal class RoomDockRepository
@Inject
constructor(
    database: OSysMobDatabase,
    apps: AppRepository,
    private val defaults: DockDefaults
) : DockRepository {
    private val slots = database.dockSlots()

    override val dock: Flow<List<InstalledApp?>> =
        combine(slots.slots(), apps.apps, ::arrange).distinctUntilChanged()

    override suspend fun add(app: InstalledApp): Boolean {
        val current = dock.first()
        val empty = current.indexOf(null)
        return when {
            current.any { it?.id == app.id } -> true

            empty < 0 -> false

            else -> {
                slots.save(DockSlotEntity.of(empty, app.id))
                true
            }
        }
    }

    override suspend fun remove(app: InstalledApp) {
        dock.first().forEachIndexed { position, shown ->
            if (shown?.id == app.id) slots.save(DockSlotEntity.of(position, app = null))
        }
    }

    /** A removed app leaves its slot empty until the user fills it again or reinstalls the app. */
    private fun arrange(changed: List<DockSlotEntity>, installed: List<InstalledApp>): List<InstalledApp?> {
        val byPosition = changed.associateBy { it.position }
        val chosen = changed.mapNotNull { it.app }.toSet()
        return List(SIZE) { position ->
            val slot = byPosition[position]
            if (slot != null) {
                installed.find { it.id == slot.app }
            } else {
                // The personal profile has the lowest number.
                defaults.packageFor(position)?.let { name ->
                    installed.filter { it.id.packageName == name && it.id !in chosen }.minByOrNull { it.id.profile }
                }
            }
        }
    }
}
