package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ShowsPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Selenium E2E - Quản lý & Tìm kiếm Suất chiếu (/shows)")
class ShowsSeleniumTest extends BaseSeleniumTest {

    /** Mã suất chiếu động theo timestamp, khớp ^[A-Z0-9-]{3,15}$ */
    private static String uniqueCode() {
        String ts = String.valueOf(System.currentTimeMillis());
        return "MV-" + ts.substring(ts.length() - 6);
    }

    private ShowsPage loginAsAdmin() {
        new LoginPage(driver).open(BASE_URL).loginAs("admin", "Admin123");
        return new ShowsPage(driver);
    }

    @Test
    @DisplayName("TC_SE_06: Thêm suất chiếu mới -> hiển thị thông báo và dòng mới trong bảng")
    void tcSe06_createShow() {
        ShowsPage shows = loginAsAdmin();
        String code = uniqueCode();

        shows.saveShow(code, "Selenium Movie", "120000", "50", "Test");

        assertTrue(shows.successMessage().contains("Thêm suất chiếu mới thành công"));
        assertTrue(shows.hasRowWithCode(code));
        takeScreenshot("TC_SE_06_create_show");
    }

    @Test
    @DisplayName("TC_SE_07: Sửa suất chiếu -> cập nhật đúng bản ghi (không tạo mới)")
    void tcSe07_editShow() {
        ShowsPage shows = loginAsAdmin();
        String code = uniqueCode();
        shows.saveShow(code, "Before Edit", "120000", "50", "Test");
        shows.successMessage();

        shows.clickEditRow(code);
        shows.saveShow(code, "After Edit", "130000", "40", "Test");

        assertTrue(shows.successMessage().contains("Cập nhật suất chiếu thành công"));
        assertTrue(shows.rowText(code).contains("After Edit"));
        takeScreenshot("TC_SE_07_edit_show");
    }

    @Test
    @DisplayName("TC_SE_08: Xóa suất chiếu -> dòng biến mất khỏi bảng")
    void tcSe08_deleteShow() {
        ShowsPage shows = loginAsAdmin();
        String code = uniqueCode();
        shows.saveShow(code, "To Delete", "120000", "50", "Test");
        shows.successMessage();

        shows.clickDeleteRow(code);

        assertTrue(shows.successMessage().contains("Đã xóa suất chiếu thành công"));
        assertFalse(shows.hasRowWithCode(code));
        takeScreenshot("TC_SE_08_delete_show");
    }

    @Test
    @DisplayName("TC_SE_09: Tìm kiếm 'dune' chỉ hiển thị MV-002 - BUG #3, dự kiến FAIL")
    void tcSe09_searchByKeyword() {
        ShowsPage shows = loginAsAdmin();

        shows.search("dune");

        List<String> codes = shows.codesInTable();
        assertTrue(codes.contains("MV-002"), "Phải thấy MV-002 (Dune Part Two)");
        assertFalse(codes.contains("MV-001"), "Không được hiển thị MV-001 khi tìm 'dune'");
        takeScreenshot("TC_SE_09_search_dune");
    }

    @Test
    @DisplayName("TC_SE_10: Truy cập /shows khi chưa đăng nhập -> chuyển về /login (BR-SHOW-01)")
    void tcSe10_accessShowsWithoutLogin() {
        driver.get(BASE_URL + "/shows");

        assertTrue(new LoginPage(driver).currentPath().endsWith("/login"));
        takeScreenshot("TC_SE_10_shows_requires_login");
    }
}
