package org.example;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.annotations.Ignore;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

public class DemoQaTests {
    private WebDriver driver;

    @BeforeMethod
    public void configureDriver() {
        System.setProperty("webdriver.chrome.driver", "C:\\Users\\user\\Downloads\\chromedriver-win64\\chromedriver-win64\\chromedriver.exe");
        this.driver = new ChromeDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(15));
        driver.manage().window().maximize();
    }

    @AfterMethod
    public void tearDownDriver() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void loginUser() {
        final String userName = "m5";
        final String password = "P@ssw0rd";

        driver.get("https://demoqa.com/login");

        WebElement userNameInput = driver.findElement(By.id("userName"));
        userNameInput.sendKeys(userName);

        WebElement passwordInput = driver.findElement(By.cssSelector("#password"));
        passwordInput.sendKeys(password);

        scrollToBottomUsing(driver);

        WebElement loginButton = driver.findElement(By.xpath("//*[@id='login']"));
        loginButton.click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("userName-value")));

        WebElement userNameValue = driver.findElement(By.id("userName-value"));
        Assert.assertEquals(userNameValue.getText(), userName);

        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//button[text()='Logout']")));
        List<WebElement> possibleLogOutButtons = driver.findElements(By.xpath("//button[text()='Logout']"));
        Assert.assertFalse(possibleLogOutButtons.isEmpty(), "Log Out button was not found on the page");
    }

    @Test
    public void loginUser_useNonExistentUserName() {
        String nonExistentUser = UUID.randomUUID().toString();
        String anyPassword = "somePassword123";

        driver.get("https://demoqa.com/login");

        WebElement userNameInput = driver.findElement(By.id("userName"));
        userNameInput.sendKeys(nonExistentUser);

        WebElement passwordInput = driver.findElement(By.cssSelector("#password"));
        passwordInput.sendKeys(anyPassword);

        scrollToBottomUsing(driver);

        WebElement loginButton = driver.findElement(By.xpath("//*[@id='login']"));
        loginButton.click();

        WebElement errorElement = driver.findElement(By.xpath("//*[text()='Invalid username or password!']"));
        Assert.assertTrue(errorElement.isDisplayed());
    }

    @Test
    public void loginUser_incorrectPassword() {
        final String userName = "m5";
        final String wrongPassword = "wrongPassword";

        driver.get("https://demoqa.com/login");

        WebElement userNameInput = driver.findElement(By.id("userName"));
        userNameInput.sendKeys(userName);

        WebElement passwordInput = driver.findElement(By.cssSelector("#password"));
        passwordInput.sendKeys(wrongPassword);

        scrollToBottomUsing(driver);

        WebElement loginButton = driver.findElement(By.xpath("//*[@id='login']"));
        loginButton.click();

        WebElement errorElement = driver.findElement(By.xpath("//*[text()='Invalid username or password!']"));
        Assert.assertTrue(errorElement.isDisplayed());
    }

    @Ignore("Тест регистрации пропущен из-за невозможности автоматизировать капчу")
    @Test
    public void createNewUser() {
        final String firstName = UUID.randomUUID().toString();
        final String lastName = UUID.randomUUID().toString();
        final String userName = UUID.randomUUID().toString();
        final String password = "P@ssw0rd";

        driver.get("https://demoqa.com/register");

        WebElement registrationHeader = driver.findElement(By.tagName("h4"));
        Assert.assertEquals(registrationHeader.getText(), "Register to Book Store");

        WebElement firstNameInput = driver.findElement(By.id("firstname"));
        firstNameInput.sendKeys(firstName);

        WebElement lastNameInput = driver.findElement(By.cssSelector("#lastname"));
        lastNameInput.sendKeys(lastName);

        WebElement userNameInput = driver.findElement(By.xpath("//input[@id='userName']"));
        userNameInput.sendKeys(userName);

        WebElement passwordInput = driver.findElement(By.id("password"));
        passwordInput.sendKeys(password);

        scrollToBottomUsing(driver);

        WebElement registerButton = driver.findElement(By.id("register"));
        registerButton.click();

        // Попытка обработать капчу (но она не автоматизируется, поэтому тест игнорируется)
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        try {
            WebElement recaptchaIframe = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//iframe[contains(@src, 'recaptcha') or contains(@title, 'reCAPTCHA')]")
            ));
            driver.switchTo().frame(recaptchaIframe);
            WebElement captchaCheckbox = wait.until(ExpectedConditions.elementToBeClickable(By.id("recaptcha-anchor")));
            captchaCheckbox.click();
            wait.until(ExpectedConditions.attributeToBe(captchaCheckbox, "aria-checked", "true"));
            driver.switchTo().defaultContent();
        } catch (Exception e) {
            System.out.println("Капча не была обработана автоматически, требуется ручное вмешательство.");
        }

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        Assert.assertEquals(alert.getText(), "User Register Successfully.");
        alert.accept();
    }

    private static void scrollToBottomUsing(WebDriver webDriver) {
        JavascriptExecutor js = (JavascriptExecutor) webDriver;
        js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }
}