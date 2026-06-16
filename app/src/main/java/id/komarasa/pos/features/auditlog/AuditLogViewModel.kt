package id.komarasa.pos.features.auditlog

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.komarasa.pos.data.database.AppDatabase
import id.komarasa.pos.data.model.AuditLog
import id.komarasa.pos.data.repository.PosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class AuditLogViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PosRepository

    val auditLogsFlow: StateFlow<List<AuditLog>>
    val filteredAuditLogs: StateFlow<List<AuditLog>>

    val filterEventType = MutableStateFlow("ALL")
    val filterStartDate = MutableStateFlow<Long?>(null)
    val filterEndDate = MutableStateFlow<Long?>(null)

    init {
        val database = AppDatabase.getDatabase(application)
        repository = PosRepository(
            database.productDao(),
            database.transactionDao(),
            database.storeSettingsDao(),
            database.userDao(),
            database.categoryDao(),
            database.auditLogDao()
        )

        auditLogsFlow = repository.allAuditLogs.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

        filteredAuditLogs = combine(
            repository.allAuditLogs,
            filterEventType,
            filterStartDate,
            filterEndDate
        ) { logs, eventType, startDate, endDate ->
            logs.filter { log ->
                val matchesEvent = eventType == "ALL" || log.eventType == eventType
                val matchesStart = startDate == null || log.timestamp >= startDate
                val matchesEnd = endDate == null || log.timestamp <= endDate
                matchesEvent && matchesStart && matchesEnd
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )
    }

    fun setFilterEventType(type: String) {
        filterEventType.value = type
    }

    fun setFilterDateRange(start: Long?, end: Long?) {
        filterStartDate.value = start
        filterEndDate.value = end
    }

    fun resetFilters() {
        filterEventType.value = "ALL"
        filterStartDate.value = null
        filterEndDate.value = null
    }
}
