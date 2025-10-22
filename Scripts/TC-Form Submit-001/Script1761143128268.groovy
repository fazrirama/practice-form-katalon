import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import static com.kms.katalon.core.testobject.ObjectRepository.findWindowsObject
import com.kms.katalon.core.checkpoint.Checkpoint as Checkpoint
import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling as FailureHandling
import com.kms.katalon.core.testcase.TestCase as TestCase
import com.kms.katalon.core.testdata.TestData as TestData
import com.kms.katalon.core.testng.keyword.TestNGBuiltinKeywords as TestNGKW
import com.kms.katalon.core.testobject.TestObject as TestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.windows.keyword.WindowsBuiltinKeywords as Windows
import internal.GlobalVariable as GlobalVariable
import org.openqa.selenium.Keys as Keys
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.testobject.ConditionType
import java.util.Arrays
import com.kms.katalon.core.configuration.RunConfiguration

'Call Test Case Open Url (Testing)'
// Open the tested page
WebUI.callTestCase(findTestCase('Test Cases/Open Page Testing/Open URL DEMOQA'), [:])

// Define all form objects
TestObject fieldFirstName = CustomKeywords.'function.createObject.createObj'('xpath', "//input[@id='firstName']")
TestObject fieldLastName  = CustomKeywords.'function.createObject.createObj'('xpath', "//input[@id='lastName']")
TestObject fieldEmail     = CustomKeywords.'function.createObject.createObj'('xpath', "//input[@id='userEmail']")
TestObject fieldMobile    = CustomKeywords.'function.createObject.createObj'('xpath', "//input[@id='userNumber']")
TestObject fieldDOB       = CustomKeywords.'function.createObject.createObj'('xpath', "//input[@id='dateOfBirthInput']")
TestObject fieldSubjects  = CustomKeywords.'function.createObject.createObj'('xpath', "//input[@id='subjectsInput']")
TestObject txtAddress     = CustomKeywords.'function.createObject.createObj'('xpath', "//textarea[@id='currentAddress']")
TestObject btnUpload      = CustomKeywords.'function.createObject.createObj'('xpath', "//input[@id='uploadPicture']")
TestObject dropdownState  = CustomKeywords.'function.createObject.createObj'('xpath', "//div[@id='state']")
TestObject dropdownCity   = CustomKeywords.'function.createObject.createObj'('xpath', "//div[@id='city']")
TestObject btnSubmit      = CustomKeywords.'function.createObject.createObj'('xpath', "//button[@id='submit']")
TestObject modalResult    = CustomKeywords.'function.createObject.createObj'('xpath', "//div[contains(@class,'modal-content')]")

WebUI.comment("Fill all form fields")

'Fill First Name'
ensureVisible(fieldFirstName)
WebUI.setText(fieldFirstName, varFirstName)
WebUI.takeScreenshot()

'Fill Last Name'
WebUI.setText(fieldLastName, varLastName)
WebUI.takeScreenshot()

'Fill Email'
ensureVisible(fieldEmail)
WebUI.setText(fieldEmail, varEmail)
WebUI.takeScreenshot()

'Fill Gender'
selectGender(varGender)
WebUI.takeScreenshot()

'Fill Mobile'
WebUI.setText(fieldMobile, varMobile)
WebUI.takeScreenshot()

'Fill Date Of Birth'
boolean dateOk = CustomKeywords.'function.datePicker.setDate'("//input[@id='dateOfBirthInput']", varDOB)
if (!dateOk) {
    KeywordUtil.markWarning("DOB may not be set correctly: " + varDOB)
}
WebUI.takeScreenshot()

'Fill Subjects'
if (varSubjects) {
    varSubjects.split(';').each { s ->
        String subj = s.trim()
        if (subj) {
            WebUI.setText(fieldSubjects, subj)
            WebUI.sendKeys(fieldSubjects, Keys.chord(Keys.ENTER))
            WebUI.delay(1)
            WebUI.takeScreenshot()
        }
    }
}

'Fill Hobbies'
if (varHobbies) {
    varHobbies.split(';').each { h ->
        String hw = h.trim()
        if (hw) {
            TestObject hobbyLabel = new TestObject('hobby_' + hw)
            hobbyLabel.addProperty('xpath', ConditionType.EQUALS, "//label[contains(normalize-space(.),'" + hw + "')]")
            ensureVisible(hobbyLabel)
            if (WebUI.verifyElementPresent(hobbyLabel, 2, FailureHandling.OPTIONAL)) WebUI.click(hobbyLabel)
        }
    }
}
WebUI.takeScreenshot()

'Upload Picture'
if (varPicture) {
    String projectDir = RunConfiguration.getProjectDir()
    String fullPath = projectDir + "/" + varPicture
    fullPath = fullPath.replace("\\", "/")
    KeywordUtil.logInfo("Upload picture from path: " + fullPath)

    if (WebUI.verifyElementPresent(btnUpload, 5)) {
        WebUI.uploadFile(btnUpload, fullPath)
        KeywordUtil.markPassed("Picture uploaded successfully.")
    } else {
        KeywordUtil.markWarning("Upload element not found.")
    }
}
WebUI.takeScreenshot()

'Fill Address'
ensureVisible(txtAddress)
WebUI.setText(txtAddress, varAddress)
WebUI.takeScreenshot()

'Fill State'
if (varState) selectDropdownOption(dropdownState, varState)
WebUI.takeScreenshot()

'Fill City'
if (varCity) selectDropdownOption(dropdownCity, varCity)
WebUI.takeScreenshot()

'Submit'
WebUI.click(btnSubmit)
WebUI.delay(2)
scrollToTop()

'Validation'
switch (varExpected) {
	case 'SuccessModal':
		if (WebUI.verifyElementPresent(modalResult, 5, FailureHandling.OPTIONAL)) {
			KeywordUtil.markPassed(varTestID + " - Passed (SuccessModal)")
			WebUI.verifyTextPresent(varFirstName, false)
			WebUI.verifyTextPresent(varLastName, false)
		} else {
			KeywordUtil.markError(varTestID + " - Expected SuccessModal but not found")
		}
		WebUI.takeScreenshot()
		break

	case 'FieldValidation':
	case 'EmailValidation':
	case 'MobileValidation':
	case 'DOBValidation':
	case 'SubjectValidation':
	case 'PictureValidation':
	case 'AddressValidation':
		WebUI.delay(1)
		boolean modalShown = WebUI.verifyElementPresent(modalResult, 2, FailureHandling.OPTIONAL)

		if (modalShown) {
			KeywordUtil.markError(varTestID + " - Failed, modal appeared unexpectedly for " + varExpected)
			WebUI.takeScreenshot()
		} else {
			boolean hasInvalid = checkAllRequiredInvalid()
			if (hasInvalid) {
				KeywordUtil.markPassed(varTestID + " - Passed (" + varExpected + ")")
			} else {
				KeywordUtil.markError(varTestID + " - No invalid required fields found")
			}
			WebUI.takeScreenshot()
		}
		break

	default:
		KeywordUtil.markWarning(varTestID + " - No matching expected condition")
		WebUI.takeScreenshot()
		break
}





'List Function'
static void scrollToTop() {
    try {
        WebUI.executeJavaScript("window.scrollTo(0, 0);", null)
        WebUI.delay(0.5)
    } catch (Exception ignored) {}
}

static void ensureVisible(TestObject to) {
    try {
        if (WebUI.verifyElementPresent(to, 2, FailureHandling.OPTIONAL)) {
            WebUI.scrollToElement(to, 2)
            WebUI.delay(1)
            return
        }
    } catch (Exception ignored) {}
    try {
        def el = WebUI.findWebElement(to, 3)
        WebUI.executeJavaScript("arguments[0].scrollIntoView({behavior:'auto', block:'center'});", Arrays.asList(el))
        WebUI.delay(1)
    } catch (Exception e) {
        WebUI.comment("ensureVisible failed: " + e.message)
    }
}

static void selectDropdownOption(TestObject dropdown, String optionText) {
	safeClick(dropdown)
	WebUI.delay(0.5)
	TestObject opt = new TestObject('opt_dyn')
	opt.addProperty('xpath', ConditionType.EQUALS, "//div[contains(@class,'css-') and normalize-space(text())='" + optionText + "']")
	if (WebUI.verifyElementPresent(opt, 3, FailureHandling.OPTIONAL)) {
		safeClick(opt)
	} else {
		KeywordUtil.markWarning("Option not found: " + optionText)
	}
}

static void selectGender(String gender) {
    if (!gender) {
        KeywordUtil.markWarning("Gender value is empty.")
        return
    }
    String labelXpath = "//label[normalize-space(text())='" + gender + "']"
    TestObject labelGender = new TestObject("labelGender")
    labelGender.addProperty("xpath", ConditionType.EQUALS, labelXpath)

    if (WebUI.verifyElementPresent(labelGender, 5, FailureHandling.OPTIONAL)) {
        WebUI.scrollToElement(labelGender, 2)
        WebUI.click(labelGender)
        WebUI.delay(1)
        String inputXpath = "//input[@name='gender' and @value='" + gender + "']"
        TestObject inputGender = new TestObject("inputGender")
        inputGender.addProperty("xpath", ConditionType.EQUALS, inputXpath)
        String checked = WebUI.getAttribute(inputGender, "checked")
        if (checked != null) {
            KeywordUtil.markPassed("Gender '" + gender + "' selected successfully.")
        } else {
            KeywordUtil.markWarning("Gender '" + gender + "' clicked but not selected.")
        }
    } else {
        KeywordUtil.markError("Gender label not found for value: " + gender)
    }
}

static boolean checkAllRequiredInvalid() {
	try {
		String js = """
			let invalids = [];
			let inputs = document.querySelectorAll('input[required]');
			for (let el of inputs) {
				let isInvalid = el.classList.contains('is-invalid') || el.matches(':invalid') || !el.checkValidity();
				if (isInvalid) {
					el.scrollIntoView({behavior: 'auto', block: 'center'});
					invalids.push(el.getAttribute('id') || el.getAttribute('name') || el.placeholder || '[unnamed-input]');
				}
			}
			return invalids;
		"""

		def invalidList = WebUI.executeJavaScript(js, [])

		// handle any possible JS return type (List, Array, or null)
		List<String> fields = []
		if (invalidList instanceof List) {
			fields = invalidList
		} else if (invalidList != null) {
			try {
				fields = invalidList as List<String>
			} catch (Exception ignored) {
				fields = [invalidList.toString()]
			}
		}

		if (fields != null && !fields.isEmpty()) {
			KeywordUtil.markWarning("Invalid required fields: " + fields.join(', '))
			return true
		} else {
			KeywordUtil.logInfo("All required fields are valid.")
			return false
		}

	} catch (Exception e) {
		KeywordUtil.logInfo("checkAllRequiredInvalid error: " + e.message)
		return false
	}
}

static boolean checkDropdown(String xpath, String name) {
    TestObject drop = CustomKeywords.'function.createObject.createObj'('xpath', xpath)
    if (WebUI.verifyElementPresent(drop, 2, FailureHandling.OPTIONAL)) {
        String val = WebUI.getText(drop).trim()
        if (val == "" || val.equalsIgnoreCase("Select State") || val.equalsIgnoreCase("Select City")) {
            KeywordUtil.markWarning(name + " not selected")
            return true
        }
    }
    return false
}

static boolean checkSubjectEmpty(String xpathSubjectsInput, String name) {
    try {
        TestObject subjInput = CustomKeywords.'function.createObject.createObj'('xpath', xpathSubjectsInput)
        if (WebUI.verifyElementPresent(subjInput, 2, FailureHandling.OPTIONAL)) {
            String val = WebUI.getAttribute(subjInput, "value", FailureHandling.OPTIONAL)
            if (!val || val.trim() == "") {
                KeywordUtil.markWarning(name + " is empty")
                return true
            }
        }
    } catch (Exception ignored) {}
    return false
}

static boolean checkDOBInFuture(String xpathDob, String name) {
    try {
        TestObject dobObj = CustomKeywords.'function.createObject.createObj'('xpath', xpathDob)
        if (WebUI.verifyElementPresent(dobObj, 2, FailureHandling.OPTIONAL)) {
            String dobValue = WebUI.getAttribute(dobObj, "value")
            if (dobValue) {
                Date dobDate = parseDateSafe(dobValue)
                if (dobDate && dobDate.after(new Date())) {
                    KeywordUtil.markWarning(name + " is in the future: " + dobValue)
                    return true
                }
            }
        }
    } catch (Exception ignored) {}
    return false
}

static Date parseDateSafe(String s) {
    def fmts = ["dd MMM yyyy", "yyyy-MM-dd", "dd/MM/yyyy", "MM/dd/yyyy"]
    for (f in fmts) {
        try {
            return new java.text.SimpleDateFormat(f).parse(s)
        } catch (Exception ignore) {}
    }
    return null
}

static boolean checkPictureExtension(String picturePath) {
    if (!picturePath) return false
    String low = picturePath.toLowerCase()
    if (!(low.endsWith(".png") || low.endsWith(".jpg") || low.endsWith(".jpeg"))) {
        KeywordUtil.markWarning("Uploaded picture has invalid extension: " + picturePath)
        return true
    }
    return false
}




static void safeClick(TestObject to) {
	try {
		if (!WebUI.verifyElementPresent(to, 5, FailureHandling.OPTIONAL)) {
			KeywordUtil.markWarning("safeClick: element not found.")
			return
		}
		def el = WebUI.findWebElement(to, 5)
		WebUI.executeJavaScript("arguments[0].scrollIntoView({block:'center'});", Arrays.asList(el))
		WebUI.delay(0.3)
		try {
			WebUI.click(to)
		} catch (Exception e1) {
			if (e1.message.contains("ElementClickInterceptedException")) {
				KeywordUtil.logInfo("safeClick: intercepted, scrolling down and retrying...")
				WebUI.executeJavaScript("window.scrollBy(0, 150);", null)
				WebUI.delay(0.4)
				WebUI.click(to)
			} else {
				throw e1
			}
		}
	} catch (Exception e) {
		KeywordUtil.markWarning("safeClick failed: " + e.message)
	}
}