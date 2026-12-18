package com.demo.selenium;

import com.demo.AppServer;
import org.apache.catalina.startup.Tomcat;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

public abstract class BaseSeleniumTest {
    protected Tomcat tomcat;
    protected WebDriver driver;
    protected int port;
    protected String baseUrl;

    @BeforeClass(alwaysRun = true)
    public void setUpClass() throws Exception {
        port = Integer.getInteger("selenium.port", 8089);
        baseUrl = "http://localhost:" + port;
        tomcat = AppServer.createAndStart(port);

        boolean headless = Boolean.parseBoolean(System.getProperty("selenium.headless", "true"));
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1280,800");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(15));
    }

    @AfterClass(alwaysRun = true)
    public void tearDownClass() {
        if (driver != null) {
            driver.quit();
        }
        if (tomcat != null) {
            try {
                tomcat.stop();
                tomcat.destroy();
            } catch (Exception ignored) {
            }
        }
    }

    protected Path takeScreenshot(String name) {
        try {
            Path dir = Paths.get("target/screenshots");
            Files.createDirectories(dir);
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dest = dir.resolve(name + ".png");
            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
            return dest;
        } catch (IOException e) {
            throw new RuntimeException("Không thể lưu ảnh chụp màn hình: " + name, e);
        }
    }
}