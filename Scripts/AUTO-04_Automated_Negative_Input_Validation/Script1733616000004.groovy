import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.mobile.keyword.internal.MobileDriverFactory
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.util.KeywordUtil
import internal.GlobalVariable as GlobalVariable
import moneymanager.MoneyManagerHelper
import org.openqa.selenium.By

/**
 * AUTO-04: Automated Negative Input Validation (PIC: Wakhid)
 * Menguji N-01 (nominal kosong), N-02 (nominal 0), dan N-03 (karakter huruf "abc").
 * Catatan PRD: N-01 & N-02 diperkirakan FAIL pada v4.13.3 GF (reproduksi DEF-01 & DEF-02).
 * Referensi: FR-04 (US-01, US-02, US-03 | UAT-07, UAT-08)
 */

int timeout = (GlobalVariable.DEFAULT_TIMEOUT ?: 10) as int
String appPkg = GlobalVariable.APP_PACKAGE ?: 'com.realbyteapps.moneymanagerfree'

def countTransactionRows = {
	def driver = MobileDriverFactory.getDriver()
	if (!driver.findElements(By.xpath("//*[@text='Tidak ada data']")).isEmpty()) {
		return 0
	}
	def rows = driver.findElements(By.xpath("//android.widget.ListView[@resource-id='com.realbyteapps.moneymanagerfree:id/listView1']/android.widget.LinearLayout"))
	return rows.size()
}

MoneyManagerHelper.ensureEvidenceDir('Evidence')
Mobile.startExistingApplication(appPkg)
Mobile.waitForElementPresent(findTestObject('Object Repository/MoneyManager/Common/Btn_Add_Floating'), timeout)

List<String> defectFindings = []

// --- N-01: Nominal Kosong (Reproduksi DEF-01) ---
int rowsBeforeN01 = countTransactionRows()
Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Btn_Add_Floating'), timeout)
Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Tab_Pengeluaran'), timeout)
if (!Mobile.verifyElementExist(findTestObject('Object Repository/MoneyManager/AUTO-01/Field_Category_Makanan'), 2, FailureHandling.OPTIONAL)) {
	Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Field_Category_Box'), timeout)
}
Mobile.tap(findTestObject('Object Repository/MoneyManager/AUTO-01/Field_Category_Makanan'), timeout)
if (!Mobile.verifyElementExist(findTestObject('Object Repository/MoneyManager/Common/Field_Asset_Tunai'), 2, FailureHandling.OPTIONAL)) {
	Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Field_Asset_Box'), timeout)
}
Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Field_Asset_Tunai'), timeout)
// Sengaja tidak mengisi Input_Nominal
Mobile.hideKeyboard(FailureHandling.OPTIONAL)
if (!Mobile.verifyElementExist(findTestObject('Object Repository/MoneyManager/Common/Btn_Save'), 2, FailureHandling.OPTIONAL)) {
	Mobile.scrollToText('Menyimpan', FailureHandling.OPTIONAL)
}
Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Btn_Save'), timeout)

Mobile.delay(1)
MoneyManagerHelper.captureEvidence('AUTO-04_N01_Empty_Nominal.png')

if (Mobile.verifyElementExist(findTestObject('Object Repository/MoneyManager/Common/Btn_Add_Floating'), 3, FailureHandling.OPTIONAL)) {
	int rowsAfterN01 = countTransactionRows()
	if (rowsAfterN01 > rowsBeforeN01) {
		defectFindings.add("N-01 FAIL (DEF-01 terkonfirmasi): Nominal kosong tetap tersimpan (${rowsBeforeN01} -> ${rowsAfterN01} baris).")
	} else {
		KeywordUtil.logInfo("N-01 PASS: Nominal kosong ditolak, jumlah baris tetap ${rowsAfterN01}.")
	}
} else {
	KeywordUtil.logInfo("N-01 PASS: Aplikasi menahan simpan pada formulir.")
	Mobile.pressBack()
}

// --- N-02: Nominal 0 (Reproduksi DEF-02) ---
Mobile.waitForElementPresent(findTestObject('Object Repository/MoneyManager/Common/Btn_Add_Floating'), timeout)
int rowsBeforeN02 = countTransactionRows()
Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Btn_Add_Floating'), timeout)
Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Tab_Pengeluaran'), timeout)
MoneyManagerHelper.inputNominal('0', timeout, true)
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

Mobile.delay(1)
MoneyManagerHelper.captureEvidence('AUTO-04_N02_Zero_Nominal.png')

if (Mobile.verifyElementExist(findTestObject('Object Repository/MoneyManager/Common/Btn_Add_Floating'), 3, FailureHandling.OPTIONAL)) {
	int rowsAfterN02 = countTransactionRows()
	if (rowsAfterN02 > rowsBeforeN02) {
		defectFindings.add("N-02 FAIL (DEF-02 terkonfirmasi): Nominal 0 tetap tersimpan (${rowsBeforeN02} -> ${rowsAfterN02} baris).")
	} else {
		KeywordUtil.logInfo("N-02 PASS: Nominal 0 ditolak, jumlah baris tetap ${rowsAfterN02}.")
	}
} else {
	KeywordUtil.logInfo("N-02 PASS: Aplikasi menahan simpan pada formulir untuk nominal 0.")
	Mobile.pressBack()
}

// --- N-03: Karakter Huruf "abc" (Ekspektasi PASS) ---
Mobile.waitForElementPresent(findTestObject('Object Repository/MoneyManager/Common/Btn_Add_Floating'), timeout)
Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Btn_Add_Floating'), timeout)
Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Tab_Pengeluaran'), timeout)
Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Input_Nominal'), timeout)

try {
	Mobile.setText(findTestObject('Object Repository/MoneyManager/Common/Input_Nominal'), 'abc', 5)
} catch (Exception ignored) {
	KeywordUtil.logInfo("setText('abc') ditolak oleh custom keypad/input filter.")
}

String nominalFieldText = Mobile.getText(findTestObject('Object Repository/MoneyManager/Common/Input_Nominal'), 3, FailureHandling.OPTIONAL) ?: ''
MoneyManagerHelper.captureEvidence('AUTO-04_N03_Alpha_Input.png')

if (nominalFieldText.toLowerCase().contains('abc')) {
	defectFindings.add("N-03 FAIL: Kolom nominal menerima karakter huruf '${nominalFieldText}'.")
} else {
	KeywordUtil.logInfo("N-03 PASS: Kolom nominal menolak karakter huruf 'abc' (teks terukur: '${nominalFieldText}').")
}

Mobile.closeApplication()

if (!defectFindings.isEmpty()) {
	KeywordUtil.markFailed(defectFindings.join(' | '))
}
