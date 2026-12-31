package com.example.oneplaymk5.carui

import android.content.Context

/**
 * Short-video style apps. Selected packages get the expanded-window treatment (ignore the
 * orientation request, fullscreen/freeform at 1731x720) and the short-video lifecycle
 * (media keys, pausing music, etc.).
 *
 * The list is user-editable: 设置 -> 车机界面 -> 短视频自适应名单. By default (no preference saved yet)
 * the five built-in suggestions [DEFAULTS] are all selected; the user may untick any of them and
 * tick other installed apps. Selection is stored by [CarUiSettings.shortVideoPackages].
 */
internal object ShortVideoApps {
    /** Built-in suggested packages, selected by default (but untickable). */
    val DEFAULTS = listOf(
        "com.ss.android.ugc.aweme",
        "com.phoenix.read",
        "com.smile.gifmaker",
        "com.ss.android.ugc.aweme.lite",
        "com.kuaishou.nebula",
    )

    /** Kept as an alias of [DEFAULTS] for existing callers/tests. */
    val packages: List<String> get() = DEFAULTS

    /** Currently selected packages (defaults on first run, then whatever the user saved). */
    val selectedPackages: Set<String> get() = CarUiSettings.shortVideoPackages

    fun isSupported(packageName: String) = packageName in selectedPackages

    /**
     * True when the package may be offered in the editable picker: has a launcher and is not our
     * own package, CarLink, WeChat, a map (or the active map) or a known music player.
     */
    fun isSelectable(packageName: String, ownPackage: String, activeMap: MapProvider? = null): Boolean =
        packageName.isNotBlank() && packageName != ownPackage && packageName != "com.miui.carlink" &&
            packageName != ProjectionApps.WECHAT_PACKAGE && packageName != activeMap?.packageName &&
            MapProvider.entries.none { it.packageName == packageName } &&
            !MusicApps.isKnownPlayer(packageName)

    /** Currently selected apps that are installed with a launcher (defaults + user picks). */
    fun installed(context: Context) = MusicApps.installedEntries(context, selectedPackages.toList())
}
