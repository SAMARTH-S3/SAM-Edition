// SPDX-License-Identifier: GPL-3.0-or-later
package com.movtery.zalithlauncher.game.launch

import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.utils.isLowerVer
import com.movtery.zalithlauncher.setting.RendererSettings
import com.movtery.zalithlauncher.setting.enums.ResolutionRule
import java.io.File

enum class SamPerformance(
    val label: String, val scale: Int, val chunks: Int, val simulation: Int,
    val particles: Int, val entityScale: Double, val cap: Int
) {
    ULTRA("Ultra Performance", 55, 4, 5, 2, 0.5, 60),
    PVP("PvP Performance", 75, 6, 5, 2, 0.75, 90),
    BALANCED("Balanced", 85, 8, 6, 1, 0.85, 60),
    QUALITY("Quality", 100, 12, 8, 0, 1.0, 60),
    BATTERY("Battery saver", 60, 4, 5, 2, 0.5, 30),
    CUSTOM("Custom", 100, 8, 6, 1, 1.0, 60);

    fun select() {
        if (this != CUSTOM) {
            RendererSettings.resolutionRule.save(ResolutionRule.PERCENTAGE)
            RendererSettings.resolutionRatio.save(scale)
            RendererSettings.requestMaxRefreshRate.save(this == PVP)
        }
        RendererSettings.samProfile.save(name)
    }

    companion object {
        fun fromName(name: String) = entries.firstOrNull { it.name == name } ?: BALANCED

        fun applyTo(version: Version) {
            val profile = fromName(RendererSettings.samProfile.getValue())
            if (profile == CUSTOM) return
            val mc = version.getVersionInfo()?.minecraftVersion ?: return
            val options = File(version.getGameDir(), "options.txt")
            val backup = File(version.getGameDir(), "options.before-sam.txt")
            if (options.isFile && !backup.exists()) {
                val temp = File.createTempFile("options-backup", ".tmp", version.getGameDir())
                try {
                    options.copyTo(temp, overwrite = true)
                    if (!temp.renameTo(backup)) return
                } finally { temp.delete() }
            }
            val quality = profile == QUALITY
            with(MCOptions) {
                set("renderDistance", profile.chunks.toString())
                set("particles", profile.particles.toString())
                set("maxFps", profile.cap.toString())
                set("mipmapLevels", if (quality) "4" else "0")
                set("entityShadows", quality.toString())
                set("bobView", (quality || profile == BALANCED).toString())
                if (mc.isLowerVer("1.16")) set("fancyGraphics", quality.toString())
                else {
                    set("graphicsMode", if (quality) "1" else "0")
                    set("entityDistanceScaling", profile.entityScale.toString())
                }
                val clouds = if (quality) "fast" else "false"
                set("renderClouds", if (mc.isLowerVer("1.13")) clouds else "\"" + clouds + "\"")
                if (!mc.isLowerVer("1.18")) set("simulationDistance", profile.simulation.toString())
                if (!mc.isLowerVer("1.13")) {
                    set("biomeBlendRadius", if (quality) "2" else "0")
                    set("enableVsync", (profile != PVP).toString())
                }
            }
        }
    }
}
