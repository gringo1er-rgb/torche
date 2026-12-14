package fr.delaguila.torche

import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button
import android.widget.TextView

/** Activité translucide derrière le widget : bascule la torche puis se ferme. */
class WidgetToggleActivity : AppCompatActivity() {

    private val askPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) Torch.toggle(this)
            TorchWidgetProvider.refreshAll(this)
            finish()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Torch.hasFlash(this)) {
            TextView(this).apply {
                text = getString(R.string.no_flash)
                setPadding(64, 64, 64, 64)
            }.also { setContentView(it) }
            return
        }
        if (!Torch.hasPermission(this)) {
            askPermission.launch(android.Manifest.permission.CAMERA)
            return
        }
        Torch.toggle(this)
        TorchWidgetProvider.refreshAll(this)
        finish()
    }
}
