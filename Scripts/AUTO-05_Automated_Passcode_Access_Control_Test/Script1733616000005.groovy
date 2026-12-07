import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.util.KeywordUtil
import internal.GlobalVariable as GlobalVariable
import moneymanager.MoneyManagerHelper

/**
 * AUTO-05: Automated Passcode Access Control Test (PIC: Rajen)
 * Prasyarat: Fitur Passcode pada Money Manager sudah diaktifkan dengan PIN '1234'.
 * Referensi: FR-05 (SC-01 | UAT-12)
 */

int timeout = (GlobalVariable.DEFAULT_TIMEOUT ?: 10) as int
String appPkg = GlobalVariable.APP_PACKAGE ?: 'com.realbyteapps.moneymanagerfree'

MoneyManagerHelper.ensureEvidenceDir('Evidence')
Mobile.startExistingApplication(appPkg)

// Pastikan layar kunci Passcode tampil saat aplikasi dibuka
Mobile.waitForElementPresent(findTestObject('Object Repository/MoneyManager/AUTO-05/Screen_Passcode_Lock'), timeout)

List<String> wrongPins = ['0000', '1111', '9999']

wrongPins.eachWithIndex { String pin, int idx ->
	KeywordUtil.logInfo("Percobaan Passcode salah #${idx + 1}: ${pin}")
	MoneyManagerHelper.enterPasscode(pin, timeout)
	Mobile.delay(1)

	// Verifikasi setelah tiap percobaan: layar Passcode tetap aktif & dashboard utama tidak terbuka
	Mobile.verifyElementExist(findTestObject('Object Repository/MoneyManager/AUTO-05/Screen_Passcode_Lock'), 5)
	Mobile.verifyElementNotExist(findTestObject('Object Repository/MoneyManager/AUTO-05/Dashboard_Main_Screen'), 2)
}

// Simpan bukti screenshot penolakan akses Passcode
MoneyManagerHelper.captureEvidence('AUTO-05_Passcode_Lock_Rejected.png')

Mobile.closeApplication()
