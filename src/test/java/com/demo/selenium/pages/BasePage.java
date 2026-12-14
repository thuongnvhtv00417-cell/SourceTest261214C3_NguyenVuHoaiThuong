package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;
import java.time.Duration;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected WebElement waitVisible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected String textOf(By by) {
        return waitVisible(by).getText();
    }

    protected void type(By by, String value) {
        WebElement element = waitVisible(by);
        element.clear();
        element.sendKeys(value);
    }

    /** Click rồi đợi trang tải lại (phần tử html cũ bị stale), tránh đọc nhầm DOM cũ. */
    protected void clickAndWaitForReload(By target) {
        WebElement oldPage = driver.findElement(By.tagName("html"));
        waitVisible(target).click();
        wait.until(ExpectedConditions.stalenessOf(oldPage));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
    }

    public String currentPath() {
        return URI.create(driver.getCurrentUrl()).getPath();
    }
}
