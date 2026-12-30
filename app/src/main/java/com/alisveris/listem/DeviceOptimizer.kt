package com.alisveris.listem

import android.app.ActivityManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import java.util.Locale

enum class OemFamily {
    XIAOMI_HYPER_MIUI,
    HONOR_MAGIC_OS,
    SAMSUNG_ONE_UI,
    NOTHING_OS,
    GENERIC
}

data class DeviceProfile(
    val displayName: String,
    val oem: OemFamily,
    val isLowRamTier: Boolean,
    val autoStartLabel: String?,
    val optimizationHint: String
)

object DeviceOptimizer {

    fun isLowRamTier(context: Context): Boolean {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return false
        if (am.isLowRamDevice) return true
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        return memInfo.totalMem in 1L..4_600_000_000L
    }

    fun detect(context: Context): DeviceProfile {
        val mfg = Build.MANUFACTURER.lowercase(Locale.US)
        val brand = Build.BRAND.lowercase(Locale.US)
        val model = Build.MODEL.trim()
        val lowRam = isLowRamTier(context)

        val oem = when {
            "nothing" in mfg || "nothing" in brand || model.equals("A063", ignoreCase = true) -> OemFamily.NOTHING_OS
            "xiaomi" in mfg || "redmi" in mfg || "poco" in mfg || "xiaomi" in brand -> OemFamily.XIAOMI_HYPER_MIUI
            "honor" in mfg || "honor" in brand || "huawei" in mfg -> OemFamily.HONOR_MAGIC_OS
            "samsung" in mfg || "samsung" in brand -> OemFamily.SAMSUNG_ONE_UI
            else -> OemFamily.GENERIC
        }

        val niceName = when {
            model.equals("A063", ignoreCase = true) -> "Nothing Phone (1)"
            model.lowercase(Locale.US).startsWith(mfg) -> model
            else -> "${Build.MANUFACTURER.replaceFirstChar { it.uppercase(Locale.US) }} $model"
        }

        return when (oem) {
            OemFamily.NOTHING_OS -> DeviceProfile(
                displayName = niceName,
                oem = oem,
                isLowRamTier = lowRam,
                autoStartLabel = "Pil Kullanımı (Nothing OS)",
                optimizationHint = "Nothing OS için Uygulama Pil Kullanımı'nı 'Sınırsız' yapın; böylece 120 Hz akıcılıkla 7/24 aile bildirimleri gecikmeden gelir."
            )
            OemFamily.XIAOMI_HYPER_MIUI -> DeviceProfile(
                displayName = niceName,
                oem = oem,
                isLowRamTier = lowRam,
                autoStartLabel = "Otomatik Başlatma (HyperOS)",
                optimizationHint = "Xiaomi HyperOS için Otomatik Başlatma'yı açın ve Pil Tasarrufu'nu 'Kısıtlama Yok' seçin."
            )
            OemFamily.HONOR_MAGIC_OS -> DeviceProfile(
                displayName = niceName,
                oem = oem,
                isLowRamTier = lowRam,
                autoStartLabel = "Uygulama Başlatma (MagicOS)",
                optimizationHint = "Honor MagicOS için 'Uygulama Başlatma'dan otomatik yönetimi kapatıp Arka Planda Çalıştır'ı açık bırakın."
            )
            OemFamily.SAMSUNG_ONE_UI -> DeviceProfile(
                displayName = niceName,
                oem = oem,
                isLowRamTier = lowRam,
                autoStartLabel = "Pil Ayarı (One UI)",
                optimizationHint = "Samsung One UI için Pil seçeneğini 'Sınırsız' yapın; böylece Uyku Modu canlı bildirimleri durdurmaz."
            )
            OemFamily.GENERIC -> DeviceProfile(
                displayName = niceName,
                oem = oem,
                isLowRamTier = lowRam,
                autoStartLabel = null,
                optimizationHint = "7/24 bildirim için pil kısıtlamasını kaldırmanız yeterlidir."
            )
        }
    }

    /**
     * Opens the exact OEM background / battery screen for
     * Honor 600 (MagicOS), Galaxy S21 FE (One UI), Xiaomi 13T (HyperOS), and Nothing Phone (1) (Nothing OS).
     */
    fun openOemBackgroundSettings(context: Context): Boolean {
        val profile = detect(context)
        val candidates: List<Intent> = when (profile.oem) {
            OemFamily.XIAOMI_HYPER_MIUI -> listOf(
                Intent().setComponent(ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")),
                Intent().setComponent(ComponentName("com.miui.powerkeeper", "com.miui.powerkeeper.ui.HiddenAppsConfigActivity")).apply {
                    putExtra("package_name", context.packageName)
                    putExtra("package_label", "Alışveriş Listem")
                },
                Intent("miui.intent.action.OP_AUTO_START").addCategory(Intent.CATEGORY_DEFAULT)
            )
            OemFamily.HONOR_MAGIC_OS -> listOf(
                Intent().setComponent(ComponentName("com.hihonor.systemmanager", "com.hihonor.systemmanager.startupmgr.ui.StartupNormalAppListActivity")),
                Intent().setComponent(ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity")),
                Intent().setComponent(ComponentName("com.hihonor.systemmanager", "com.hihonor.systemmanager.optimize.process.ProtectActivity")),
                Intent().setComponent(ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectActivity"))
            )
            OemFamily.NOTHING_OS, OemFamily.SAMSUNG_ONE_UI, OemFamily.GENERIC -> listOf(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:${context.packageName}")
                }
            )
        }

        for (intent in candidates) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                return true
            } catch (_: Exception) {
            }
        }

        return try {
            val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallback)
            true
        } catch (_: Exception) {
            false
        }
    }
}
