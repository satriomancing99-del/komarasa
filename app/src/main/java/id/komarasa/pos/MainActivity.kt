package id.komarasa.pos

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import id.komarasa.pos.features.KomaRasaApp
import id.komarasa.pos.features.auth.AuthViewModel
import id.komarasa.pos.features.pos.CartViewModel
import id.komarasa.pos.features.pos.CheckoutViewModel
import id.komarasa.pos.features.products.ProductViewModel
import id.komarasa.pos.features.transactions.TransactionViewModel
import id.komarasa.pos.features.settings.SettingsViewModel
import id.komarasa.pos.features.settings.BackupViewModel
import id.komarasa.pos.features.auditlog.AuditLogViewModel
import id.komarasa.pos.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  private val authViewModel: AuthViewModel by viewModels()
  private val cartViewModel: CartViewModel by viewModels()
  private val checkoutViewModel: CheckoutViewModel by viewModels()
  private val productViewModel: ProductViewModel by viewModels()
  private val transactionViewModel: TransactionViewModel by viewModels()
  private val settingsViewModel: SettingsViewModel by viewModels()
  private val backupViewModel: BackupViewModel by viewModels()
  private val auditLogViewModel: AuditLogViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Global diagnostics: Capture any uncaught exceptions to pinpoint any silent runtime crashes
    val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
    Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
      Log.e("FATAL_CRASH", "Uncaught exception on thread ${thread.name}", throwable)
      System.err.println("=== FATAL EXCEPTION DETECTED IN KOMARASA POS ===")
      System.err.println("Thread: ${thread.name}")
      throwable.printStackTrace(System.err)
      System.err.println("=================================================")
      
      // Delegate to standard system handler for graceful OS visual cleanup and to prevent unrecoverable InputDispatcher hangs
      defaultHandler?.uncaughtException(thread, throwable)
    }

    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        KomaRasaApp(
          authViewModel = authViewModel,
          cartViewModel = cartViewModel,
          checkoutViewModel = checkoutViewModel,
          productViewModel = productViewModel,
          transactionViewModel = transactionViewModel,
          settingsViewModel = settingsViewModel,
          backupViewModel = backupViewModel,
          auditLogViewModel = auditLogViewModel
        )
      }
    }
  }
}

