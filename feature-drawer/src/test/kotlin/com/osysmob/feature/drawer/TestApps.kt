package com.osysmob.feature.drawer

import com.osysmob.core.data.apps.AppId
import com.osysmob.core.data.apps.InstalledApp

internal fun apps(vararg labels: String) = labels.map { label ->
    InstalledApp(AppId(packageName = "com.example.$label", activityName = "Main", profile = 0), label, revision = "1")
}
