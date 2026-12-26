package io.github.linwinfan.openbox

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import io.github.linwinfan.openbox.ui.MainScreen
import io.github.linwinfan.openbox.ui.MainViewModel
import io.github.linwinfan.openbox.ui.theme.OpenBoxTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestConsent()
        enableEdgeToEdge()
        setContent {
            OpenBoxTheme {
                MainScreen(viewModel = viewModel)
            }
        }
    }

    /** AdMob UMP 同意管理：面向 EEA 等地区在加载广告前收集用户同意 */
    private fun requestConsent() {
        val params = ConsentRequestParameters.Builder().build()
        val consentInformation = UserMessagingPlatform.getConsentInformation(this)
        consentInformation.requestConsentInfoUpdate(
            this,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(this) { _ ->
                    // 表单关闭后 SDK 按同意状态决定是否请求广告（地区/配置不适用时静默跳过）
                }
            },
            { _ -> },
        )
    }
}
