package com.rsalanga.knowledgebase.fragment.mvvm.data

import com.rsalanga.knowledgebase.fragment.mvvm.domain.auth.AuthRepository
import com.rsalanga.knowledgebase.fragment.mvvm.domain.auth.SignUpError
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.DataError
import com.rsalanga.knowledgebase.fragment.mvvm.domain.orders.Order
import com.rsalanga.knowledgebase.fragment.mvvm.domain.orders.OrderTab
import com.rsalanga.knowledgebase.fragment.mvvm.domain.orders.OrdersRepository
import com.rsalanga.knowledgebase.fragment.mvvm.domain.report.ReportRepository
import com.rsalanga.knowledgebase.fragment.mvvm.domain.report.ReportRow
import com.rsalanga.knowledgebase.fragment.mvvm.domain.search.SearchRepository
import com.rsalanga.knowledgebase.fragment.mvvm.domain.settings.SettingsRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow

private const val NETWORK_DELAY_MS = 700L
private const val DEFAULT_VOLUME = 0.5f
private const val REVENUE_STEP = 125_000L

// FMVVM-A6: every repository in this file has an in-process source, so each one holds domain
// models directly. Compare data/task and data/profile, which have external schemas.

// ---- Orders (FMVVM-S6) ---------------------------------------------------------------------

class InMemoryOrdersRepository : OrdersRepository {
    private val active = listOf(Order(11, "Desk lamp", 3_900), Order(12, "Notebook", 450))
    private val past = listOf(Order(1, "Fountain pen", 2_400))

    override fun observeOrders(tab: OrderTab): Flow<List<Order>> = flow {
        delay(NETWORK_DELAY_MS)
        emit(if (tab == OrderTab.Active) active else past)
    }
}

// ---- Search (FMVVM-I4) ---------------------------------------------------------------------

/** Searching for "error" fails, to show the error phase (deliberate; do not fix). */
class InMemorySearchRepository : SearchRepository {
    private val fruits = listOf(
        "Apple", "Apricot", "Banana", "Blackberry", "Blueberry", "Cherry", "Grape", "Kiwi",
        "Lemon", "Lime", "Mango", "Melon", "Orange", "Papaya", "Peach", "Pear", "Plum"
    )

    override suspend fun search(query: String): AppResult<List<String>, DataError> {
        delay(NETWORK_DELAY_MS)
        return if (query.equals("error", ignoreCase = true)) {
            AppResult.Failure(DataError.Network)
        } else {
            AppResult.Success(fruits.filter { it.contains(query, ignoreCase = true) })
        }
    }
}

// ---- Auth (FMVVM-I1) -----------------------------------------------------------------------

/** "taken@example.com" is already registered (deliberate; do not fix). */
class InMemoryAuthRepository : AuthRepository {
    override suspend fun signUp(email: String, password: String): AppResult<Unit, SignUpError> {
        delay(NETWORK_DELAY_MS)
        return if (email.equals("taken@example.com", ignoreCase = true)) {
            AppResult.Failure(SignUpError.EmailTaken)
        } else {
            AppResult.Success(Unit)
        }
    }
}

// ---- Report (FMVVM-P8) ---------------------------------------------------------------------

class InMemoryReportRepository : ReportRepository {
    private val months = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    override suspend fun rows(): List<ReportRow> {
        delay(NETWORK_DELAY_MS)
        return months.mapIndexed { index, month -> ReportRow(month, (index + 1) * REVENUE_STEP) }
    }
}

// ---- Settings (FMVVM-I2) -------------------------------------------------------------------

class InMemorySettingsRepository : SettingsRepository {
    private val volume = MutableStateFlow(DEFAULT_VOLUME)

    override fun observeVolume(): Flow<Float> = volume.asStateFlow()

    override suspend fun setVolume(volume: Float) {
        this.volume.value = volume
    }
}
