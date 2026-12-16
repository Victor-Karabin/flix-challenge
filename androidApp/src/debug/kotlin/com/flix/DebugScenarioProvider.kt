package com.flix

import android.app.Activity
import android.app.Application
import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import co.touchlab.kermit.Logger
import com.flix.testing.timetable.TimetableFakes
import com.flix.testing.timetable.TimetableScenario

// Debug builds only: lets UI tests and manual QA pick a :testing fake scenario through the
// "timetableScenario" intent extra, so any screen state can be shown. Release builds do not contain it.
internal class DebugScenarioProvider : ContentProvider() {
    override fun onCreate(): Boolean {
        (context?.applicationContext as? Application)
            ?.registerActivityLifecycleCallbacks(ScenarioFromIntent)

        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor? = null

    override fun getType(uri: Uri): String? = null

    override fun insert(
        uri: Uri,
        values: ContentValues?,
    ): Uri? = null

    override fun delete(
        uri: Uri,
        selection: String?,
        selectionArgs: Array<out String>?,
    ): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?,
    ): Int = 0

    private object ScenarioFromIntent : Application.ActivityLifecycleCallbacks {
        private const val SCENARIO_EXTRA = "timetableScenario"
        private val logger = Logger.withTag("DebugScenario")

        override fun onActivityCreated(
            activity: Activity,
            savedInstanceState: Bundle?,
        ) {
            val name = activity.intent
                ?.getStringExtra(SCENARIO_EXTRA)
                ?.takeIf { savedInstanceState == null } ?: return
            val scenario = TimetableScenario.fromName(name)

            if (scenario == null) {
                logger.w { "Unknown timetable scenario '$name'; using the live source" }
            } else {
                TimetableFakes.useScenario(scenario)
                logger.i { "Timetable scenario $scenario in use" }
            }
        }

        override fun onActivityStarted(activity: Activity) = Unit

        override fun onActivityResumed(activity: Activity) = Unit

        override fun onActivityPaused(activity: Activity) = Unit

        override fun onActivityStopped(activity: Activity) = Unit

        override fun onActivitySaveInstanceState(
            activity: Activity,
            outState: Bundle,
        ) = Unit

        override fun onActivityDestroyed(activity: Activity) = Unit
    }
}
