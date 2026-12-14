package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

public class ShowsPage extends BasePage {

    private static final By CODE = By.id("code");
    private static final By TITLE = By.id("title");
    private static final By PRICE = By.id("ticketPrice");
    private static final By SEATS = By.id("seats");
    private static final By GENRE = By.id("genre");
    private static final By SAVE_BUTTON = By.id("btn-save");
    private static final By SEARCH_INPUT = By.id("search-input");
    private static final By SEARCH_BUTTON = By.id("btn-search");
    private static final By SUCCESS_MSG = By.id("success-msg");
    private static final By ERROR_MSG = By.id("error-msg");
    private static final By WELCOME = By.id("welcome-user");
    private static final By ROWS = By.cssSelector("#show-table tbody tr");

    public ShowsPage(WebDriver driver) {
        super(driver);
    }

    public String welcomeText() {
        return textOf(WELCOME);
    }

    public void saveShow(String code, String title, String price, String seats, String genre) {
        type(CODE, code);
        type(TITLE, title);
        type(PRICE, price);
        type(SEATS, seats);
        type(GENRE, genre);
        clickAndWaitForReload(SAVE_BUTTON);
    }

    public String successMessage() {
        return textOf(SUCCESS_MSG);
    }

    public String errorMessage() {
        return textOf(ERROR_MSG);
    }

    public void search(String keyword) {
        type(SEARCH_INPUT, keyword);
        clickAndWaitForReload(SEARCH_BUTTON);
    }

    public List<String> codesInTable() {
        List<String> codes = new ArrayList<>();
        for (WebElement row : driver.findElements(ROWS)) {
            codes.add(row.getAttribute("data-show-code"));
        }
        return codes;
    }

    public boolean hasRowWithCode(String code) {
        return driver.findElements(rowLocator(code)).size() > 0;
    }

    public String rowText(String code) {
        return waitVisible(rowLocator(code)).getText();
    }

    public void clickEditRow(String code) {
        waitVisible(rowLocator(code)).findElement(By.cssSelector("button[id^='btn-edit-']")).click();
    }

    public void clickDeleteRow(String code) {
        waitVisible(rowLocator(code));
        clickAndWaitForReload(By.cssSelector("tr[data-show-code='" + code + "'] button.btn-danger"));
    }

    private By rowLocator(String code) {
        return By.cssSelector("tr[data-show-code='" + code + "']");
    }
}
