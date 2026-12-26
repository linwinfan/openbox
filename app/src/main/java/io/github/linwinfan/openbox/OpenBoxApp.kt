package io.github.linwinfan.openbox

import android.app.Application
import com.google.android.gms.ads.MobileAds

class OpenBoxApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // 初始化 Google Mobile Ads SDK（文档建议在 Application.onCreate 调用）
        MobileAds.initialize(this) {}
    }
}
