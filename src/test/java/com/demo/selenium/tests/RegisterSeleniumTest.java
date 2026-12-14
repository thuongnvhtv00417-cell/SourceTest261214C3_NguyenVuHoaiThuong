package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Selenium E2E - Đăng ký (/register)")
class RegisterSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_01: Đăng ký thành công với username/email động")
    void tcSe01_registerSuccess() {
        // Dữ liệu động để chạy lại nhiều lần không bị trùng trên RAM
        String ts = String.valueOf(System.currentTimeMillis());
        String username = "sel" + ts.substring(ts.length() - 10);

        new RegisterPage(driver).open(BASE_URL)
                .fillAndSubmit(username, username + "@test.local", "Abc12345", "Abc12345");

        LoginPage login = new LoginPage(driver);
        assertTrue(login.successMessage().contains("Đăng ký thành công"));
        takeScreenshot("TC_SE_01_register_success");
    }

    @Test
    @DisplayName("TC_SE_02: Xác nhận mật khẩu không khớp -> hiển thị lỗi và giữ lại username")
    void tcSe02_confirmPasswordMismatch() {
        RegisterPage page = new RegisterPage(driver).open(BASE_URL);
        page.fillAndSubmit("mismatch_user", "mismatch@test.local", "Abc12345", "Abc99999");

        assertTrue(page.errorMessage().contains("Xác nhận mật khẩu không khớp"));
        assertEquals("mismatch_user", page.usernameValue());
        takeScreenshot("TC_SE_02_register_mismatch");
    }
}
