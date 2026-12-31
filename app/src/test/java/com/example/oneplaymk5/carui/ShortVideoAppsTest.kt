package com.example.oneplaymk5.carui

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Editable short-video whitelist (default-ticked model).
 * CarUiSettings.shortVideoPackages starts as the five built-in defaults (no Context needed);
 * every entry can be unticked; user-added entries can be ticked; reset restores the defaults.
 */
class ShortVideoAppsTest {
    @After fun restoreDefaults() {
        CarUiSettings.resetShortVideoPackages()
    }

    @Test fun detectsSupportedInstalledAppsWithoutUsingTheMusicPlayerList() {
        val douyin = "com.ss.android.ugc.aweme"
        val hongguo = "com.phoenix.read"
        val kuaishou = "com.smile.gifmaker"
        val qqMusic = "com.tencent.qqmusic"
        val installedWithLauncher = setOf(douyin, hongguo, kuaishou, qqMusic, "com.example.video")
        assertEquals(listOf(douyin, hongguo, kuaishou),
            ShortVideoApps.DEFAULTS.filter(installedWithLauncher::contains))
        assertFalse(ShortVideoApps.isSupported(qqMusic))
        assertFalse(MusicApps.isKnownPlayer(douyin))
        assertTrue(ShortVideoApps.isSupported("com.kuaishou.nebula"))
    }

    @Test fun fiveBuiltInDefaultsAreTickedOnFreshState() {
        CarUiSettings.resetShortVideoPackages()
        assertEquals(
            setOf("com.ss.android.ugc.aweme", "com.phoenix.read", "com.smile.gifmaker",
                "com.ss.android.ugc.aweme.lite", "com.kuaishou.nebula"),
            CarUiSettings.shortVideoPackages,
        )
        for (pkg in ShortVideoApps.DEFAULTS) assertTrue(pkg, ShortVideoApps.isSupported(pkg))
        assertFalse(ShortVideoApps.isSupported("com.kylin.read"))
    }

    @Test fun builtInDefaultsCanBeUntickedAndTickedBack() {
        CarUiSettings.updateShortVideoPackage("com.phoenix.read", false)
        assertFalse("unticked built-in is no longer short-video", ShortVideoApps.isSupported("com.phoenix.read"))
        assertTrue("other defaults stay ticked", ShortVideoApps.isSupported("com.ss.android.ugc.aweme"))
        CarUiSettings.updateShortVideoPackage("com.phoenix.read", true)
        assertTrue(ShortVideoApps.isSupported("com.phoenix.read"))
    }

    @Test fun userAddedPackageJoinsTheListAndCanBeRemoved() {
        assertFalse(ShortVideoApps.isSupported("com.kylin.read"))
        CarUiSettings.updateShortVideoPackage("com.kylin.read", true)
        assertTrue(ShortVideoApps.isSupported("com.kylin.read"))
        assertTrue("com.kylin.read" in CarUiSettings.shortVideoPackages)
        assertEquals(6, CarUiSettings.shortVideoPackages.size)
        // User-added short-video app is excluded from the custom "projection apps" candidates;
        // an unrelated unticked app (com.example.reader) stays a normal candidate.
        assertEquals(listOf("com.example.reader"),
            ProjectionApps.eligiblePackages(listOf("com.kylin.read", "com.example.reader"), "com.example.oneplaymk5"))
        CarUiSettings.updateShortVideoPackage("com.kylin.read", false)
        assertFalse(ShortVideoApps.isSupported("com.kylin.read"))
        assertEquals(listOf("com.kylin.read", "com.example.reader"),
            ProjectionApps.eligiblePackages(listOf("com.kylin.read", "com.example.reader"), "com.example.oneplaymk5"))
    }

    @Test fun resetRestoresExactlyTheFiveDefaults() {
        CarUiSettings.updateShortVideoPackage("com.phoenix.read", false)
        CarUiSettings.updateShortVideoPackage("com.kylin.read", true)
        CarUiSettings.resetShortVideoPackages()
        assertEquals(ShortVideoApps.DEFAULTS.toSet(), CarUiSettings.shortVideoPackages)
        assertTrue(ShortVideoApps.isSupported("com.phoenix.read"))
        assertFalse(ShortVideoApps.isSupported("com.kylin.read"))
    }

    @Test fun blankPackagesAreIgnored() {
        CarUiSettings.updateShortVideoPackage("   ", true)
        CarUiSettings.updateShortVideoPackage("", false)
        assertEquals(ShortVideoApps.DEFAULTS.toSet(), CarUiSettings.shortVideoPackages)
    }

    @Test fun selectablePickerExcludesSelfCarlinkWeChatMapsAndMusic() {
        val own = "com.example.oneplaymk5"
        assertTrue(ShortVideoApps.isSelectable("com.kylin.read", own))
        assertTrue(ShortVideoApps.isSelectable("com.phoenix.read", own)) // built-ins are selectable (tickable)
        assertFalse(ShortVideoApps.isSelectable("", own))
        assertFalse(ShortVideoApps.isSelectable(own, own))
        assertFalse(ShortVideoApps.isSelectable("com.miui.carlink", own))
        assertFalse(ShortVideoApps.isSelectable(ProjectionApps.WECHAT_PACKAGE, own))
        assertFalse(ShortVideoApps.isSelectable("com.tencent.qqmusic", own))
        assertFalse(ShortVideoApps.isSelectable("com.autonavi.minimap", own))
        assertFalse(ShortVideoApps.isSelectable(MapProvider.AMAP.packageName, own, MapProvider.AMAP))
    }
}
