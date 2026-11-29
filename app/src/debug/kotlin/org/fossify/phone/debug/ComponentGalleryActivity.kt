package org.fossify.phone.debug

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import org.fossify.phone.R

/** Debug-only visual gallery for the iOS token system. Not shipped in release. */
class ComponentGalleryActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_component_gallery)
    }
}
