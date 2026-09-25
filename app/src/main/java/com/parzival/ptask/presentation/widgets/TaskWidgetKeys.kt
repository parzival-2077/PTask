package com.parzival.ptask.presentation.widgets

import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.action.ActionParameters


object TaskWidgetKeys {
    object Prefs {
        val tasksListPK = stringPreferencesKey("tasksListPK")
    }
    val taskIdParam = ActionParameters.Key<Int>("taskIdParam")
}