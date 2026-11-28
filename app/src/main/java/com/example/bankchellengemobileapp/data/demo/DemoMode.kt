
package com.example.bankchellengemobileapp.data.demo

import com.example.bankchellengemobileapp.BuildConfig

object DemoMode {
    val enabled: Boolean
        get() = BuildConfig.IS_DEMO
}
