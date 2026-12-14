package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By USERNAME = By.id("username");
    private static final By PASSWORD = By.id("password");
    private static final By LOGIN_BUTTON = By.id("btn-login");
    private static final By ERROR_MSG = By.id("error-msg");
    private static final By SUCCESS_MSG = By.id("success-msg");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open(String baseUrl) {
        driver.get(baseUrl + "/login");
        waitVisible(LOGIN_BUTTON);
        return this;
    }

    public void loginAs(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        clickAndWaitForReload(LOGIN_BUTTON);
    }

    public String errorMessage() {
        return textOf(ERROR_MSG);
    }

    public String successMessage() {
        return textOf(SUCCESS_MSG);
    }
}
