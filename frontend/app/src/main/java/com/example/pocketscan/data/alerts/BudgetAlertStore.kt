import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

class BudgetAlertStore(context: Context) {

    private val dataStore = context.budgetDataStore

    companion object {
        val LAST_PERCENTAGE = intPreferencesKey("last_percentage")
        val LAST_MONTH = stringPreferencesKey("last_month")
    }

    suspend fun getLastPercentage(): Int =
        dataStore.data.first()[LAST_PERCENTAGE] ?: 0

    suspend fun savePercentage(value: Int) {
        dataStore.edit { prefs ->
            prefs[LAST_PERCENTAGE] = value
        }
    }

    suspend fun resetIfNewMonth(currentMonth: String) {
        dataStore.edit { prefs ->
            val savedMonth = prefs[LAST_MONTH]
            if (savedMonth != currentMonth) {
                prefs[LAST_MONTH] = currentMonth
                prefs[LAST_PERCENTAGE] = 0
            }
        }
    }
}


val Context.budgetDataStore by preferencesDataStore(
    name = "budget_alerts"
)