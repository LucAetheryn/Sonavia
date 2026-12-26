package com.maxrave.simpmusic.ui.widget

import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver

/**
 * Dedicated 2x1 picker entry. It reuses the live playback state and artwork pipeline from
 * TurntableWidget; the granted widget size selects the compact composition.
 */
class TurntableCompactWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TurntableCompactWidget()
}

private class TurntableCompactWidget : TurntableWidget()
