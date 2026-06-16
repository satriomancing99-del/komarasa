package id.komarasa.pos.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audit_logs")
data class AuditLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val userId: Int?,
    val username: String?,
    val role: String?,
    val eventType: String,
    val description: String,
    val dataBefore: String? = null,
    val dataAfter: String? = null
)
