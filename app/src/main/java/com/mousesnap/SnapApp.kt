package com.mousesnap

import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

class SnapApp : Application(), Shizuku.OnRequestPermissionResultListener {

    override fun onCreate() {
        super.onCreate()
        Shizuku.addRequestPermissionResultListener(this)
    }

    override fun onRequestPermissionResult(req: Int, res: Int) {
        if (res == PackageManager.PERMISSION_GRANTED) {
            val svc = Intent(this, SnapService::class.java)
            startForegroundService(svc)
        }
    }

    fun requestShizuku() {
        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            Shizuku.requestPermission(1001)
        }
    }
}
