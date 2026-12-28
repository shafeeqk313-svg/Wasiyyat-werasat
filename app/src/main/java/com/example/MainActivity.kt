package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppLanguage
import com.example.security.BiometricAuthHelper
import com.example.ui.AppScreen
import com.example.ui.WirasatViewModel
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LockScreen
import com.example.ui.screens.MirathWindowScreen
import com.example.ui.screens.PdfScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StandaloneDebtsScreen
import com.example.ui.screens.StandaloneWillScreen
import com.example.ui.theme.WirasatTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: WirasatViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.settings.lockEnabled) {
                if (uiState.settings.lockEnabled) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_STOP -> {
                            if (!isChangingConfigurations) {
                                viewModel.onAppBackgrounded()
                            }
                        }
                        Lifecycle.Event.ON_RESUME -> viewModel.refreshBiometricStatus()
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            WirasatTheme(
                language = uiState.settings.language,
                darkTheme = false
            ) {
                val s = LocalAppStrings.current
                if (uiState.isLocked) {
                    LockScreen(
                        hasPassword = uiState.settings.hasPassword,
                        biometricEnabled = uiState.settings.biometricEnabled,
                        biometricStatus = uiState.biometricStatus,
                        onVerifyPassword = viewModel::verifyPassword,
                        onRequestBiometric = { onError ->
                            BiometricAuthHelper.authenticate(
                                activity = this@MainActivity,
                                title = s.biometricPromptTitle,
                                subtitle = s.biometricPromptSubtitle,
                                negativeButtonText = s.biometricCancel,
                                onSuccess = viewModel::unlock,
                                onError = onError
                            )
                        },
                        onUnlocked = viewModel::unlock
                    )
                } else {
                    WirasatApp(
                        activity = this@MainActivity,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WirasatApp(
    activity: FragmentActivity,
    viewModel: WirasatViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val s = LocalAppStrings.current
    val isUrdu = s.language == AppLanguage.URDU
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearMessage()
    }

    val navigateBack: () -> Unit = {
        when (uiState.currentScreen) {
            AppScreen.PDF_REPORT -> viewModel.navigateTo(AppScreen.MIRATH_WINDOW)
            else -> viewModel.navigateTo(AppScreen.HOME)
        }
    }

    BackHandler(enabled = uiState.currentScreen != AppScreen.HOME) {
        navigateBack()
    }

    val topBarTitle = when (uiState.currentScreen) {
        AppScreen.HOME -> "" // ہوم اسکرین پر اوپر کوئی نام نہیں
        AppScreen.DEBTS_WINDOW -> if (isUrdu) "قرض" else "Debts"
        AppScreen.WILL_WINDOW -> if (isUrdu) "وصیت" else "Will (Wasiyyat)"
        AppScreen.MIRATH_WINDOW -> if (isUrdu) "تقسیم میراث" else "Inheritance Division"
        AppScreen.PDF_REPORT -> s.titlePdf
        AppScreen.SETTINGS -> s.titleSettings
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    if (topBarTitle.isNotEmpty()) {
                        Text(
                            text = topBarTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    if (uiState.currentScreen != AppScreen.HOME) {
                        IconButton(
                            onClick = navigateBack,
                            modifier = Modifier.testTag("btn_nav_back")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = s.back,
                                tint = Color.White
                            )
                        }
                    }
                },
                actions = {
                    // PDF export is scoped strictly to the Mirath window
                    if (uiState.currentScreen == AppScreen.MIRATH_WINDOW) {
                        IconButton(
                            onClick = { viewModel.navigateTo(AppScreen.PDF_REPORT) },
                            modifier = Modifier.testTag("topbar_btn_pdf")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PictureAsPdf,
                                contentDescription = s.titlePdf,
                                tint = Color(0xFFFFE590)
                            )
                        }
                    }
                    if (uiState.currentScreen != AppScreen.SETTINGS) {
                        IconButton(
                            onClick = { viewModel.navigateTo(AppScreen.SETTINGS) },
                            modifier = Modifier.testTag("topbar_btn_settings")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = s.navSettings,
                                tint = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Crossfade(
            targetState = uiState.currentScreen,
            label = "window_transition",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { screen ->
            when (screen) {
                AppScreen.HOME -> HomeScreen(
                    uiState = uiState,
                    onNavigate = viewModel::navigateTo
                )
                AppScreen.DEBTS_WINDOW -> StandaloneDebtsScreen(
                    debtsData = uiState.standaloneDebts,
                    onUpsertDebt = viewModel::upsertStandaloneDebt,
                    onDeleteDebt = viewModel::deleteStandaloneDebt
                )
                AppScreen.WILL_WINDOW -> StandaloneWillScreen(
                    willData = uiState.standaloneWill,
                    onUpdateReferenceEstate = viewModel::updateStandaloneWillReferenceEstate,
                    onUpdateGeneralNote = viewModel::updateStandaloneWillNote,
                    onUpsertWill = viewModel::upsertStandaloneWill,
                    onDeleteWill = viewModel::deleteStandaloneWill
                )
                AppScreen.MIRATH_WINDOW -> MirathWindowScreen(
                    uiState = uiState,
                    onUpsertAsset = viewModel::upsertAsset,
                    onDeleteAsset = viewModel::deleteAsset,
                    onUpdateBurial = viewModel::updateBurialExpenses,
                    onUpdateHuqooqAllah = viewModel::updateHuqooqAllah,
                    onUpsertMirathDebt = viewModel::upsertMirathDebt,
                    onDeleteMirathDebt = viewModel::deleteMirathDebt,
                    onUpsertMirathWill = viewModel::upsertMirathWill,
                    onDeleteMirathWill = viewModel::deleteMirathWill,
                    onUpdateHeirs = viewModel::updateHeirsInput,
                    onOpenPdfReport = { viewModel.navigateTo(AppScreen.PDF_REPORT) }
                )
                AppScreen.PDF_REPORT -> PdfScreen(
                    uiState = uiState,
                    onUpdateTestatorName = viewModel::updateTestatorName,
                    onGeneratePdf = viewModel::generatePdf,
                    onBuildShareIntent = viewModel::buildShareIntent,
                    onBuildViewIntent = viewModel::buildViewIntent,
                    onResetAllData = viewModel::resetMirathData
                )
                AppScreen.SETTINGS -> SettingsScreen(
                    uiState = uiState,
                    onSelectLanguage = viewModel::setLanguage,
                    onSetLockEnabled = viewModel::setLockEnabled,
                    onSetPassword = viewModel::setPassword,
                    onRemovePassword = viewModel::removePassword,
                    onVerifyPassword = viewModel::verifyPassword,
                    onSetBiometricEnabled = viewModel::setBiometricEnabled,
                    onTestBiometricThenEnable = { onError ->
                        BiometricAuthHelper.authenticate(
                            activity = activity,
                            title = s.biometricPromptTitle,
                            subtitle = s.biometricPromptSubtitle,
                            negativeButtonText = s.biometricCancel,
                            onSuccess = { viewModel.setBiometricEnabled(true) },
                            onError = onError
                        )
                    },
                    onLockNow = viewModel::lockNow,
                    onShowMessage = viewModel::showMessage
                )
            }
        }
    }
}
