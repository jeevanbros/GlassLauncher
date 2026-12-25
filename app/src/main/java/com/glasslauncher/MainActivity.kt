package com.glasslauncher

import android.Manifest
import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.glasslauncher.ui.LauncherRoot
import com.glasslauncher.ui.LauncherViewModel
import com.glasslauncher.ui.security.BiometricHelper
import com.glasslauncher.ui.theme.GlassLauncherTheme

class MainActivity : FragmentActivity() {

    private val viewModel: LauncherViewModel by viewModels()
    private var promptedDefaultHome = false

    private val roleHomeLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        val rm = getSystemService(RoleManager::class.java)
        if (rm?.isRoleHeld(RoleManager.ROLE_HOME) == true) {
            viewModel.showToast("Glass Launcher is now your default Home app")
        }
    }

    private val contactsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onContactsPermissionResult(granted)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureWindowBlur()

        viewModel.onContactsPermissionResult(
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_CONTACTS
            ) == PackageManager.PERMISSION_GRANTED
        )

        setContent {
            GlassLauncherTheme {
                LauncherRoot(
                    viewModel = viewModel,
                    onRequestContactsPermission = {
                        contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                    },
                    onRequestBiometricUnlock = { onUnlocked ->
                        BiometricHelper.authenticate(
                            activity = this,
                            onSuccess = onUnlocked,
                            onError = { viewModel.showToast("Unlock cancelled") }
                        )
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshSystemStatus()
        viewModel.refreshApps()
        maybePromptDefaultHome()
    }

    private fun maybePromptDefaultHome() {
        if (promptedDefaultHome) return
        val rm = getSystemService(RoleManager::class.java) ?: return
        if (!rm.isRoleAvailable(RoleManager.ROLE_HOME) || rm.isRoleHeld(RoleManager.ROLE_HOME)) return
        promptedDefaultHome = true
        runCatching {
            roleHomeLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_HOME))
        }.onFailure {
            runCatching {
                startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            viewModel.returnToHome()
        }
    }

    private fun configureWindowBlur() {
        window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
        if (windowManager.isCrossWindowBlurEnabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            window.attributes = window.attributes.apply {
                blurBehindRadius = 0
            }
        }
    }
}
