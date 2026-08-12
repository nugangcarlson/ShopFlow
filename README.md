# ShopFlow — Sell Faster. Know Your Stock. Run Your Shop Better.

ShopFlow is an offline-first mobile point-of-sale (POS), stock management, credit tracking, and sales analytics application designed specifically for small retail shops, provision stores, mini supermarkets, and kiosks in emerging markets (such as Nigeria and Cameroon).

---

## 1. What ShopFlow Is
ShopFlow turns any Android phone into a high-speed, easy-to-use retail management station. It allows shop owners to quickly scan/search products, manage inventory, calculate change accurately, track credit/debt purchases by customers, process returns/reversals safely, and view real-time daily profit reports — all without needing an active internet connection.

---

## 2. Problem Solved
Small shop owners traditionally rely on paper notebooks, calculators, or memory to manage sales and stock. This leads to:
* Forgotten sales and missing revenue
* Manual calculation mistakes when giving change
* Lack of real-time visibility into stock levels
* Uncollected customer credit/debts
* Difficulty finding past receipts or making returns
* Wasted time calculating daily profit manually

ShopFlow replaces paper records with a digital workflow that is **faster than writing in a notebook**.

---

## 3. Core MVP Features
* **Store Setup & Onboarding**: Configure store name, business type, and primary currency (NGN ₦, XAF FCFA, USD $, etc.).
* **Fast Product Management**: Add products with cost price, selling price, stock quantity, low-stock threshold, and unit type.
* **High-Speed Sales Flow**: Search or filter products by category, tap to add to cart, validate stock availability, and complete sales in seconds.
* **Flexible Payments**: Cash payment with instant change calculation or Credit payment with customer debt recording.
* **Instant 1-Tap Next Customer Flow**: Immediately reset cart and serve the next customer without extra navigation clicks.
* **Sales History & Returns**: Filter transactions by Today, Yesterday, This Week, or All Time. Reversals/returns automatically restore product stock (+qty) and update sale status while preserving audit history.
* **Debt & Credit Tracking**: Track customer balances, record payments, and automatically update status to Paid when balance reaches 0.
* **Business Reports**: Daily, weekly, and monthly reports showing total sales revenue, transaction count, estimated gross profit, cash vs. credit breakdown, items sold count, and low-stock alerts.
* **Offline-First Storage**: Powered by SQLite & Room Database so every core function operates without internet.
* **Feedback & Settings**: Collect user feedback offline for future sync.

---

## 4. Technology Stack
* **Language**: Kotlin
* **UI Framework**: Jetpack Compose with Material Design 3 (M3)
* **Architecture**: MVVM (Model-View-ViewModel) with Repository Pattern
* **Local Database**: Room Persistence Library (SQLite) with KSP
* **Asynchronous Flow**: Kotlin Coroutines & StateFlow
* **Navigation**: Navigation Compose
* **Testing**: JUnit 4 local unit testing

---

## 5. Project Structure
```text
app/src/main/java/com/example/
├── data/
│   ├── db/
│   │   ├── AppDatabase.kt          # Room database definition & singleton
│   │   └── Daos.kt                 # DAOs for Stores, Products, Sales, Debts, etc.
│   ├── model/
│   │   └── Entities.kt             # Room Entities (Store, Product, Sale, Debt, etc.)
│   └── repository/
│       └── ShopRepository.kt       # Repository managing atomic SQLite transactions
├── ui/
│   ├── navigation/
│   │   └── AppNavigation.kt        # Bottom Bar & Screen routing
│   ├── screens/
│   │   ├── DashboardScreen.kt      # Home overview, hero + New Sale CTA, low stock alert
│   │   ├── DebtsScreen.kt          # Outstanding credit & payment recording
│   │   ├── NewSaleScreen.kt        # Fast product search, cart, and quantity validation
│   │   ├── OnboardingScreen.kt     # First-run store configuration
│   │   ├── PaymentScreen.kt        # Cash/Credit payment & change calculation
│   │   ├── ProductsScreen.kt       # Inventory management, add/edit/add stock
│   │   ├── ReportsScreen.kt        # Financial reports & estimated gross profit
│   │   ├── SaleSuccessScreen.kt    # Instant confirmation & 1-tap next customer restart
│   │   ├── SalesHistoryScreen.kt   # History timeline & return/reversal flow
│   │   └── SettingsScreen.kt       # Store settings & offline feedback submission
│   ├── theme/
│   │   ├── Color.kt
│   │   ├── Theme.kt
│   │   └── Type.kt
│   └── viewmodel/
│       └── ShopViewModel.kt        # UI StateFlow & business logic provider
└── MainActivity.kt                 # App entry point
```

---

## 6. Database Structure
SQLite entities in Room:
* `stores`: `id`, `name`, `businessType`, `currency`, `createdAt`, `updatedAt`
* `products`: `id`, `storeId`, `name`, `category`, `buyPrice`, `sellPrice`, `stockQuantity`, `lowStockThreshold`, `unit`, `isActive`, `createdAt`, `updatedAt`
* `sales`: `id`, `storeId`, `totalAmount`, `amountPaid`, `changeAmount`, `paymentType`, `status`, `createdAt`, `businessDate`
* `sale_items`: `id`, `saleId`, `productId`, `productNameSnapshot`, `quantity`, `unitPrice`, `costPrice`, `subtotal`
* `customers`: `id`, `storeId`, `name`, `phone`, `createdAt`
* `debts`: `id`, `customerId`, `saleId`, `originalAmount`, `amountPaid`, `balance`, `status`, `createdAt`, `updatedAt`
* `payments`: `id`, `debtId`, `amount`, `createdAt`
* `returns`: `id`, `saleId`, `productId`, `quantity`, `amount`, `reason`, `createdAt`
* `stock_movements`: `id`, `productId`, `movementType`, `quantity`, `previousQuantity`, `newQuantity`, `referenceId`, `createdAt`
* `feedback`: `id`, `type`, `message`, `syncStatus`, `createdAt`

---

## 7. How to Install
1. Open project in Android Studio (Ladybug or newer).
2. Ensure JDK 11 or higher is selected.
3. Sync Gradle dependencies.

---

## 8. How to Run
1. Select an Android device or Emulator running Android 7.0 (API level 24) or higher.
2. Click **Run 'app'** (`Shift + F10`).

---

## 9. How to Test
Run unit tests via command line or Android Studio:
```bash
./gradlew :app:testDebugUnitTest
```

---

## 10. How Offline Mode Works
All core shop operations read and write directly to the local SQLite database via Room. No network connection is required to make sales, view stock, record debt, or view reports. If the application is closed or the device reboots, all transactions remain stored locally on disk.

---

## 11. How Analytics Works
User actions (such as product creation, sales completed, returns, debt payments) trigger local event handlers. When an internet connection becomes available in the future, pending feedback and queued analytics events are synced in the background without blocking sales operations.

---

## 12. Future Premium Architecture
For future iterations beyond MVP v1, the architecture is designed to support:
* Multi-device synchronization across multiple cashiers/counters
* Cloud database backup and restore
* Barcode & QR code camera scanning
* Bluetooth receipt printing
* Multi-branch store management

---

## 13. Known Limitations (MVP Scope)
* **Local Single-Device Data**: In MVP v1, data resides strictly on the local device.
* **No Barcode Camera Scanner**: Fast search by typing or tapping is used in MVP v1.
* **Single Cashier Mode**: Single shop owner/worker per device.
