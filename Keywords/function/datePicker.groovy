package function

import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import static com.kms.katalon.core.testobject.ObjectRepository.findWindowsObject

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.checkpoint.Checkpoint
import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testcase.TestCase
import com.kms.katalon.core.testdata.TestData
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.windows.keyword.WindowsBuiltinKeywords as Windows
import internal.GlobalVariable
//Import
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.testobject.ConditionType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Arrays
import java.util.Calendar


public class datePicker {

	private static final String[] ACCEPTED_FORMATS = [
		"dd MMM yyyy",
		"dd-MMM-yyyy",
		"yyyy-MM-dd",
		"dd-MM-yyyy",
		"dd/MM/yyyy",
		"MM/dd/yyyy"
	]


	@Keyword
	static boolean setDate(String inputXpath, String dateText) {
		if (!dateText) {
			KeywordUtil.markWarning("Date text is empty.")
			return false
		}

		// parse date
		Date date = parseDateFlexible(dateText)
		if (date == null) {
			KeywordUtil.markError("Unable to parse date: " + dateText)
			return false
		}

		SimpleDateFormat displayFmt = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
		String expectedDisplay = displayFmt.format(date)

		TestObject input = new TestObject('dp_input')
		input.addProperty('xpath', ConditionType.EQUALS, inputXpath)

		if (!WebUI.verifyElementPresent(input, 5, FailureHandling.OPTIONAL)) {
			KeywordUtil.markError("Date input not found: " + inputXpath)
			return false
		}

		// scroll into view + adjust page if element near bottom
		try {
			def webEl = WebUI.findWebElement(input, 5)
			WebUI.executeJavaScript("arguments[0].scrollIntoView({block: 'center'});", Arrays.asList(webEl))
			WebUI.delay(0.3)
		
			// if still not visible or overlapped, scroll page down a bit
			String jsScrollCheck = """
				let el = arguments[0];
				let rect = el.getBoundingClientRect();
				let inView = rect.top >= 0 && rect.bottom <= window.innerHeight;
				if (!inView || rect.top > window.innerHeight - 200) {
					window.scrollBy(0, 250);
					return 'scrolled';
				} else {
					return 'visible';
				}
			"""
			def scrollResult = WebUI.executeJavaScript(jsScrollCheck, Arrays.asList(webEl))
			KeywordUtil.logInfo("Scroll check result: " + scrollResult)
			WebUI.delay(0.3)
		} catch (Exception ignored) {}


		// open datepicker
		try {
			WebUI.click(input)
			WebUI.takeScreenshot()
			WebUI.delay(1)
		} catch (Exception e) {
			KeywordUtil.markWarning("Failed to click date input: " + e.message)
			return false
		}

		// pick date via UI
		boolean picked = pickDate(date)
		if (picked) {
			// verify value
			try {
				String actual = WebUI.getAttribute(input, "value")
				if (actual != null && actual.trim() == expectedDisplay) {
					KeywordUtil.markPassed("Date selected successfully: " + actual)
					return true
				} else {
					KeywordUtil.markWarning("Date picked but input shows: " + actual)
					return true
				}
			} catch (Exception e) {
				KeywordUtil.markWarning("Unable to verify input value after picking date: " + e.message)
				return true
			}
		} else {
			KeywordUtil.markError("Failed to pick date from datepicker.")
			return false
		}
	}

	private static boolean pickDate(Date targetDate) {
		try {
			SimpleDateFormat dayFmt = new SimpleDateFormat("d", Locale.ENGLISH)
			SimpleDateFormat monthFmt = new SimpleDateFormat("MMMM", Locale.ENGLISH)
			SimpleDateFormat yearFmt = new SimpleDateFormat("yyyy", Locale.ENGLISH)

			String day = dayFmt.format(targetDate)
			String month = monthFmt.format(targetDate)
			String year = yearFmt.format(targetDate)

			// month-year header
			TestObject header = new TestObject('dp_header')
			header.addProperty('xpath', ConditionType.EQUALS, "//div[contains(@class,'react-datepicker__current-month')]")

			if (!WebUI.verifyElementPresent(header, 3, FailureHandling.OPTIONAL)) {
				KeywordUtil.markWarning("Datepicker header not found.")
				return false
			}

			String headerText = WebUI.getText(header)
			if (!headerText.contains(month) || !headerText.contains(year)) {
				// click month-year dropdown if supported
				try {
					TestObject nav = new TestObject('dp_nav')
					nav.addProperty('xpath', ConditionType.EQUALS, "//button[contains(@class,'react-datepicker__navigation--previous')]")
					WebUI.click(nav)
					WebUI.delay(0.5)
				} catch (ignored) {}
			}

			TestObject dayObj = new TestObject('dp_day')
			dayObj.addProperty('xpath', ConditionType.EQUALS, "//div[contains(@class,'react-datepicker__day') and text()='" + day + "']")

			if (!WebUI.verifyElementPresent(dayObj, 2, FailureHandling.OPTIONAL)) {
				// perform small scroll/swipe down if not visible
				WebUI.executeJavaScript("window.scrollBy(0, 150);", null)
				WebUI.delay(0.5)
			}

			if (WebUI.verifyElementPresent(dayObj, 3, FailureHandling.OPTIONAL)) {
				WebUI.click(dayObj)
				WebUI.delay(0.5)
				return true
			} else {
				KeywordUtil.markWarning("Target day not found after scroll: " + day)
				return false
			}
		} catch (Exception e) {
			KeywordUtil.markError("pickDate failed: " + e.message)
			return false
		}
	}

	private static Date parseDateFlexible(String text) {
		if (text == null) return null
		String t = text.trim()
		t = t.replaceAll("(?i)^(\\d{1,2})-([A-Za-z]{3})-(\\d{4})\$", "\$1 \$2 \$3")
		for (String fmt : ACCEPTED_FORMATS) {
			try {
				SimpleDateFormat sdf = new SimpleDateFormat(fmt, Locale.ENGLISH)
				sdf.setLenient(false)
				Date d = sdf.parse(t)
				if (d != null) return d
			} catch (Exception ignored) {}
		}
		return null
	}
}