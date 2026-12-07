import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling
import internal.GlobalVariable as GlobalVariable
import moneymanager.MoneyManagerHelper

/**
 * AUTO-02: Automated Edit & Delete Transaction (PIC: Rani)
 * Prasyarat: Transaksi dari AUTO-01 (Makanan Rp15.000 & Transportasi Rp10.000) sudah ada di daftar harian.
 * Referensi: FR-02 (FS-06, FS-07 | UAT-05, UAT-06)
 */

int timeout = (GlobalVariable.DEFAULT_TIMEOUT ?: 10) as int
String appPkg = GlobalVariable.APP_PACKAGE ?: 'com.realbyteapps.moneymanagerfree'

MoneyManagerHelper.ensureEvidenceDir('Evidence')
Mobile.startExistingApplication(appPkg)

// --- 1. Edit transaksi Makanan (Rp15.000 -> Rp20.000) ---
Mobile.waitForElementPresent(findTestObject('Object Repository/MoneyManager/AUTO-02/Item_Transaksi_Makanan'), timeout)
Mobile.tap(findTestObject('Object Repository/MoneyManager/AUTO-02/Item_Transaksi_Makanan'), timeout)

MoneyManagerHelper.inputNominal('20000', timeout)
Mobile.hideKeyboard(FailureHandling.OPTIONAL)
if (!Mobile.verifyElementExist(findTestObject('Object Repository/MoneyManager/Common/Btn_Save'), 2, FailureHandling.OPTIONAL)) {
	Mobile.scrollToText('Menyimpan', FailureHandling.OPTIONAL)
}
Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Btn_Save'), timeout)

// Verifikasi total harian setelah edit terbaca 30.000
Mobile.waitForElementPresent(findTestObject('Object Repository/MoneyManager/AUTO-01/Lbl_Total_Daily_Expense'), timeout)
String totalAfterEdit = Mobile.getText(findTestObject('Object Repository/MoneyManager/AUTO-01/Lbl_Total_Daily_Expense'), timeout)
MoneyManagerHelper.captureEvidence('AUTO-02_After_Edit_30000.png')
Mobile.verifyMatch(totalAfterEdit, '.*30\\.000.*', true)

// --- 2. Hapus transaksi Transportasi (Rp10.000) ---
Mobile.waitForElementPresent(findTestObject('Object Repository/MoneyManager/AUTO-02/Item_Transaksi_Transportasi'), timeout)
Mobile.tap(findTestObject('Object Repository/MoneyManager/AUTO-02/Item_Transaksi_Transportasi'), timeout)

Mobile.hideKeyboard(FailureHandling.OPTIONAL)
if (!Mobile.verifyElementExist(findTestObject('Object Repository/MoneyManager/AUTO-02/Btn_Delete_Transaction'), 2, FailureHandling.OPTIONAL)) {
	Mobile.scrollToText('Hapus', FailureHandling.OPTIONAL)
}
Mobile.tap(findTestObject('Object Repository/MoneyManager/AUTO-02/Btn_Delete_Transaction'), timeout)
if (Mobile.verifyElementExist(findTestObject('Object Repository/MoneyManager/AUTO-02/Btn_Confirm_Delete'), 3, FailureHandling.OPTIONAL)) {
	Mobile.tap(findTestObject('Object Repository/MoneyManager/AUTO-02/Btn_Confirm_Delete'), timeout)
}

// Verifikasi transaksi Transportasi tidak ada di daftar dan total kembali ke 20.000
Mobile.waitForElementPresent(findTestObject('Object Repository/MoneyManager/AUTO-01/Lbl_Total_Daily_Expense'), timeout)
Mobile.verifyElementNotExist(findTestObject('Object Repository/MoneyManager/AUTO-02/Item_Transaksi_Transportasi'), 3)

String totalAfterDelete = Mobile.getText(findTestObject('Object Repository/MoneyManager/AUTO-01/Lbl_Total_Daily_Expense'), timeout)
MoneyManagerHelper.captureEvidence('AUTO-02_After_Delete_20000.png')
Mobile.verifyMatch(totalAfterDelete, '.*20\\.000.*', true)

Mobile.closeApplication()
