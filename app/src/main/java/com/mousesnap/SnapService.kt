package com.mousesnap

import android.app.*
import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import rikka.shizuku.Shizuku
import rikka.shizuku.Shizuku.UserServiceArgs

class SnapService : Service() {

    private var userSvc: IMouseSnapService? = null
    private var args: UserServiceArgs? = null

    private val conn = object : ServiceConnection {
        override fun onServiceConnected(n: ComponentName?, b: IBinder?) {
            userSvc = IMouseSnapService.Stub.asInterface(b)
            PointerAccessibilityService.instance?.bindUserService(userSvc)
            userSvc?.startEngine()
        }
        override fun onServiceDisconnected(n: ComponentName?) { userSvc = null }
    }

    override fun onCreate() {
        super.onCreate()
        startForeground(1, buildNotif())
        bindShizuku()
    }

    private fun bindShizuku() {
        val a = UserServiceArgs(ComponentName(this, MouseSnapUserService::class.java))
            .daemon(false).processNameSuffix("snap").debuggable(BuildConfig.DEBUG)
        args = a
        Shizuku.bindUserService(a, conn)
    }

    private fun buildNotif(): Notification {
        val ch = if (Build.VERSION.SDK_INT >= 26)
            NotificationChannel("snap", "MouseSnap", NotificationManager.IMPORTANCE_LOW).also {
                getSystemService(NotificationManager::class.java).createNotificationChannel(it)
            } else null
        return NotificationCompat.Builder(this, "snap")
            .setContentTitle("MouseSnap đang chạy")
            .setContentText("Nắn tâm 100% đang bật")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setOngoing(true)
            .build()
    }

    override fun onStartCommand(i: Intent?, f: Int, s: Int) = START_STICKY

    override fun onTaskRemoved(rootIntent: Intent?) {
        // sống sót khi vuốt app khỏi recents
        val restart = Intent(applicationContext, SnapService::class.java)
        val pi = PendingIntent.getService(this, 1, restart,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        (getSystemService(ALARM_SERVICE) as AlarmManager).set(
            AlarmManager.ELAPSED_REALTIME,
            android.os.SystemClock.elapsedRealtime() + 800, pi)
        super.onTaskRemoved(rootIntent)
    }

    override fun onBind(i: Intent?) = null

    override fun onDestroy() {
        args?.let { runCatching { Shizuku.unbindUserService(it, conn, true) } }


                super.onDestroy()
    }
}
    
