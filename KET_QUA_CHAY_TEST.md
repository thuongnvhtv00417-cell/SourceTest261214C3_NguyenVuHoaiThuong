# Kết quả chạy test (sinh viên chạy ngày 14/12/2026)

| Bộ test | Lệnh | Tổng TC | PASS | FAIL |
| :--- | :--- | :---: | :---: | :---: |
| JUnit 5 | `mvn test -Pjunit` | 27 | 26 | 1 (TC_JU_24 — Bug #1) |
| TestNG smoke | `mvn test -Ptestng "-Dtestng.suite=testng-smoke.xml"` | 5 | 5 | 0 |
| TestNG đầy đủ | `mvn test -Ptestng` | 11 | 10 | 1 (TC_NG_05 — Bug #2) |
| Selenium | `mvn test -Pselenium` | 10 | 9 | 1 (TC_SE_09 — Bug #3) |
| **Tổng** | | **48** | **45** | **3** |

Ghi chú: JUnit có 51 lượt chạy do các test `@ParameterizedTest` được tính theo từng giá trị.
Ảnh chụp màn hình khi fail: `target/screenshots/` (sau khi chạy lại Selenium với BaseSeleniumTest đã sửa).
