package com.felipeserver.nous.smoke

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import com.felipeserver.nous.designsystem.components.NousButton
import com.felipeserver.nous.designsystem.foundation.NousProductProfile
import com.felipeserver.nous.designsystem.foundation.NousProductTheme

class SmokeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NousProductTheme(NousProductProfile.Editorial, reduceTransparency = true) {
                NousButton({}) { Text("Remote package smoke") }
            }
        }
    }
}
