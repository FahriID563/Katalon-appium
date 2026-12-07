import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.mobile.keyword.internal.MobileDriverFactory
import com.kms.katalon.core.testdata.TestData
import com.kms.katalon.core.util.KeywordUtil
import internal.GlobalVariable as GlobalVariable
import moneymanager.MoneyManagerHelper
import org.openqa.selenium.By
import org.openqa.selenium.WebDriverException
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.WebDriverWait
import java.time.Duration

/**
 * AUTO-03: Automated Loop 20 Transactions & Response Time (PIC: Rajen)
 * Prasyarat: Daftar transaksi pada tanggal uji dalam kondisi kosong.
 * Referensi: FR-03 (PE-01, PE-04, RL-01 | UAT-04)
 */

int timeout = (GlobalVariable.DEFAULT_TIMEOUT ?: 10) as int
String appPkg = GlobalVariable.APP_PACKAGE ?: 'com.realbyteapps.moneymanagerfree'

MoneyManagerHelper.ensureEvidenceDir('Evidence')
TestData csvData = findTestData('Data Files/Data_20_Transaksi_AUTO03')
int totalRows = csvData.getRowNumbers()

if (totalRows != 20) {
	KeywordUtil.markWarning("Jumlah baris CSV adalah ${totalRows}, ekspektasi PRD adalah 20 transaksi.")
}

List<String> perfLogs = ['no,kategori,aset,nominal,duration_ms,status']
int successCount = 0
int slowSaveCount = 0

def initFastDriver = {
	def drv = MobileDriverFactory.getDriver()
	drv.setSetting('waitForIdleTimeout', 0)
	return drv
}

Mobile.startExistingApplication(appPkg)
def driver = initFastDriver()
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout))

By addFabBy = By.id("${appPkg}:id/addFab")
By expensesTabBy = By.id("${appPkg}:id/tbExpensesBtn")
By inputNominalBoxBy = By.id("${appPkg}:id/input4Block")
By keypadDoneBy = By.id("${appPkg}:id/numberDoneButton")
By saveBtnBy = By.id("${appPkg}:id/saveButton")

for (int row = 1; row <= totalRows; row++) {
	String no = csvData.getValue('no', row)
	String kategori = csvData.getValue('kategori', row)
	String aset = csvData.getValue('aset', row)
	String nominal = csvData.getValue('nominal', row)

	boolean rowSaved = false
	int attempts = 0

	while (!rowSaved && attempts < 2) {
		attempts++
		boolean clickedSave = false
		try {
			wait.until(ExpectedConditions.elementToBeClickable(addFabBy)).click()
			wait.until(ExpectedConditions.elementToBeClickable(expensesTabBy)).click()

			// Pastikan custom keypad terbuka, lalu ketuk digit via By.id (pad0..pad9)
			if (driver.findElements(keypadDoneBy).isEmpty()) {
				wait.until(ExpectedConditions.elementToBeClickable(inputNominalBoxBy)).click()
				wait.until(ExpectedConditions.elementToBeClickable(keypadDoneBy))
			}
			for (int i = 0; i < nominal.length(); i++) {
				char ch = nominal.charAt(i)
				if (Character.isDigit(ch)) {
					driver.findElement(By.id("${appPkg}:id/pad${ch}")).click()
				}
			}
			driver.findElement(keypadDoneBy).click()

			// Pilih kategori dan aset dari grid
			By catBy = By.xpath("//android.widget.TextView[@resource-id='${appPkg}:id/kindButton' and contains(@text,'${kategori}')]")
			wait.until(ExpectedConditions.elementToBeClickable(catBy)).click()

			By assetBy = By.xpath("//android.widget.TextView[@resource-id='${appPkg}:id/kindButton' and contains(@text,'${aset}')]")
			wait.until(ExpectedConditions.elementToBeClickable(assetBy)).click()

			// Sembunyikan keyboard lunak bila sedang tampil menutupi tombol Menyimpan
			try {
				if (driver.isKeyboardShown()) {
					driver.hideKeyboard()
				}
			} catch (Exception ignored) {
			}

			def saveBtn = wait.until(ExpectedConditions.elementToBeClickable(saveBtnBy))

			// Ukur waktu simpan transaksi hingga tombol (+) di daftar harian tampil kembali
			long startTime = System.currentTimeMillis()
			clickedSave = true
			saveBtn.click()
			wait.until(ExpectedConditions.presenceOfElementLocated(addFabBy))
			long durationMs = System.currentTimeMillis() - startTime

			String rowStatus = durationMs < 2000 ? 'PASS' : 'SLOW'
			if (durationMs >= 2000) {
				slowSaveCount++
				KeywordUtil.markWarning("Transaksi #${no} (${kategori} Rp${nominal}) memakan waktu ${durationMs} ms (>= 2000 ms).")
			} else {
				KeywordUtil.logInfo("Transaksi #${no} tersimpan dalam ${durationMs} ms.")
			}

			perfLogs.add("${no},${kategori},${aset},${nominal},${durationMs},${rowStatus}")
			successCount++
			rowSaved = true
		} catch (WebDriverException wde) {
			String msg = wde.message ?: ''
			boolean isSessionCrash = msg.contains('instrumentation process is not running') || msg.contains('socket hang up')
			if (isSessionCrash && !clickedSave && attempts < 2) {
				KeywordUtil.markWarning("UiAutomator2 terputus pada transaksi #${no}, memulihkan sesi Appium...")
				try {
					Mobile.closeApplication()
				} catch (Exception ignored) {
				}
				Mobile.startExistingApplication(appPkg)
				driver = initFastDriver()
				wait = new WebDriverWait(driver, Duration.ofSeconds(timeout))
				wait.until(ExpectedConditions.presenceOfElementLocated(addFabBy))
			} else {
				throw wde
			}
		}
	}
}

// Tulis laporan waktu respons per transaksi ke folder Evidence
new File('Evidence/AUTO-03_Response_Time_Log.csv').text = perfLogs.join(System.lineSeparator())

// Verifikasi tidak ada crash (20/20 tersimpan) dan total harian Rp443.000
Mobile.waitForElementPresent(findTestObject('Object Repository/MoneyManager/AUTO-01/Lbl_Total_Daily_Expense'), timeout)
String totalText = Mobile.getText(findTestObject('Object Repository/MoneyManager/AUTO-01/Lbl_Total_Daily_Expense'), timeout)

MoneyManagerHelper.captureEvidence('AUTO-03_Total_20_Transaksi.png')

assert successCount == totalRows : "Hanya ${successCount} dari ${totalRows} transaksi berhasil disimpan."
assert slowSaveCount == 0 : "Terdapat ${slowSaveCount} transaksi dengan durasi simpan >= 2000 ms. Lihat Evidence/AUTO-03_Response_Time_Log.csv."
Mobile.verifyMatch(totalText, '.*443\\.000.*', true)

Mobile.closeApplication()
