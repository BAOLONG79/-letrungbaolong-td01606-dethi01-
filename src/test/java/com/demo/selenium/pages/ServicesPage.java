package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class ServicesPage {
    private final WebDriver driver;
    private final String baseUrl;

    private final By welcomeUser = By.id("welcome-user");
    private final By logoutButton = By.id("btn-logout");
    private final By errorMessage = By.id("error-msg");
    private final By successMessage = By.id("success-msg");

    private final By serviceIdHidden = By.id("service-id");
    private final By codeInput = By.id("code");
    private final By nameInput = By.id("name");
    private final By feeInput = By.id("fee");
    private final By quotaInput = By.id("quota");
    private final By departmentInput = By.id("department");
    private final By saveButton = By.id("btn-save");
    private final By resetButton = By.id("btn-reset");

    private final By searchInput = By.id("search-input");
    private final By searchButton = By.id("btn-search");
    private final By serviceRows = By.cssSelector("#service-table tbody tr");

    public ServicesPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
    }

    public void open() {
        driver.get(baseUrl + "/services");
    }

    public String getWelcomeText() {
        return driver.findElement(welcomeUser).getText().trim();
    }

    public void clickLogout() {
        driver.findElement(logoutButton).click();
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

    public String getHiddenServiceId() {
        return driver.findElement(serviceIdHidden).getAttribute("value");
    }

    public void fillServiceForm(String code, String name, String fee, String quota, String department) {
        setField(codeInput, code);
        setField(nameInput, name);
        setField(feeInput, fee);
        setField(quotaInput, quota);
        setField(departmentInput, department);
    }

    public void saveService() {
        driver.findElement(saveButton).click();
    }

    public void resetForm() {
        driver.findElement(resetButton).click();
    }

    public void search(String keyword) {
        setField(searchInput, keyword);
        driver.findElement(searchButton).click();
    }

    public int getRowCount() {
        return driver.findElements(serviceRows).size();
    }

    public boolean hasServiceWithCode(String code) {
        return !driver.findElements(By.cssSelector("#service-table tbody tr[data-service-code='" + code + "']"))
                .isEmpty();
    }

    public void clickEditByServiceId(int id) {
        driver.findElement(By.id("btn-edit-" + id)).click();
    }

    public void clickDeleteByServiceId(int id) {
        driver.findElement(By.id("btn-delete-" + id)).click();
    }

    public List<WebElement> getRows() {
        return driver.findElements(serviceRows);
    }

    private void setField(By locator, String value) {
        WebElement el = driver.findElement(locator);
        el.clear();
        if (value != null) {
            el.sendKeys(value);
        }
    }
}