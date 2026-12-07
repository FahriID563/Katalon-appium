import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling
import internal.GlobalVariable as GlobalVariable
import moneymanager.MoneyManagerHelper

/**
 * AUTO-01: Automated Add & Verify Total Expense (PIC: Fahri)
 * Prasyarat: Daftar transaksi pada tanggal uji dalam kondisi kosong.
 * Referensi: FR-01 (FS-03, FS-04, FS-05 | UAT-02, UAT-03)
 */

int timeout = (GlobalVariable.DEFAULT_TIMEOUT ?: 10) as int
String appPkg = GlobalVariable.APP_PACKAGE ?: 'com.realbyteapps.moneymanagerfree'

MoneyManagerHelper.ensureEvidenceDir('Evidence')

// 1. Buka aplikasi Money Manager yang sudah terpasang (noReset = true)
Mobile.startExistingApplication(appPkg)

// --- A-01: Tambah Transaksi 1 (Makanan - Rp15.000) ---
Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Btn_Add_Floating'), timeout)
Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Tab_Pengeluaran'), timeout)
MoneyManagerHelper.inputNominal('15000', timeout)
if (!Mobile.verifyElementExist(findTestObject('Object Repository/MoneyManager/AUTO-01/Field_Category_Makanan'), 2, FailureHandling.OPTIONAL)) {
	Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Field_Category_Box'), timeout)
}
Mobile.tap(findTestObject('Object Repository/MoneyManager/AUTO-01/Field_Category_Makanan'), timeout)
if (!Mobile.verifyElementExist(findTestObject('Object Repository/MoneyManager/Common/Field_Asset_Tunai'), 2, FailureHandling.OPTIONAL)) {
	Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Field_Asset_Box'), timeout)
}
Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Field_Asset_Tunai'), timeout)
Mobile.hideKeyboard(FailureHandling.OPTIONAL)
if (!Mobile.verifyElementExist(findTestObject('Object Repository/MoneyManager/Common/Btn_Save'), 2, FailureHandling.OPTIONAL)) {
	Mobile.scrollToText('Menyimpan', FailureHandling.OPTIONAL)
}
Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Btn_Save'), timeout)

// --- A-02: Tambah Transaksi 2 (Transportasi - Rp10.000) ---
Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Btn_Add_Floating'), timeout)
Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Tab_Pengeluaran'), timeout)
MoneyManagerHelper.inputNominal('10000', timeout)
if (!Mobile.verifyElementExist(findTestObject('Object Repository/MoneyManager/AUTO-01/Field_Category_Transportasi'), 2, FailureHandling.OPTIONAL)) {
	Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Field_Category_Box'), timeout)
}
Mobile.tap(findTestObject('Object Repository/MoneyManager/AUTO-01/Field_Category_Transportasi'), timeout)
if (!Mobile.verifyElementExist(findTestObject('Object Repository/MoneyManager/Common/Field_Asset_Tunai'), 2, FailureHandling.OPTIONAL)) {
	Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Field_Asset_Box'), timeout)
}
Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Field_Asset_Tunai'), timeout)
Mobile.hideKeyboard(FailureHandling.OPTIONAL)
if (!Mobile.verifyElementExist(findTestObject('Object Repository/MoneyManager/Common/Btn_Save'), 2, FailureHandling.OPTIONAL)) {
	Mobile.scrollToText('Menyimpan', FailureHandling.OPTIONAL)
}
Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Btn_Save'), timeout)

// --- A-03: Verifikasi Total Pengeluaran Harian (Ekspektasi: 25.000) ---
Mobile.waitForElementPresent(findTestObject('Object Repository/MoneyManager/AUTO-01/Lbl_Total_Daily_Expense'), timeout)
String totalText = Mobile.getText(findTestObject('Object Repository/MoneyManager/AUTO-01/Lbl_Total_Daily_Expense'), timeout)

// Simpan bukti screenshot otomatis
MoneyManagerHelper.captureEvidence('AUTO-01_Total_Pengeluaran_Harian.png')

// Assertion menggunakan regex agar fleksibel terhadap format "25.000,00" atau "Rp 25.000"
Mobile.verifyMatch(totalText, '.*25\\.000.*', true)

Mobile.closeApplication()
