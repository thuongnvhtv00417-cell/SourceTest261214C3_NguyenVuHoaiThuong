package com.demo.junit;

import com.demo.service.TicketPricingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TicketPricingService - Unit test (JUnit 5)")
class TicketPricingServiceTest {

    private TicketPricingService pricing;

    @BeforeEach
    void setUp() {
        pricing = new TicketPricingService();
    }

    @ParameterizedTest(name = "TC_JU_20: bulk discount [giá 100000 x {1} vé] -> {2}")
    @CsvSource({"100000,3,300000", "100000,4,360000", "100000,7,630000", "100000,8,680000"})
    void tcJu20_bulkDiscountTiers(double price, int qty, double expected) {
        assertEquals(expected, pricing.calculateTotal(price, qty, null), 0.0);
    }

    @Test
    @DisplayName("TC_JU_20b: Promo rỗng/khoảng trắng không áp dụng giảm thêm")
    void tcJu20b_blankPromoNoExtraDiscount() {
        assertEquals(300000.0, pricing.calculateTotal(100000, 3, "   "), 0.0);
    }

    @ParameterizedTest(name = "TC_JU_21: POPCORN20 [giá {0} x {1}, mã {2}] -> {3}")
    @CsvSource({
            "200000,2,POPCORN20,320000",   // đúng ngưỡng 400.000
            "199999,2,POPCORN20,399998",   // dưới ngưỡng, không giảm
            "200000,2,popcorn20,320000"    // mã không phân biệt hoa/thường
    })
    void tcJu21_popcornThreshold(double price, int qty, String promo, double expected) {
        assertEquals(expected, pricing.calculateTotal(price, qty, promo), 0.0);
    }

    @Test
    @DisplayName("TC_JU_22: POPCORN20 bị chặn trần 150.000")
    void tcJu22_popcornCap() {
        // afterBulk = 1.000.000 -> 20% = 200.000 nhưng trần 150.000 -> 850.000
        assertEquals(850000.0, pricing.calculateTotal(500000, 2, "POPCORN20"), 0.0);
    }

    @ParameterizedTest(name = "TC_JU_23: MEMBER10 ngưỡng [giá {0} x {1}] -> {2}")
    @CsvSource({
            "100000,1,100000",   // dưới ngưỡng 200.000, không giảm
            "100000,2,180000"    // đúng ngưỡng 200.000 -> giảm 20.000
    })
    void tcJu23_memberThreshold(double price, int qty, double expected) {
        assertEquals(expected, pricing.calculateTotal(price, qty, "MEMBER10"), 0.0);
    }

    @Test
    @DisplayName("TC_JU_24: MEMBER10 bị chặn trần 80.000 (BUG #1 - dự kiến FAIL)")
    void tcJu24_memberCap() {
        // afterBulk = 1.000.000 -> 10% = 100.000 nhưng trần 80.000 -> 920.000
        assertEquals(920000.0, pricing.calculateTotal(500000, 2, "MEMBER10"), 0.0);
    }

    @Test
    @DisplayName("TC_JU_25: Mã khuyến mãi không tồn tại ném IllegalArgumentException")
    void tcJu25_invalidPromoCode() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> pricing.calculateTotal(100000, 2, "FAKE"));
        assertEquals("Mã khuyến mãi không hợp lệ", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_26: Đầu vào không hợp lệ (giá <= 0, số lượng < 1) ném IllegalArgumentException")
    void tcJu26_invalidInput() {
        assertThrows(IllegalArgumentException.class, () -> pricing.calculateTotal(0, 1, null));
        assertThrows(IllegalArgumentException.class, () -> pricing.calculateTotal(100000, 0, null));
    }
}
