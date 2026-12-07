# UKPL_MoneyManager_Kelompok3

Proyek otomatisasi pengujian mobile Android menggunakan **Katalon Studio + Appium (`UiAutomator2`)** untuk modul pencatatan pengeluaran aplikasi **Money Manager Expense & Budget** (`com.realbyteapps.moneymanagerfree` v4.13.3 GF, Bahasa Indonesia).

## Struktur Proyek

- `UKPL_MoneyManager_Kelompok3.prj` — Project file Katalon Studio (`MOBILE`).
- `settings/internal/com.kms.katalon.core.mobile.android.properties` — Desired Capabilities standar (`noReset: true`, `autoGrantPermissions: true`, `appPackage: com.realbyteapps.moneymanagerfree`).
- `Profiles/default.glbl` — Global variables (`APP_PACKAGE`, `DEFAULT_TIMEOUT`, `EVIDENCE_DIR`, `VALID_PASSCODE`).
- `Keywords/moneymanager/MoneyManagerHelper.groovy` — Helper input nominal (termasuk fallback custom numeric keypad `Key_0`–`Key_9` + `Btn_Selesai`), normalisasi format Rupiah, passcode, dan penyimpanan screenshot ke `Evidence/`.
- `Object Repository/MoneyManager/` — Locator terpusat (`Common/`, `AUTO-01/`, `AUTO-02/`, `AUTO-03/`, `AUTO-04/`, `AUTO-05/`).
- `Data Files/Data_20_Transaksi_AUTO03.csv` & `.dat` — Dataset 20 transaksi untuk `AUTO-03` dengan total tepat `Rp443.000`.
- `Test Cases/` & `Scripts/` — Implementasi 5 skenario inti (`AUTO-01` s.d. `AUTO-05`).
- `Test Suites/TS_Regression_MoneyManager.ts` — Test Suite regresi lengkap.
- `Evidence/` — Output tangkapan layar dan log waktu respons (`AUTO-03_Response_Time_Log.csv`).

## Langkah Sebelum Eksekusi di Perangkat Fisik

1. **Instalasi Prasyarat** (jika belum terpasang di laptop):
   - Instal **Katalon Studio** (Free/Standard) dan buka folder proyek `UKPL_MoneyManager_Kelompok3`.
   - Instal Appium & driver Android:
     ```bash
     npm install -g appium
     appium driver install uiautomator2
     ```
   - Atur **Window > Katalon Studio Preferences > Katalon > Mobile > Appium Directory** ke `C:\Program Files\nodejs\node_modules\appium` (atau sesuaikan dengan hasil `npm root -g`, diikuti `\appium`).
2. **Koneksi Perangkat Android (Samsung Galaxy A55 5G)**:
   - Aktifkan **USB Debugging** dan hubungkan via kabel USB.
   - Verifikasi dengan `adb devices` hingga status `device`.
3. **Verifikasi Locator via Mobile Spy**:
   - Karena `com.realbyteapps.moneymanagerfree` adalah aplikasi *closed-source*, jalankan **Spy Mobile > Android Devices** pada perangkat uji untuk memverifikasi `resource-id` / `xpath` di `Object Repository/MoneyManager/` (terutama `Btn_Add_Floating`, `Input_Nominal`, `Lbl_Total_Daily_Expense`, `Input_Note`, dan `Screen_Passcode_Lock`).
4. **Prasyarat Data per Skenario**:
   - `AUTO-01`: Kosongkan daftar transaksi pada tanggal uji. Menghasilkan total `25.000`.
   - `AUTO-02`: Jalankan setelah `AUTO-01` (membutuhkan transaksi Makanan Rp15.000 & Transportasi Rp10.000).
   - `AUTO-03`: Kosongkan daftar transaksi sebelum menjalankan loop 20 transaksi (`Data_20_Transaksi_AUTO03.csv`, total `443.000`).
   - `AUTO-04`: Menguji N-01 (kosong), N-02 (`0`), dan N-03 (`"abc"`). N-01 dan N-02 diharapkan `FAIL` pada v4.13.3 GF untuk mereproduksi defect `DEF-01` dan `DEF-02`.
   - `AUTO-05`: Aktifkan Passcode (`1234`) pada pengaturan Money Manager sebelum menjalankan tes.
