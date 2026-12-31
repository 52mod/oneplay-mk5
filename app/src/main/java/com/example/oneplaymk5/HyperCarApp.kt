package com.example.oneplaymk5

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import com.example.oneplaymk5.yadea.YadeaProjectionService
import com.example.oneplaymk5.carui.CarUiSettings
import com.example.oneplaymk5.core.RustCoreBridge
import com.example.oneplaymk5.session.HyperCarRepo
import com.example.oneplaymk5.settings.SettingsStore

class HyperCarApp : Application() {

    private var channelLocales: LocaleList? = null

    override fun onCreate() {
        super.onCreate()
        com.example.oneplaymk5.shizuku.ShizukuTools.init(this)
        updateDeviceLanguage()
        com.example.oneplaymk5.iap2.Iap2PowerSource.init(this)
        com.example.oneplaymk5.iap2.Iap2CommunicationsSource.init(this)
        com.example.oneplaymk5.iap2.Iap2DeviceUuid.init(this)
        com.example.oneplaymk5.iap2.WifiIap2Bridge.init(this)
        com.example.oneplaymk5.iap2.Iap2MediaLibrary.init(this)
        SettingsStore.init(this)
        // 兼容已安装的临时排查版：恢复被禁用的组件，将旧停用状态迁移至自动连接开关。
        SettingsStore.migrateLegacyListeningMode(this)
        CarUiSettings.init(this)
        refreshNotificationChannels()
        // 会话总管：注入 ACL 唤醒 handler + Rust 回调监听（秒连链路的第一环）
        HyperCarRepo.init(this)
        HyperCarRepo.log("DEVICE-NAME: display=${com.example.oneplaymk5.bluetooth.LocalDeviceName.snapshot()}（会话开始时读取，不修改系统蓝牙名）")
        if (SettingsStore.autoConnect) HyperCarRepo.startAutomaticListening(this)
        com.example.oneplaymk5.carui.MusicNotificationListener.sync(this)
        // 触发 RustCoreBridge 类加载（loadLibrary + nativeInitLogger）。
        // 注意：这里绝不能再 setListener(null)——Repo 刚注册的监听会被清掉。
        RustCoreBridge.nativeIsRunning()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        updateDeviceLanguage()
        refreshNotificationChannels()
    }

    private fun updateDeviceLanguage() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            com.example.oneplaymk5.iap2.Iap2Messages.systemLanguage =
                getSystemService(android.app.LocaleManager::class.java).systemLocales[0]
        }
    }

    private fun refreshNotificationChannels() {
        val locales = resources.configuration.locales
        if (locales == channelLocales) return
        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(CHANNEL_LINK, getString(R.string.notification_channel_link),
            NotificationManager.IMPORTANCE_LOW).apply {
            description = getString(R.string.notification_channel_description)
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
        // A channel outlives the service that created it and remains visible in Android settings.
        manager.getNotificationChannel(YadeaProjectionService.CHANNEL)?.let { existing ->
            existing.name = getString(R.string.notification_yadea)
            manager.createNotificationChannel(existing)
        }
        channelLocales = locales
    }

    companion object {
        const val CHANNEL_LINK = "oneplay_mk5_link"
    }
}
