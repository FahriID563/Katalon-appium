package moneymanager

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.util.KeywordUtil

/**
 * Helper terpusat untuk otomatisasi aplikasi Money Manager (v4.13.3 GF, Bahasa Indonesia).
 * Menggunakan resource-id terverifikasi (id/amount, id/pad0..pad9, id/numberDoneButton,
 * id/input3Block, id/input2Block, id/sumTextValue2).
 */
class MoneyManagerHelper {

	/**
	 * Memastikan direktori Evidence tersedia sebelum menyimpan tangkapan layar atau log.
	 */
	@Keyword
	static void ensureEvidenceDir(String dirPath = 'Evidence') {
		File dir = new File(dirPath)
		if (!dir.exists()) {
			dir.mkdirs()
		}
	}

	/**
	 * Mengisi kolom Total/Nominal dengan aman:
	 * 1. Scroll ke label "Total" bila Input_Nominal sedang tergulir ke luar layar.
	 * 2. Ketuk Input_Nominal agar custom numeric keypad (pad0..pad9 + numberDoneButton) muncul.
	 * 3. Hapus digit lama bila dalam mode edit, lalu ketuk digit baru dan tekan Btn_Selesai.
	 */
	@Keyword
	static void inputNominal(String amountDigits, int timeout = 10, boolean forceKeypad = true) {
		if (!Mobile.verifyElementExist(findTestObject('Object Repository/MoneyManager/Common/Input_Nominal'), 2, FailureHandling.OPTIONAL)) {
			Mobile.scrollToText('Total', FailureHandling.OPTIONAL)
		}

		Mobile.waitForElementPresent(findTestObject('Object Repository/MoneyManager/Common/Input_Nominal'), timeout)
		String existingText = Mobile.getText(findTestObject('Object Repository/MoneyManager/Common/Input_Nominal'), 2, FailureHandling.OPTIONAL) ?: ''
		Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Input_Nominal'), timeout)

		if (Mobile.verifyElementExist(findTestObject('Object Repository/MoneyManager/Common/Btn_Selesai'), 3, FailureHandling.OPTIONAL)) {
			clearExistingDigits(existingText, timeout)
			tapDigitsOnCustomKeypad(amountDigits, timeout)
			return
		}

		if (!forceKeypad) {
			Mobile.setText(findTestObject('Object Repository/MoneyManager/Common/Input_Nominal'), amountDigits, timeout)
			return
		}

		tapDigitsOnCustomKeypad(amountDigits, timeout)
	}

	/**
	 * Menghapus angka yang sudah ada pada kolom Total (berguna saat edit transaksi AUTO-02).
	 */
	private static void clearExistingDigits(String existingText, int timeout) {
		long existingVal = normalizeRupiahToLong(existingText)
		if (existingVal > 0 && Mobile.verifyElementExist(findTestObject('Object Repository/MoneyManager/Common/Btn_Keypad_Backspace'), 2, FailureHandling.OPTIONAL)) {
			int taps = String.valueOf(existingVal).length() + 3
			for (int i = 0; i < taps; i++) {
				Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Btn_Keypad_Backspace'), timeout)
			}
		}
	}

	/**
	 * Mengetuk digit angka satu per satu pada custom numeric keypad Money Manager, lalu menekan Btn_Selesai.
	 */
	@Keyword
	static void tapDigitsOnCustomKeypad(String digits, int timeout = 5) {
		for (int i = 0; i < digits.length(); i++) {
			char ch = digits.charAt(i)
			if (Character.isDigit(ch)) {
				String keyPath = "Object Repository/MoneyManager/Common/Key_${ch}"
				Mobile.tap(findTestObject(keyPath), timeout)
			}
		}
		if (Mobile.verifyElementExist(findTestObject('Object Repository/MoneyManager/Common/Btn_Selesai'), 2, FailureHandling.OPTIONAL)) {
			Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Btn_Selesai'), timeout)
		}
	}

	/**
	 * Memilih kategori dari pemilih kategori; membuka kotak Kategori jika pemilih belum tampil.
	 */
	@Keyword
	static void selectCategory(String categoryName, int timeout = 10) {
		def categoryObj = findTestObject('Object Repository/MoneyManager/AUTO-03/Field_Category_Dynamic', [('categoryName') : categoryName])
		if (!Mobile.verifyElementExist(categoryObj, 2, FailureHandling.OPTIONAL)) {
			if (!Mobile.verifyElementExist(findTestObject('Object Repository/MoneyManager/Common/Field_Category_Box'), 2, FailureHandling.OPTIONAL)) {
				Mobile.scrollToText('Kategori', FailureHandling.OPTIONAL)
			}
			Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Field_Category_Box'), timeout)
		}
		if (!Mobile.verifyElementExist(categoryObj, 2, FailureHandling.OPTIONAL)) {
			Mobile.scrollToText(categoryName, FailureHandling.OPTIONAL)
		}
		Mobile.tap(categoryObj, timeout)
	}

	/**
	 * Memilih aset/akun dari pemilih aset; membuka kotak Aset jika pemilih belum tampil.
	 */
	@Keyword
	static void selectAsset(String assetName, int timeout = 10) {
		def assetObj = findTestObject('Object Repository/MoneyManager/AUTO-03/Field_Asset_Dynamic', [('assetName') : assetName])
		if (!Mobile.verifyElementExist(assetObj, 2, FailureHandling.OPTIONAL)) {
			if (!Mobile.verifyElementExist(findTestObject('Object Repository/MoneyManager/Common/Field_Asset_Box'), 2, FailureHandling.OPTIONAL)) {
				Mobile.scrollToText('Aset', FailureHandling.OPTIONAL)
			}
			Mobile.tap(findTestObject('Object Repository/MoneyManager/Common/Field_Asset_Box'), timeout)
		}
		if (!Mobile.verifyElementExist(assetObj, 2, FailureHandling.OPTIONAL)) {
			Mobile.scrollToText(assetName, FailureHandling.OPTIONAL)
		}
		Mobile.tap(assetObj, timeout)
	}

	/**
	 * Mengonversi teks nominal berformat Rupiah (mis. "Rp 25.000", "25.000,00", "Rp443.000") menjadi Long.
	 */
	@Keyword
	static long normalizeRupiahToLong(String rawText) {
		if (rawText == null || rawText.trim().isEmpty()) {
			return 0L
		}
		String withoutDecimals = rawText.replaceAll(',\\d{1,2}$', '')
		String digitsOnly = withoutDecimals.replaceAll('[^0-9]', '')
		if (digitsOnly.isEmpty()) {
			return 0L
		}
		return Long.parseLong(digitsOnly)
	}

	/**
	 * Mengambil tangkapan layar ke folder Evidence dan mencatat path-nya ke log Katalon.
	 */
	@Keyword
	static String captureEvidence(String fileName) {
		ensureEvidenceDir('Evidence')
		String targetPath = "Evidence/${fileName}"
		Mobile.takeScreenshot(targetPath)
		KeywordUtil.logInfo("Bukti screenshot tersimpan: ${targetPath}")
		return targetPath
	}

	/**
	 * Memasukkan PIN 4 digit pada layar Passcode (AUTO-05).
	 */
	@Keyword
	static void enterPasscode(String pin, int timeout = 5) {
		for (int i = 0; i < pin.length(); i++) {
			String digit = String.valueOf(pin.charAt(i))
			Mobile.tap(findTestObject('Object Repository/MoneyManager/AUTO-05/Passcode_Key_Dynamic', [('digit') : digit]), timeout)
		}
	}
}
