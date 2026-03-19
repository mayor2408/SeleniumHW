package org.example;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

public class Main {

    public static void main(String[] args) {
        WebDriver driver = configureAndCreateDriver();
        printAllFullBookInfoToTerminal(driver);
        tearDownDriver(driver);
    }

    public static WebDriver configureAndCreateDriver() {
        // ========== ВАЖНО: ЗАМЕНИТЕ ЭТОТ ПУТЬ НА СВОЙ ==========
        System.setProperty("webdriver.chrome.driver", "D:\\Soft\\chromedriver-win64\\chromedriver.exe");
        // =======================================================

        WebDriver driver = new ChromeDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(15));
        driver.manage().window().maximize();
        return driver;
    }

    public static void tearDownDriver(WebDriver driver) {
        if (driver != null) {
            driver.quit();
        }
    }

    public static void printAllFullBookInfoToTerminal(WebDriver driver) {
        List<String> bookUrls = getAllBookUrls(driver);
        for (String url : bookUrls) {
            printFullBookInfoToTerminal(driver, url);
        }
    }

    public static List<String> getAllBookUrls(WebDriver driver) {
        driver.get("https://demoqa.com/books");

        List<WebElement> tableRows = driver.findElements(By.className("rt-tr"));
        List<WebElement> bookRows = tableRows.stream()
                .filter(row -> !row.getAttribute("class").contains("-padRow"))
                .skip(1)
                .collect(Collectors.toList());

        return bookRows.stream()
                .map(row -> row.findElement(By.tagName("a")).getAttribute("href"))
                .collect(Collectors.toList());
    }

    public static void printFullBookInfoToTerminal(WebDriver driver, String bookUrl) {
        driver.get(bookUrl);

        List<WebElement> labels = driver.findElements(By.xpath("//div[@class='col-md-3 col-sm-12']"));
        List<WebElement> values = driver.findElements(By.xpath("//div[@class='col-md-9 col-sm-12']"));

        for (int i = 0; i < labels.size(); i++) {
            String label = labels.get(i).getText().replace(":", "").trim();
            String value = values.get(i).getText().trim();
            System.out.println(label + ": " + value);
        }
        System.out.println();
    }
}