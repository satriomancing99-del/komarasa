package id.komarasa.pos.util

import android.database.sqlite.SQLiteException
import java.io.FileNotFoundException
import java.io.IOException
import java.lang.SecurityException
import java.lang.IllegalStateException
import java.lang.IllegalArgumentException

object ErrorMapper {
    fun toFriendlyMessage(throwable: Throwable?): String {
        if (throwable == null) return "Terjadi kesalahan yang tidak diketahui."
        
        val message = throwable.message ?: ""
        return when (throwable) {
            is FileNotFoundException -> "File tidak ditemukan atau tidak dapat diakses."
            is SQLiteException -> {
                if (message.contains("full", ignoreCase = true) || message.contains("disk", ignoreCase = true)) {
                    "Gagal menulis data. Penyimpanan database penuh."
                } else {
                    "Terjadi kesalahan internal pada database sistem."
                }
            }
            is IOException -> {
                if (message.contains("ENOSPC", ignoreCase = true) || message.contains("No space left", ignoreCase = true)) {
                    "Penyimpanan penuh. Silakan bersihkan ruang penyimpanan perangkat Anda."
                } else if (message.contains("timeout", ignoreCase = true) || message.contains("timed out", ignoreCase = true)) {
                    "Koneksi ke printer habis waktu (timeout). Silakan coba lagi."
                } else {
                    "Gagal memproses file atau transmisi data."
                }
            }
            is SecurityException -> {
                "Akses ditolak. Aplikasi membutuhkan izin (permission) yang belum diberikan."
            }
            is IllegalStateException -> {
                if (message.contains("tidak mencukupi") || message.contains("stock")) {
                    message
                } else {
                    "Operasi sistem gagal karena status terminal yang tidak valid."
                }
            }
            is IllegalArgumentException -> {
                if (message.isNotBlank()) message else "Format input atau data tidak valid."
            }
            else -> {
                if (message.contains("timeout", ignoreCase = true)) {
                    "Operasi habis waktu. Silakan coba kembali."
                } else {
                    "Terjadi kesalahan sistem. Silakan hubungi admin."
                }
            }
        }
    }
}
