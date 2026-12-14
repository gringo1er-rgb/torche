package fr.delaguila.torche

import android.content.Context
import android.hardware.camera2.CameraManager
import android.os.Bundle
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var status: TextView
    private var torchCallback: CameraManager.TorchCallback? = null

    private val askPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            render(if (granted) null else getString(R.string.perm_needed))
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        status = findViewById(R.id.status)
        findViewById<android.widget.Button>(R.id.toggle).setOnClickListener { onClick() }
    }

    private fun onClick() {
        if (!Torch.hasFlash(this)) {
            render(getString(R.string.no_flash))
            return
        }
        if (!Torch.hasPermission(this)) {
            askPermission.launch(android.Manifest.permission.CAMERA)
            return
        }
        val state = Torch.toggle(this)
        TorchWidgetProvider.refreshAll(this)
        render(if (state == null) getString(R.string.toggle_failed) else null)
    }

    override fun onResume() {
        super.onResume()
        render(null)
        if (!Torch.hasFlash(this)) return
        val cm = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        torchCallback = object : CameraManager.TorchCallback() {
            override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
                runOnUiThread { render(null) }
            }
        }.also { cm.registerTorchCallback(it, null) }
    }

    override fun onPause() {
        torchCallback?.let { (getSystemService(Context.CAMERA_SERVICE) as CameraManager).unregisterTorchCallback(it) }
        torchCallback = null
        super.onPause()
    }

    private fun render(error: String?) {
        val on = Torch.isOn(this)
        findViewById<android.widget.Button>(R.id.toggle).text =
            getString(if (on) R.string.turn_off else R.string.turn_on)
        status.text = when {
            error != null -> error
            !Torch.hasFlash(this) -> getString(R.string.no_flash)
            else -> getString(if (on) R.string.state_on else R.string.state_off)
        }
    }
}
