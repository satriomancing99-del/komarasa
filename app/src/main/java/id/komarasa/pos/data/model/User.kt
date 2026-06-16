package id.komarasa.pos.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val role: String, // "ADMIN", "CASHIER"
    val passwordHash: String, // simplified for local login
    val salt: String,
    val isActive: Boolean = true
)
