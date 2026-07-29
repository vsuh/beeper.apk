package com.beeper.vscraft

import android.content.Context
import com.google.gson.Gson
import java.io.InputStreamReader

object ConfigManager {
    fun getConfig(context: Context): BeeperConfig? {
        return try {
            val stream = context.assets.open("config.json")
            val reader = InputStreamReader(stream)
            Gson().fromJson(reader, BeeperConfig::class.java).also {
                reader.close()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
