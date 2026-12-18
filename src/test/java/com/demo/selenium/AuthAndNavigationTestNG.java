package com.demo.selenium;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import com.demo.selenium.pages.ServicesPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class AuthAndNavigationTestNG extends BaseSeleniumTest {

    @Test
    public void unauthenticatedServicesAccessRedirectsToLogin() {
        ServicesPage servicesPage = new ServicesPage(driver, baseUrl);
        servicesPage.open();
        takeScreenshot("unauthenticated_services");
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"));
    }

    @Test
    public void navigateFromLoginToRegisterAndBack() {
        LoginPage loginPage = new LoginPage(driver, baseUrl);
        loginPage.open();
        loginPage.clickRegisterLink();
        takeScreenshot("navigate_to_register");
        Assert.assertTrue(driver.getCurrentUrl().contains("/register"));

        RegisterPage registerPage = new RegisterPage(driver, baseUrl);
        registerPage.clickLoginLink();
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"));
    }

    @Test
    public void registerMismatchPasswordShowsError() {
        RegisterPage registerPage = new RegisterPage(driver, baseUrl);
        registerPage.open();
        registerPage.registerAccount("bn_test01", "bn01@clinic.vn", "Pass1234", "Pass9999");
        takeScreenshot("register_mismatch_password");
        Assert.assertTrue(registerPage.isErrorDisplayed());
    }

    @Test
    public void loginWithInvalidCredentialsShowsError() {
        LoginPage loginPage = new LoginPage(driver, baseUrl);
        loginPage.open();
        loginPage.loginAs("admin", "SaiMatKhau");
        takeScreenshot("login_invalid");
        Assert.assertTrue(loginPage.isErrorDisplayed());
    }
}