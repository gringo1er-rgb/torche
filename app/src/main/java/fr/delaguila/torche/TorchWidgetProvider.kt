package fr.delaguila.torche

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class TorchWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        ids.forEach { render(context, mgr, it) }
    }

    companion object {
        private fun render(context: Context, mgr: AppWidgetManager, id: Int) {
            val on = Torch.isOn(context)
            val views = RemoteViews(context.packageName, R.layout.widget_torche)
            // Le clic passe par l'activité translucide : elle a le droit de demander la
            // permission CAMERA et d'appeler setTorchMode en contexte utilisateur.
            val click = Intent(context, WidgetToggleActivity::class.java)
            val pi = PendingIntent.getActivity(
                context, id, click,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_button, pi)
            views.setImageViewResource(
                R.id.widget_button,
                if (on) R.drawable.ic_flash_on else R.drawable.ic_flash_off
            )
            views.setContentDescription(
                R.id.widget_button,
                context.getString(if (on) R.string.desc_on else R.string.desc_off)
            )
            mgr.updateAppWidget(id, views)
        }

        /** À appeler après tout changement d'état (bouton de l'app ou du widget). */
        fun refreshAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, TorchWidgetProvider::class.java))
            ids.forEach { render(context, mgr, it) }
        }
    }
}
