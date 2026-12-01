# hardware-pos

Android app. Kotlin + Jetpack Compose. Offline-first POS and inventory for a hardware store.

## State
- ProductScreen: add a product (name, buying price, selling price, in-stock quantity), list products, search products by name (case-insensitive filter), delete a product, adjust stock by 1 with - and + buttons (never below 0), stock of 5 or less shows red LOW (0 shows OUT) and the top line counts low items (LOW_STOCK_LIMIT constant in ProductScreen.kt), Edit button (dialog) changes name and price (past sales keep their price), Sell button (quantity dialog, cannot exceed stock) lowers stock and records a sale in sales.json (Sale, SaleStore); the screen shows sales count and total. SalesScreen: sales history, newest first, read from sales.json; each sale has a Void button (confirm dialog) that removes it and adds the quantity back to the product stock if that product id still exists. MainActivity has a ScrollableTabRow (Products | Sales | Expenses | Summary | Settings) switching between screens, and shows LockScreen instead when a PIN is set and the app has not been unlocked. SettingsScreen: set, change or remove a 4-8 digit PIN, and a Lock now button, plus a Seller name field (SellerStore, saved on the phone) that is recorded as Sale.soldBy on each new sale and shown in the Sales list; backup and restore include soldBy. PinStore keeps only a salted SHA-256 hash in SharedPreferences. LockState (in LockScreen.kt) keeps the unlocked flag in process memory, so the app locks again on every fresh start. A forgotten PIN can only be cleared by clearing app data (use Share backup first). ExpensesScreen: add an expense (description, amount), saved in expenses.json (Expense.kt holds Expense and ExpenseStore), listed newest first with total spent, each with a Delete button. SummaryScreen (fourth tab): today and all-time sales, gross profit (selling minus buying price, using the buying price saved on each sale in Sale.unitCostCents; older sales without one are left out and counted in a note), expenses and net, computed from sales.json and expenses.json. A Share backup button there builds one JSON text of products, sales and expenses (Backup.kt, buildBackupText) and opens the Android share sheet. A Restore backup button opens a dialog to paste the backup text; Restore.kt (restoreBackupText) validates all of it first, then replaces products.json, sales.json and expenses.json.
- Persistence: JSON file products.json in app internal storage (ProductStore). No database yet.
- Money is stored as integer cents (Product.priceCents = selling price, Product.costCents = buying price, 0 means not set; each item shows Buy and Margin % of the selling price; backup and restore include costCents); parsePriceCents / formatCents in Product.kt. Money.kt: formatMoney adds the "KSh " prefix (CURRENCY_LABEL) and is used for all displayed amounts; plain formatCents is kept only for the edit-price box.
- Files: MainActivity.kt, Product.kt, ProductStore.kt, Sale.kt, SaleStore.kt, ProductScreen.kt, SalesScreen.kt, Expense.kt, ExpensesScreen.kt, SummaryScreen.kt, Backup.kt, Restore.kt, Money.kt, PinStore.kt, LockScreen.kt, SettingsScreen.kt, SellerStore.kt (package com.store.pos).

## Versions (locked)
- Gradle 8.9 (wrapper generates on first open)
- AGP 8.7.2
- Kotlin 2.0.21
- Compose BOM 2024.10.01
- compileSdk 34, minSdk 26, targetSdk 34
- Package: com.store.pos

## How to build
1. Open this folder in Android Studio
2. First open auto-generates the Gradle wrapper (gradlew, gradlew.bat, gradle-wrapper.jar)
3. Run on emulator or device

## Next steps for the next AI
Planned, not built: edit product / adjust stock, sales cart with stock deduction, sales history, expenses and finance summary, Room migration if the JSON file gets slow, tests. Ask the user which one is next, then build it incrementally.

## Rules for the next AI
- Use the version catalog at gradle/libs.versions.toml for all pins. Do not inline versions.
- Environment: Windows 11, PowerShell 5.1. Output pure ASCII only (no em-dashes, smart quotes). Any non-ASCII breaks PS 5.1 parsing.
- Output ONE PowerShell block per turn. Nothing else.
- User saves the zip after each turn. Do not assume prior context beyond what is in this folder.


















