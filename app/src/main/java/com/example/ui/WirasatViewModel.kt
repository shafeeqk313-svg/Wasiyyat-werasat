package com.example.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.AppSettings
import com.example.data.LocalStorage
import com.example.data.SettingsManager
import com.example.domain.InheritanceCalculator
import com.example.model.AssetItem
import com.example.model.DebtItem
import com.example.model.EstateSummary
import com.example.model.HeirsInput
import com.example.model.HuqooqAllah
import com.example.model.InheritanceCalculation
import com.example.model.StandaloneDebtsData
import com.example.model.StandaloneWillData
import com.example.model.WillItem
import com.example.model.WirasatData
import com.example.pdf.PdfGenerator
import com.example.security.BiometricAuthHelper
import com.example.security.BiometricStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * ایپ کی اسکرینز:
 * ہوم اسکرین پر تین مکمل الگ مستقل ونڈوز کھلتی ہیں:
 * 1. DEBTS_WINDOW  (صرف قرض کے لین دین کا مستقل کھاتہ)
 * 2. WILL_WINDOW   (صرف وصیت کے احکام، رہنمائی اور اندراج)
 * 3. MIRATH_WINDOW (مکمل الگ تقسیمِ میراث: اثاثے + قرضے + ورثاء)
 */
enum class AppScreen {
    HOME,
    DEBTS_WINDOW,
    WILL_WINDOW,
    MIRATH_WINDOW,
    PDF_REPORT,
    SETTINGS
}

data class WirasatUiState(
    // Module 1: Independent Debts Ledger
    val standaloneDebts: StandaloneDebtsData = StandaloneDebtsData(),

    // Module 2: Independent Will Window
    val standaloneWill: StandaloneWillData = StandaloneWillData(),

    // Module 3: Independent Mirath (Inheritance) Window
    val data: WirasatData = WirasatData(),
    val summary: EstateSummary = WirasatData().computeSummary(),
    val calculation: InheritanceCalculation = InheritanceCalculator().calculate(HeirsInput(), 0.0),

    // Settings & Lock
    val settings: AppSettings = AppSettings(),
    val isLocked: Boolean = false,
    val biometricStatus: BiometricStatus = BiometricStatus.UNAVAILABLE,

    // Navigation & feedback
    val currentScreen: AppScreen = AppScreen.HOME,
    val generatedPdfFile: File? = null,
    val isGeneratingPdf: Boolean = false,
    val statusMessage: String? = null,
    val isError: Boolean = false
)

class WirasatViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = LocalStorage(application.applicationContext)
    private val settingsManager = SettingsManager(application.applicationContext)
    private val calculator = InheritanceCalculator()
    private val pdfGenerator = PdfGenerator(application.applicationContext)

    private val _uiState = MutableStateFlow(
        run {
            val initialSettings = settingsManager.loadSettings()
            val bioStatus = BiometricAuthHelper.checkStatus(application.applicationContext)
            WirasatUiState(
                settings = initialSettings,
                isLocked = initialSettings.lockEnabled,
                biometricStatus = bioStatus
            )
        }
    )
    val uiState: StateFlow<WirasatUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val (debts, will, mirath) = withContext(Dispatchers.IO) {
                Triple(
                    storage.loadStandaloneDebts(),
                    storage.loadStandaloneWill(),
                    storage.load()
                )
            }
            val summary = mirath.computeSummary()
            val calculation = calculator.calculate(mirath.heirsInput, summary.netDistributableEstatePkr)
            _uiState.update {
                it.copy(
                    standaloneDebts = debts,
                    standaloneWill = will,
                    data = mirath,
                    summary = summary,
                    calculation = calculation
                )
            }
        }
    }

    fun refreshBiometricStatus() {
        val status = BiometricAuthHelper.checkStatus(getApplication())
        _uiState.update { it.copy(biometricStatus = status) }
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update { it.copy(currentScreen = screen, statusMessage = null, isError = false) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(statusMessage = null, isError = false) }
    }

    fun showMessage(message: String, isError: Boolean = false) {
        _uiState.update { it.copy(statusMessage = message, isError = isError) }
    }

    // --- Language & App Lock ---
    fun setLanguage(language: AppLanguage) {
        settingsManager.setLanguage(language)
        _uiState.update { it.copy(settings = it.settings.copy(language = language)) }
    }

    fun setLockEnabled(enabled: Boolean): Boolean {
        val current = _uiState.value.settings
        if (enabled && !current.hasPassword && !current.biometricEnabled) return false
        settingsManager.setLockEnabled(enabled)
        _uiState.update {
            it.copy(
                settings = it.settings.copy(lockEnabled = enabled),
                isLocked = if (!enabled) false else it.isLocked
            )
        }
        return true
    }

    fun setPassword(newPassword: String, message: String) {
        viewModelScope.launch(Dispatchers.IO) {
            settingsManager.setPassword(newPassword)
            settingsManager.setLockEnabled(true)
            val updated = settingsManager.loadSettings()
            _uiState.update { it.copy(settings = updated, statusMessage = message, isError = false) }
        }
    }

    fun removePassword(message: String) {
        viewModelScope.launch(Dispatchers.IO) {
            settingsManager.clearPassword()
            if (!_uiState.value.settings.biometricEnabled) {
                settingsManager.setLockEnabled(false)
            }
            val updated = settingsManager.loadSettings()
            _uiState.update {
                it.copy(
                    settings = updated,
                    isLocked = if (!updated.lockEnabled) false else it.isLocked,
                    statusMessage = message,
                    isError = false
                )
            }
        }
    }

    fun verifyPassword(rawPassword: String): Boolean = settingsManager.verifyPassword(rawPassword)

    fun setBiometricEnabled(enabled: Boolean) {
        settingsManager.setBiometricEnabled(enabled)
        val hasPwd = _uiState.value.settings.hasPassword
        val lockOn = if (enabled) true else hasPwd && _uiState.value.settings.lockEnabled
        settingsManager.setLockEnabled(lockOn)
        val updated = settingsManager.loadSettings()
        _uiState.update {
            it.copy(
                settings = updated,
                isLocked = if (!updated.lockEnabled) false else it.isLocked
            )
        }
    }

    fun lockNow() {
        if (_uiState.value.settings.lockEnabled) _uiState.update { it.copy(isLocked = true) }
    }

    fun onAppBackgrounded() {
        if (_uiState.value.settings.lockEnabled) _uiState.update { it.copy(isLocked = true) }
    }

    fun unlock() {
        _uiState.update { it.copy(isLocked = false) }
    }

    // =========================================================================
    // MODULE 1: مستقل قرض کھاتہ (میراث یا وصیت پر کوئی اثر نہیں)
    // =========================================================================
    fun upsertStandaloneDebt(item: DebtItem) {
        val current = _uiState.value.standaloneDebts
        val exists = current.debts.any { it.id == item.id }
        val updatedList = if (exists) {
            current.debts.map { if (it.id == item.id) item else it }
        } else {
            listOf(item) + current.debts
        }
        val updated = current.copy(debts = updatedList)
        _uiState.update { it.copy(standaloneDebts = updated) }
        viewModelScope.launch(Dispatchers.IO) { storage.saveStandaloneDebts(updated) }
    }

    fun deleteStandaloneDebt(id: String) {
        val updated = _uiState.value.standaloneDebts.let { cur ->
            cur.copy(debts = cur.debts.filterNot { it.id == id })
        }
        _uiState.update { it.copy(standaloneDebts = updated) }
        viewModelScope.launch(Dispatchers.IO) { storage.saveStandaloneDebts(updated) }
    }

    // =========================================================================
    // MODULE 2: مستقل وصیت ماڈیول (قرض کھاتہ یا میراث پر کوئی اثر نہیں)
    // =========================================================================
    fun updateStandaloneWillReferenceEstate(amount: Double) {
        val updated = _uiState.value.standaloneWill.copy(referenceEstatePkr = amount.coerceAtLeast(0.0))
        _uiState.update { it.copy(standaloneWill = updated) }
        viewModelScope.launch(Dispatchers.IO) { storage.saveStandaloneWill(updated) }
    }

    fun updateStandaloneWillNote(note: String) {
        val updated = _uiState.value.standaloneWill.copy(generalNote = note)
        _uiState.update { it.copy(standaloneWill = updated) }
        viewModelScope.launch(Dispatchers.IO) { storage.saveStandaloneWill(updated) }
    }

    fun upsertStandaloneWill(item: WillItem) {
        val current = _uiState.value.standaloneWill
        val exists = current.wills.any { it.id == item.id }
        val updatedList = if (exists) {
            current.wills.map { if (it.id == item.id) item else it }
        } else {
            listOf(item) + current.wills
        }
        val updated = current.copy(wills = updatedList)
        _uiState.update { it.copy(standaloneWill = updated) }
        viewModelScope.launch(Dispatchers.IO) { storage.saveStandaloneWill(updated) }
    }

    fun deleteStandaloneWill(id: String) {
        val updated = _uiState.value.standaloneWill.let { cur ->
            cur.copy(wills = cur.wills.filterNot { it.id == id })
        }
        _uiState.update { it.copy(standaloneWill = updated) }
        viewModelScope.launch(Dispatchers.IO) { storage.saveStandaloneWill(updated) }
    }

    // =========================================================================
    // MODULE 3: مستقل میراث / وراثت تقسیم (اس کے اپنے اثاثے، قرضے، تکفین اور ورثاء)
    // =========================================================================
    fun updateTestatorName(name: String) {
        applyMirathData(_uiState.value.data.copy(testatorName = name))
    }

    fun upsertAsset(item: AssetItem) {
        val current = _uiState.value.data
        val exists = current.assets.any { it.id == item.id }
        val updatedList = if (exists) {
            current.assets.map { if (it.id == item.id) item else it }
        } else {
            listOf(item) + current.assets
        }
        applyMirathData(current.copy(assets = updatedList))
    }

    fun deleteAsset(id: String) {
        val current = _uiState.value.data
        applyMirathData(current.copy(assets = current.assets.filterNot { it.id == id }))
    }

    fun updateBurialExpenses(amount: Double) {
        applyMirathData(_uiState.value.data.copy(burialExpensesPkr = amount.coerceAtLeast(0.0)))
    }

    fun updateHuqooqAllah(huqooq: HuqooqAllah) {
        applyMirathData(
            _uiState.value.data.copy(
                huqooqAllah = huqooq.copy(amountPkr = huqooq.amountPkr.coerceAtLeast(0.0))
            )
        )
    }

    fun upsertMirathDebt(item: DebtItem) {
        val current = _uiState.value.data
        val exists = current.debts.any { it.id == item.id }
        val updatedList = if (exists) {
            current.debts.map { if (it.id == item.id) item else it }
        } else {
            listOf(item) + current.debts
        }
        applyMirathData(current.copy(debts = updatedList))
    }

    fun deleteMirathDebt(id: String) {
        val current = _uiState.value.data
        applyMirathData(current.copy(debts = current.debts.filterNot { it.id == id }))
    }

    fun upsertMirathWill(item: WillItem) {
        val current = _uiState.value.data
        val exists = current.wills.any { it.id == item.id }
        val updatedList = if (exists) {
            current.wills.map { if (it.id == item.id) item else it }
        } else {
            listOf(item) + current.wills
        }
        applyMirathData(current.copy(wills = updatedList))
    }

    fun deleteMirathWill(id: String) {
        val current = _uiState.value.data
        applyMirathData(current.copy(wills = current.wills.filterNot { it.id == id }))
    }

    fun updateHeirsInput(heirsInput: HeirsInput) {
        applyMirathData(_uiState.value.data.copy(heirsInput = heirsInput))
    }

    fun generatePdf() {
        val state = _uiState.value
        if (state.isGeneratingPdf) return

        _uiState.update { it.copy(isGeneratingPdf = true, statusMessage = null, isError = false) }
        viewModelScope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    pdfGenerator.generateWillPdf(state.data, state.calculation)
                }
                val doneMsg = if (state.settings.language == AppLanguage.URDU) {
                    "PDF تقسیم نامہ کامیابی سے تیار ہو گیا ہے!"
                } else {
                    "PDF report generated successfully!"
                }
                _uiState.update {
                    it.copy(
                        generatedPdfFile = file,
                        isGeneratingPdf = false,
                        statusMessage = doneMsg,
                        isError = false
                    )
                }
            } catch (_: Exception) {
                val errMsg = if (state.settings.language == AppLanguage.URDU) {
                    "PDF تیار کرنے میں مسئلہ پیش آیا۔ دوبارہ کوشش کریں۔"
                } else {
                    "Could not generate PDF. Please try again."
                }
                _uiState.update {
                    it.copy(
                        isGeneratingPdf = false,
                        statusMessage = errMsg,
                        isError = true
                    )
                }
            }
        }
    }

    fun buildShareIntent(file: File): Intent = pdfGenerator.buildShareIntent(file)

    fun buildViewIntent(file: File): Intent = pdfGenerator.buildViewIntent(file)

    fun resetMirathData() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { storage.clearAll() }
            val msg = if (_uiState.value.settings.language == AppLanguage.URDU) {
                "میراث کا ریکارڈ صاف کر دیا گیا ہے۔"
            } else {
                "Inheritance records have been cleared."
            }
            _uiState.update { it.copy(generatedPdfFile = null) }
            applyMirathData(WirasatData(), persist = false)
            _uiState.update { it.copy(statusMessage = msg, isError = false) }
        }
    }

    private fun applyMirathData(newData: WirasatData, persist: Boolean = true) {
        val summary = newData.computeSummary()
        val calculation = calculator.calculate(newData.heirsInput, summary.netDistributableEstatePkr)
        _uiState.update {
            it.copy(
                data = newData,
                summary = summary,
                calculation = calculation
            )
        }
        if (persist) {
            viewModelScope.launch(Dispatchers.IO) { storage.save(newData) }
        }
    }
}
