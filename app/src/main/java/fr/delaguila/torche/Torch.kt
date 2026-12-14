package fr.delaguila.torche

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.widget.Toast

/** État et commandes de la torche. La source de vérité du « allumé » pour le widget
 *  est SharedPreferences : le process peut renaître entre deux clics. */
object Torch {
    private const val PREFS = "torche"
    private const val KEY_ON = "on"

    fun hasPermission(context: Context) =
        context.checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    fun hasFlash(context: Context): Boolean = cameraId(context) != null

    private fun cameraId(context: Context): String? {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return null
        return runCatching {
            cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
    }

    fun isOn(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ON, false)

    /** Allume ou éteint ; renvoie le nouvel état, ou null en cas d'échec (pas de flash, permission). */
    fun setOn(context: Context, on: Boolean): Boolean? {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return null
        val id = cameraId(context) ?: return null
        if (!hasPermission(context)) {
            Toast.makeText(context, R.string.perm_needed, Toast.LENGTH_SHORT).show()
            return null
        }
        return try {
            cm.setTorchMode(id, on)
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putBoolean(KEY_ON, on).apply()
            on
        } catch (e: Exception) {
            null
        }
    }

    fun toggle(context: Context): Boolean? = setOn(context, !isOn(context))
}
