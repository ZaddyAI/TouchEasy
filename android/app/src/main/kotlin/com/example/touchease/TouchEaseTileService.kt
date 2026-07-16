package com.example.touchease

import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class TouchEaseTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    override fun onClick() {
        super.onClick()

        val svc = OverlayService.currentService
        if (svc != null) {
            svc.toggleOverlayVisibility()
        } else {
            val intent = Intent(this, OverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
        }
        updateTile()
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val svc = OverlayService.currentService
        val isHidden = OverlayService.wasAutoHidden

        if (svc != null && !isHidden) {
            tile.label = "Hide"
            tile.contentDescription = "Hide TouchEase overlay"
            tile.state = Tile.STATE_ACTIVE
            tile.icon = Icon.createWithResource(this, R.drawable.ic_touchease_tile)
        } else {
            tile.label = "Show"
            tile.contentDescription = "Show TouchEase overlay"
            tile.state = Tile.STATE_INACTIVE
            tile.icon = Icon.createWithResource(this, R.drawable.ic_touchease_tile)
        }
        tile.updateTile()
    }
}
