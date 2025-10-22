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



WebUI.comment("Open page Url: "+ GlobalVariable.urlTesting)
WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl(GlobalVariable.urlTesting)

int retry = 3
WebUI.delay(2)

TestObject labelPage = CustomKeywords.'function.createObject.createObj'('xpath', "//h1[contains(text(),'Practice Form')]")
TestObject formName = CustomKeywords.'function.createObject.createObj'('xpath', "//h5[contains(normalize-space(.),'Student Registration Form')]")
TestObject menuForms = CustomKeywords.'function.createObject.createObj'('xpath', "//div[contains(@class,'header-wrapper')]//div[contains(@class,'header-text') and contains(normalize-space(.),'Forms')]")
TestObject submenuPracticeForm = CustomKeywords.'function.createObject.createObj'( 'xpath', "//div[contains(normalize-space(.),'Practice Form')]")

WebUI.comment("Check if 'Practice Form' page is displayed.")
boolean isPagePractice = WebUI.waitForElementPresent(labelPage, 20, FailureHandling.OPTIONAL)

if (isPagePractice) {
    WebUI.verifyElementText(labelPage, 'Practice Form')
    KeywordUtil.markPassed("Practice Form page is displayed successfully.")
    WebUI.takeScreenshot()
} else {
    WebUI.comment("'Practice Form' page not visible. Trying to open via Forms > Practice Form.")
    boolean formFound = false

    for (int i = 1; i <= retry; i++) {
        WebUI.comment("Retry attempt: " + i)

        if (!WebUI.verifyElementPresent(submenuPracticeForm, 2, FailureHandling.OPTIONAL)) {
            if (WebUI.verifyElementPresent(menuForms, 2, FailureHandling.OPTIONAL)) {
                WebUI.click(menuForms)
                WebUI.delay(1)
            }
        }

        if (WebUI.verifyElementPresent(submenuPracticeForm, 3, FailureHandling.OPTIONAL)) {
            WebUI.click(submenuPracticeForm)
            WebUI.delay(2)
        }

        if (WebUI.waitForElementPresent(formName, 10, FailureHandling.OPTIONAL)) {
            WebUI.comment("'Student Registration Form' found after retry " + i)
            KeywordUtil.markPassed("Student Registration Form opened successfully.")
            WebUI.takeScreenshot()
            formFound = true
            break
        }
    }

    if (!formFound) {
        KeywordUtil.markError("Student Registration Form not found after retrying navigation.")
    }
}