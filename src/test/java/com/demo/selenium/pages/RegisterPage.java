package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisterPage extends BasePage {

    private static final By USERNAME = By.id("username");
    private static final By EMAIL = By.id("email");
    private static final By PASSWORD = By.id("password");
    private static final By CONFIRM = By.id("confirmPassword");
    private static final By REGISTER_BUTTON = By.id("btn-register");
    private static final By ERROR_MSG = By.id("error-msg");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage open(String baseUrl) {
        driver.get(baseUrl + "/register");
        waitVisible(REGISTER_BUTTON);
        return this;
    }

    public void fillAndSubmit(String username, String email, String password, String confirm) {
        type(USERNAME, username);
        type(EMAIL, email);
        type(PASSWORD, password);
        type(CONFIRM, confirm);
        clickAndWaitForReload(REGISTER_BUTTON);
    }

    public String errorMessage() {
        return textOf(ERROR_MSG);
    }

    public String usernameValue() {
        return waitVisible(USERNAME).getAttribute("value");
    }
}
