# KomaRasa POS (Point of Sale)

KomaRasa POS is a premium, modern, offline-first Android Point of Sale (POS) application designed specifically for cafes, coffee shops, and small eateries. Built with Jetpack Compose and following clean architecture principles, it offers a warm, intuitive cafe-themed interface, robust product management, secure staff access controls, sales tracking, and comprehensive PDF/CSV report generation.

---

## Key Features

- **Employee Access Controls**: Secure login screen using a custom tactile PIN pad. Supports different roles (ADMIN and CASHIER) with permission boundaries.
- **Product & Category Management**: Simple CRUD operations for managing cafe menus, prices, stocks, and warning thresholds for low-stock items.
- **Seamless Checkout**: Real-time cart calculations, including tax rate adjustments, item-level notes, cash validation, and instant change calculation.
- **Detailed History & Reprints**: A complete transaction log allowing cashiers to view details or reprint receipts with an ESC/POS printer simulator layout.
- **Database Backup & CSV Export**: Secure SQLite database exports and CSV report generation for products, transactions, and daily/monthly sales metrics.
- **Local Audit Log**: An administrative audit logging system that tracks system events (logins, product CRUDs, settings updates, backups) with advanced search and category filters.

---

## Technical Stack & Architecture

- **UI Framework**: 100% Kotlin & Jetpack Compose
- **Design System**: Warm Cafe / Coffee palette (Espresso Brown, Caramel, Sand, and Emerald Green accents)
- **Database**: SQLite via Room Persistence Library
- **State Management**: Kotlin Flow and StateFlow combined with modular ViewModels
- **Architecture Style**: Clean Architecture & MVVM (Model-View-ViewModel) with strict class limits (all code files strictly under 200 lines to ensure maintainability and separation of concerns)
- **Unit Testing**: Robolectric testing suite verifying checkout transaction atomicity, audit logging flows, and database helper validations.

---

## Getting Started

### Prerequisites

- **Android Studio** (Ladybug or newer recommended)
- **Android SDK** (API Level 26 or higher)
- **Gradle** 8.x

### Running the App Locally

1. **Clone the Repository**:
   ```bash
   git clone <repository-url>
   cd komarasa
   ```

2. **Open in Android Studio**:
   - Launch Android Studio, select **Open**, and pick the root directory of this project.
   - Allow Gradle to sync and download all dependencies automatically.

3. **Deploy to Device/Emulator**:
   - Connect an Android device (via USB Debugging) or start a Virtual Device (AVD).
   - Press **Run** (Green play button) in Android Studio to build and install the application.

---

## Running Automated Tests

We use Robolectric for offline local unit tests. To execute the test suite, run:

```bash
./gradlew test
```

This will run all test classes:
- `CheckoutTransactionTest` / `CheckoutTransactionValidationTest` (tests checkout calculations, stock deduction, and database rollback consistency)
- `AuditLogDbTest` / `AuditLogAuthViewModelTest` / `AuditLogOperationsViewModelTest` (tests login/logout audits, admin modifications, and search filters)
- `BackupRestoreTest` (tests cashier permissions and database validation checks)
- `ErrorHandlingTest` (tests UI error translations and storage exception shielding)
