package com.example.quest3utility

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.provider.Settings
import java.io.File

data class Result(val title: String, val status: String, val details: String)

object Checks {
    fun device(): Result {
        val maker = Build.MANUFACTURER.lowercase()
        val meta = maker == "oculus" || maker == "meta"
        val status = when {
            meta && (Build.MODEL == "Quest 3" || Build.DEVICE == "eureka") -> "Meta Quest 3"
            meta && (Build.MODEL == "Quest 3S" || Build.DEVICE == "panther") -> "Meta Quest 3S"
            meta -> "Other Meta headset"
            else -> "Not a Quest headset"
        }
        return Result("Device", status,
            "Maker: ${Build.MANUFACTURER}\nModel: ${Build.MODEL}\nCodename: ${Build.DEVICE}")
    }

    // These are Android build values. The Horizon OS version shown in
    // headset Settings can use a different number.
    fun firmware() = Result("Firmware", Build.VERSION.INCREMENTAL,
        "Build: ${Build.DISPLAY}\nAndroid: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n" +
        "Security patch: ${Build.VERSION.SECURITY_PATCH}")

    fun adb(context: Context): Result {
        val enabled = try {
            Settings.Global.getInt(context.contentResolver, Settings.Global.ADB_ENABLED) == 1
        } catch (e: Exception) { null }

        // Sticky system broadcast; not part of the public SDK, so it may be missing.
        val usb: Intent? = context.registerReceiver(
            null, IntentFilter("android.hardware.usb.action.USB_STATE"))
        val cable = when (usb?.getBooleanExtra("connected", false)) {
            true -> "connected"
            false -> "not connected"
            null -> "unknown"
        }
        val status = when (enabled) {
            true -> "USB debugging on"
            false -> "USB debugging off"
            null -> "Unknown"
        }
        return Result("ADB", status,
            "USB data link: $cable\nThis can't confirm a computer is authorised. Run \"adb devices\" to check.")
    }

    // Read-only: never runs su and never changes anything.
    fun root(): Result {
        val found = mutableListOf<String>()
        listOf("/system/bin/su", "/system/xbin/su", "/sbin/su", "/su/bin/su",
            "/data/local/bin/su", "/data/local/xbin/su")
            .filter { File(it).exists() }.forEach { found.add("su file: $it") }
        if (Build.TAGS?.contains("test-keys") == true) found.add("Build signed with test keys")
        return if (found.isEmpty())
            Result("Root", "No signs found", "Hidden root can evade these checks.")
        else Result("Root", "Possible root", found.joinToString("\n"))
    }
}
