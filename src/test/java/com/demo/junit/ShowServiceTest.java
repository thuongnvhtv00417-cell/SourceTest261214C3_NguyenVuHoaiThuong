package com.demo.junit;

import com.demo.model.MovieShow;
import com.demo.repository.DataStore;
import com.demo.service.ShowService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ShowService - Unit test (JUnit 5)")
class ShowServiceTest {

    private ShowService showService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        showService = new ShowService();
    }

    @Test
    @DisplayName("TC_JU_12: Tạo suất chiếu chuẩn hóa code (trim + upper) và trim title/genre")
    void tcJu12_createNormalizesFields() {
        MovieShow show = showService.create("  mv-010 ", "  Test Movie  ", 120000, 50, "  Drama ");
        assertTrue(show.getId() > 0);
        assertEquals("MV-010", show.getCode());
        assertEquals("Test Movie", show.getTitle());
        assertEquals("Drama", show.getGenre());
    }

    @ParameterizedTest(name = "TC_JU_13: code không hợp lệ [{0}]")
    @ValueSource(strings = {"AB", "MV_01", "MV 01", "ABCDEFGHIJKLMNOPQ"})
    void tcJu13_invalidCodeRejected(String code) {
        assertThrows(IllegalArgumentException.class,
                () -> showService.create(code, "Test Movie", 120000, 50, "Drama"));
    }

    @Test
    @DisplayName("TC_JU_14: Code trùng (không phân biệt hoa/thường) bị từ chối")
    void tcJu14_duplicateCodeRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> showService.create("mv-001", "Another", 120000, 50, "Drama"));
        assertEquals("Mã suất chiếu đã tồn tại", ex.getMessage());
    }

    @ParameterizedTest(name = "TC_JU_15: giá/ghế ngoài miền [price={0}, seats={1}]")
    @CsvSource({"0,50", "5000001,50", "95000,-1", "95000,501"})
    void tcJu15_priceOrSeatsOutOfRange(double price, int seats) {
        assertThrows(IllegalArgumentException.class,
                () -> showService.create("MV-150", "Invalid Case", price, seats, "Test"));
    }

    @Test
    @DisplayName("TC_JU_16: Biên hợp lệ: giá 0.01, giá 5.000.000, ghế 0 và 500")
    void tcJu16_validBoundaries() {
        MovieShow max = showService.create("MV-101", "Boundary Max", 5_000_000, 500, "Test");
        MovieShow min = showService.create("MV-102", "Boundary Min", 0.01, 0, "Test");
        assertEquals(500, max.getSeats());
        assertEquals(0, min.getSeats());
    }

    @Test
    @DisplayName("TC_JU_17: Update với ID không tồn tại ném IllegalArgumentException")
    void tcJu17_updateNotFound() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> showService.update(999, "MV-999", "Ghost", 100000, 10, "Test"));
        assertEquals("Không tìm thấy suất chiếu với ID: 999", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_18: Update giữ nguyên code của chính bản ghi không báo trùng")
    void tcJu18_updateKeepsOwnCode() {
        MovieShow updated = showService.update(1, "mv-001", "Mai 2024 Remaster", 95000, 120, "Romance");
        assertEquals("MV-001", updated.getCode());
        assertEquals("Mai 2024 Remaster", updated.getTitle());
    }

    @Test
    @DisplayName("TC_JU_19: Tìm kiếm không phân biệt hoa/thường; keyword rỗng trả về toàn bộ")
    void tcJu19_searchCaseInsensitiveAndBlank() {
        List<MovieShow> found = showService.search("DUNE");
        assertEquals(1, found.size());
        assertEquals("MV-002", found.get(0).getCode());
        assertEquals(5, showService.search("   ").size());
    }
}
