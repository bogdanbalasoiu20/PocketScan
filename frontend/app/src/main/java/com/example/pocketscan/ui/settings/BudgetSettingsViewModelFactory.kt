package com.example.pocketscan.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.pocketscan.data.budget.BudgetRepositoryImpl
import com.example.pocketscan.storage.db.DatabaseProvider
import com.example.pocketscan.storage.repository.BudgetRepository

class BudgetSettingsViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val db = DatabaseProvider.get(context)

        val repository: BudgetRepository =
            BudgetRepositoryImpl(db.budgetDao())

        return BudgetSettingsViewModel(repository) as T
    }
}
