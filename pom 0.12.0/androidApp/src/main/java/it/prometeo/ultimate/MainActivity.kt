package it.prometeo.ultimate

import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import it.prometeo.core.PrometeoApp
import it.prometeo.core.AndroidStoreInit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidStoreInit.context = applicationContext
        val (profile, plan) = AndroidHardwareProbe.inspect(this)
        val hardwareSummary = AndroidHardwareProbe.summary(profile, plan)
        setContent {
            PrometeoApp(
                platformName = "Android",
                adaptiveSummary = hardwareSummary,
                onOpenDataManager = { startActivity(Intent(this, DataManagerActivity::class.java)) },
                onOpenResourceCenter = { startActivity(Intent(this, ResourceCenterActivity::class.java)) },
                buildLabel = BuildConfig.VERSION_NAME
            )
        }
    }
}
