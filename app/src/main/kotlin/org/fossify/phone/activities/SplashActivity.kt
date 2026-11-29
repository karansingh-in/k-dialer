package org.fossify.phone.activities

import android.content.Intent
import android.os.Bundle
import org.fossify.commons.activities.BaseSplashActivity
import org.fossify.phone.BuildConfig

class SplashActivity : BaseSplashActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        if (BuildConfig.DEBUG) {
            // Commons checks for its official signing key. A debug fork is
            // expected to fail that check; opt out only for local verification.
            getSharedPreferences("Prefs", MODE_PRIVATE)
                .edit()
                .putInt("app_sideloading_status", 2)
                .apply()
        }
        super.onCreate(savedInstanceState)
    }

    override fun initActivity() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
