package com.mousesnap

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.slider.Slider
import rikka.shizuku.Shizuku

class MainActivity : AppCompatActivity() {

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        setContentView(R.layout.activity_main)

        val angleSlider = findViewById<Slider>(R.id.sliderAngle)
        val stickSlider = findViewById<Slider>(R.id.sliderStick)
        val strSlider = findViewById<Slider>(R.id.sliderStrength)
        val sw = findViewById<Switch>(R.id.switchOn)
        val btnShizuku = findViewById<Button>(R.id.btnShizuku)
        val btnAcc = findViewById<Button>(R.id.btnAccessibility)

        angleSlider.addOnChangeListener { _, v, _ -> Engine.angleStep = v }
        stickSlider.addOnChangeListener { _, v, _ -> Engine.stickRadius = v }
        strSlider.addOnChangeListener { _, v, _ -> Engine.stickStrength = v / 100f }
        sw.setOnCheckedChangeListener { _, on ->
            Engine.enabled = on
            if (on) startForegroundService(Intent(this, SnapService::class.java))
        }

        btnShizuku.setOnClickListener {
            (application as SnapApp).requestShizuku()
            if (Shizuku.isPreV11() || Shizuku.checkSelfPermission() == 0) {
                Toast.makeText(this, "Shizuku OK", Toast.LENGTH_SHORT).show()
            }
        }

        btnAcc.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
    }
}
