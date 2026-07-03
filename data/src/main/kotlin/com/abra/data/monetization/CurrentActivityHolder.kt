package com.abra.data.monetization

import android.app.Activity
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CurrentActivityHolder
    @Inject
    constructor() {
        private val activityRef = AtomicReference<Activity?>(null)

        fun setActivity(activity: Activity?) {
            activityRef.set(activity)
        }

        fun getActivity(): Activity? = activityRef.get()
    }
