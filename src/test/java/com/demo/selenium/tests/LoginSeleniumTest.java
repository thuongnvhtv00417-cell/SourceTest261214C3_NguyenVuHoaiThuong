package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ShowsPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Selenium E2E - Đăng nhập (/login)")
class LoginSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_03: Đăng nhập admin thành công -> chuyển sang /shows")
    void tcSe03_loginSuccess() {
        new LoginPage(driver).open(BASE_URL).loginAs("admin", "Admin123");

        ShowsPage shows = new ShowsPage(driver);
        assertTrue(shows.welcomeText().contains("admin"));
        assertTrue(shows.currentPath().endsWith("/shows"));
        takeScreenshot("TC_SE_03_login_success");
    }

    @Test
    @DisplayName("TC_SE_04: Sai mật khẩu -> hiển thị lỗi tại #error-msg")
    void tcSe04_wrongPassword() {
        LoginPage login = new LoginPage(driver).open(BASE_URL);
        login.loginAs("admin", "Wrong123");

        assertTrue(login.errorMessage().contains("không đúng"));
        takeScreenshot("TC_SE_04_login_wrong_password");
    }

    @Test
    @DisplayName("TC_SE_05: Tài khoản bị khóa -> hiển thị thông báo bị khóa")
    void tcSe05_lockedAccount() {
        LoginPage login = new LoginPage(driver).open(BASE_URL);
        login.loginAs("locked", "Locked123");

        assertTrue(login.errorMessage().contains("bị khóa"));
        takeScreenshot("TC_SE_05_login_locked");
    }
}
