package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class LoginPage {
    private final WebDriver driver;
    private final String baseUrl;

    private final By usernameInput = By.id("username");
    private final By passwordInput = By.id("password");
    private final By loginButton = By.id("btn-login");
    private final By errorMessage = By.id("error-msg");
    private final By successMessage = By.id("success-msg");
    private final By registerLink = By.id("link-register");

    public LoginPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
    }

    public void open() {
        driver.get(baseUrl + "/login");
    }

    public void enterUsername(String username) {
        WebElement el = driver.findElement(usernameInput);
        el.clear();
        el.sendKeys(username);
    }

    public void enterPassword(String password) {
        WebElement el = driver.findElement(passwordInput);
        el.clear();
        el.sendKeys(password);
    }

    public void clickLogin() {
        driver.findElement(loginButton).click();
    }

    public void loginAs(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    public void clickRegisterLink() {
        driver.findElement(registerLink).click();
    }

    public boolean isErrorDisplayed() {
        return !driver.findElements(errorMessage).isEmpty() && driver.findElement(errorMessage).isDisplayed();
    }

    public String getErrorText() {
        return driver.findElement(errorMessage).getText().trim();
    }

    public boolean isSuccessDisplayed() {
        return !driver.findElements(successMessage).isEmpty() && driver.findElement(successMessage).isDisplayed();
    }

    public String getSuccessText() {
        return driver.findElement(successMessage).getText().trim();
    }
}