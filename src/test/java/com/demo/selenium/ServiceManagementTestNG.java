package com.demo.selenium;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ServicesPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ServiceManagementTestNG extends BaseSeleniumTest {

    private void loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver, baseUrl);
        loginPage.open();
        loginPage.loginAs("admin", "Admin123");
    }

    @Test
    public void loginSuccessOpensServicesPageAndLogoutReturnsToLogin() {
        loginAsAdmin();
        takeScreenshot("services_after_login");
        Assert.assertTrue(driver.getCurrentUrl().contains("/services"));

        ServicesPage servicesPage = new ServicesPage(driver, baseUrl);
        Assert.assertTrue(servicesPage.getWelcomeText().contains("admin"));

        servicesPage.clickLogout();
        takeScreenshot("after_logout");
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"));
    }

    @Test
    public void createAndSearchServiceFlow() {
        loginAsAdmin();
        ServicesPage servicesPage = new ServicesPage(driver, baseUrl);
        servicesPage.fillServiceForm("DV-901", "Siêu âm tổng quát", "350000", "25", "Chẩn đoán hình ảnh");
        servicesPage.saveService();
        takeScreenshot("service_created");
        Assert.assertTrue(servicesPage.isSuccessDisplayed());
        Assert.assertTrue(servicesPage.hasServiceWithCode("DV-901"));

        servicesPage.search("DV-901");
        takeScreenshot("service_searched");
        Assert.assertTrue(servicesPage.hasServiceWithCode("DV-901"));
    }

    @Test
    public void resetFormClearsInputs() {
        loginAsAdmin();
        ServicesPage servicesPage = new ServicesPage(driver, baseUrl);
        servicesPage.fillServiceForm("DV-999", "Test Reset", "100000", "10", "Nội khoa");
        servicesPage.resetForm();
        takeScreenshot("service_form_reset");
        Assert.assertEquals(servicesPage.getHiddenServiceId(), "");
    }

    @Test
    public void editServiceSubmitsServiceIdParameterSeededBug() {
        loginAsAdmin();
        ServicesPage servicesPage = new ServicesPage(driver, baseUrl);
        servicesPage.clickEditByServiceId(1);
        Assert.assertEquals(servicesPage.getHiddenServiceId(), "1");
        servicesPage.saveService();
        takeScreenshot("edit_service_seeded_bug");
        // Seeded bug #3: form gửi name="serviceId" nhưng ServiceServlet.doPost đọc
        // req.getParameter("id")
        Assert.assertTrue(servicesPage.isErrorDisplayed() || !servicesPage.isSuccessDisplayed());
    }
}