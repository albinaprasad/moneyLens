package com.moneyManager.moneylens.ui.SaveScreen

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import com.moneyManager.moneylens.navigation.AppScreens
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneyManager.moneylens.database.Entity.Account
import com.moneyManager.moneylens.database.Entity.Category
import com.moneyManager.moneylens.ui.SaveScreen.repo.SaveScreenRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject


data class BottomSheetUiState(
    val categories: List<Category> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val selectedCategory: Category? = null,
    val selectedPaymentMode: Account? = null,

    val showCategorySheet: Boolean = false,
    val showAccountSheet: Boolean = false
)

@HiltViewModel
class SaveViewmodal @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val saveRepo: SaveScreenRepository
) : ViewModel() {

    private val route = savedStateHandle.toRoute<AppScreens.SaveScreen>()
    val transcript = route.transcript
    private val _uiState = MutableStateFlow(
        if (transcript.isBlank()) AddTransactionState() else voiceDraft(route.response)
    )
    val saving = MutableStateFlow(false)
    val saveError = MutableStateFlow(false)
    val uiState: StateFlow<AddTransactionState> = _uiState.asStateFlow()

    private val _bottomSheetUiState = MutableStateFlow(BottomSheetUiState())
    val bottomSheetUiState = _bottomSheetUiState.asStateFlow()

    init {
        viewModelScope.launch {
            saveRepo.initializeCategories()
            saveRepo.initializeAccounts()
        }
        viewModelScope.launch {
            getCategoriesToShow()
        }
        viewModelScope.launch {
            getAccountsToShow()
        }
    }

    fun openCategorySheet() {
        _bottomSheetUiState.update {
            it.copy(showCategorySheet = true)
        }
    }
    fun openAccountSheet() {
        _bottomSheetUiState.update {
            it.copy(showAccountSheet = true)
        }
    }

    fun closeCategorySheet() {
        _bottomSheetUiState.update {
            it.copy(showCategorySheet = false)
        }
    }

    fun closeAccountSheet() {
        _bottomSheetUiState.update {
            it.copy(showAccountSheet = false)
        }
    }
    suspend fun getCategoriesToShow() {
        combine(
            saveRepo.getCategories(),
            _uiState
        ) { allCategories, uiState ->
            allCategories.filter { it.type == uiState.type.name }
        }.collect { filteredCategories ->
            _bottomSheetUiState.update {
                it.copy(categories = filteredCategories, selectedCategory = filteredCategories.find { category ->
                    category.name == _uiState.value.category
                })
            }
        }
    }

    suspend fun getAccountsToShow(){
        saveRepo.getAccounts().collect { accounts ->
            _bottomSheetUiState.update {
                it.copy(accounts = accounts, selectedPaymentMode = accounts.find { account ->
                    account.name == _uiState.value.paymentMode
                })
            }
        }
    }
    fun getCategoryIcon(icon: String): ImageVector {
       return saveRepo.getCategoryIcon(icon)
    }
    fun getAccountIcon(icon: String): ImageVector {
       return saveRepo.getAccountIcon(icon)
    }
    fun onTypeSelected(type: TransactionType) {
        if (type == _uiState.value.type) return
        _uiState.update { it.copy(type = type, category = type.defaultCategory) }
        _bottomSheetUiState.update { it.copy(selectedCategory = null) }
    }

    fun onAmountChange(value: String) {
        // Allow only a plain, single-decimal numeric string.
        if (value.isEmpty() || value.matches(Regex("^\\d*\\.?\\d*$"))) {
            _uiState.update { it.copy(amount = value) }
        }
    }

    fun onCategorySelected(category: Category) {
        _uiState.update { it.copy(category = category.name) }
        _bottomSheetUiState.update { it.copy(selectedCategory = category) }
    }

    fun onPaymentModeSelected(mode: Account) {
        _uiState.update { it.copy(paymentMode = mode.name) }
        _bottomSheetUiState.update { it.copy(selectedPaymentMode = mode) }

    }

    fun onNoteChange(note: String) {
        _uiState.update { it.copy(note = note) }
    }

    fun onDateSelected(date: LocalDate) {
        _uiState.update { it.copy(date = date) }
    }

    fun onTimeSelected(time: LocalTime) {
        _uiState.update { it.copy(time = time) }
    }

    fun saveTransaction(onSuccess: () -> Unit) {
        val draft = _uiState.value
        if (!draft.validAmount || !saving.compareAndSet(false, true)) return
        saveError.value = false
        viewModelScope.launch {
            try {
                saveRepo.saveTransaction(draft)
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                saving.value = false
                saveError.value = true
                return@launch
            }
            onSuccess()
        }
    }

}
