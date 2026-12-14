# Danh sách Test Case — Cinema Ticket Mini (SOF309)

> Cột **Actual Result** và **Trạng thái** phải được điền từ kết quả chạy thực tế (`mvn test ...`). Các dòng ghi "Dự kiến FAIL" là suy đoán từ đọc code, cần xác nhận khi chạy.

## 1. Bảng tổng hợp
| Bộ kiểm thử | Số lượng yêu cầu | Số lượng thực hiện | Ghi chú |
| :--- | :---: | :---: | :--- |
| JUnit 5 (`com.demo.junit`) | ≥ 12 | 27 | Service & phân vùng / giá trị biên |
| TestNG (`com.demo.testng`) | ≥ 8 (≥ 3 `smoke`) | 11 (5 `smoke`) | Servlet + Mockito |
| Selenium POM (`com.demo.selenium`) | ≥ 8 | 10 | E2E UI (Register 2, Login 3, Shows 5) + screenshot |
| **Tổng cộng** | **≥ 28** | **48** | |

Ghi chú: một dòng là một test method. Test có `@ParameterizedTest` / `@ValueSource` được tính là 1 TC (xem cột Điều kiện để biết các giá trị).

---

## 2. JUnit 5 Test Cases (`AuthService`, `ShowService`, `TicketPricingService`)
| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Đăng nhập admin hợp lệ | `admin` / `Admin123` | Trả về `User` role `ADMIN` | Khớp expected | PASS |
| TC_JU_02 | Sai thông tin đăng nhập | `admin/WrongPass1`, `unknown/Admin123`, `admin/admin123` | Trả về `null` | Khớp expected | PASS |
| TC_JU_03 | Tài khoản bị khóa | `locked` / `Locked123` | Ném `IllegalStateException("Tài khoản đã bị khóa")` | Khớp expected | PASS |
| TC_JU_04 | Username/password null hoặc rỗng | `null`, `""`, `"   "` | Trả về `null` | Khớp expected | PASS |
| TC_JU_05 | Phân vùng mật khẩu hợp lệ / không hợp lệ | Hợp lệ: `Abc123`, `abcdef1`, `123abc`. Không hợp lệ: `Abc12`, `abcdef`, `123456`, `abc 123`, `ab c12` | `isValidPassword` trả `true` / `false` tương ứng | Khớp expected | PASS |
| TC_JU_06 | Biên độ dài mật khẩu | 32 ký tự (`a1` + 30 `b`), 33 ký tự, `null` | 32 → true, 33 → false, null → false | Khớp expected | PASS |
| TC_JU_07 | Đăng ký hợp lệ | `newuser01`, `newuser01@test.local`, `Abc12345` x2 | `role=USER`, `active=true`, id > 0 | Khớp expected | PASS |
| TC_JU_08 | Username không hợp lệ | `ab`, `bad-name`, `has space`, `toolongusername_1234567` | Ném `IllegalArgumentException` | Khớp expected | PASS |
| TC_JU_09 | Username trùng không phân biệt hoa thường | `ADMIN` | Ném IAE "Tên đăng nhập đã tồn tại" | Khớp expected | PASS |
| TC_JU_10 | Email trùng không phân biệt hoa thường | `ADMIN@cinema.local` | Ném IAE "Email đã được sử dụng" | Khớp expected | PASS |
| TC_JU_11 | Xác nhận mật khẩu không khớp | `Abc12345` / `Abc99999` | Ném IAE "Xác nhận mật khẩu không khớp" | Khớp expected | PASS |
| TC_JU_12 | Tạo suất chiếu chuẩn hóa dữ liệu | code `"  mv-010 "`, title `"  Test Movie  "`, genre `"  Drama "` | code `MV-010`, title `Test Movie`, genre `Drama` | Khớp expected | PASS |
| TC_JU_13 | Code không hợp lệ (phân vùng) | `AB`, `MV_01`, `MV 01`, 17 ký tự | Ném IAE | Khớp expected | PASS |
| TC_JU_14 | Code trùng | `mv-001` | Ném IAE "Mã suất chiếu đã tồn tại" | Khớp expected | PASS |
| TC_JU_15 | Giá/ghế ngoài miền | (0, 50), (5000001, 50), (95000, -1), (95000, 501) | Ném IAE | Khớp expected | PASS |
| TC_JU_16 | Biên hợp lệ | Giá 5.000.000 & ghế 500; giá 0.01 & ghế 0 | Tạo thành công | Khớp expected | PASS |
| TC_JU_17 | Update ID không tồn tại | `update(999, ...)` | Ném IAE "Không tìm thấy suất chiếu với ID: 999" | Khớp expected | PASS |
| TC_JU_18 | Update giữ nguyên code của chính nó | `update(1, "mv-001", ...)` | Không báo trùng, code `MV-001` | Khớp expected | PASS |
| TC_JU_19 | Tìm kiếm không phân biệt hoa thường / keyword rỗng | `DUNE` → 1 kết quả `MV-002`; `"   "` → 5 kết quả | Đúng số lượng | Khớp expected | PASS |
| TC_JU_20 | Giảm giá theo số lượng (bậc 3/4/7/8 vé) | Giá 100.000 × 3, 4, 7, 8 vé | 300.000 / 360.000 / 630.000 / 680.000 | Khớp expected | PASS |
| TC_JU_20b | Promo rỗng không giảm thêm | Giá 100.000 × 3, promo `"   "` | 300.000 | Khớp expected | PASS |
| TC_JU_21 | POPCORN20 đúng/dưới ngưỡng 400.000, không phân biệt hoa thường | (200.000 × 2, POPCORN20), (199.999 × 2, POPCORN20), (200.000 × 2, popcorn20) | 320.000 / 399.998 / 320.000 | Khớp expected | PASS |
| TC_JU_22 | POPCORN20 bị chặn trần 150.000 | 500.000 × 2, POPCORN20 | 850.000 | Khớp expected | PASS |
| TC_JU_23 | MEMBER10 đúng/dưới ngưỡng 200.000 | (100.000 × 1), (100.000 × 2) với MEMBER10 | 100.000 / 180.000 | Khớp expected | PASS |
| TC_JU_24 | MEMBER10 bị chặn trần 80.000 | 500.000 × 2, MEMBER10 | **920.000** (theo BR-PRICE-03) | expected: <920000.0> but was: <900000.0> | FAIL — **Bug #1** |
| TC_JU_25 | Mã khuyến mãi không tồn tại | `FAKE` | Ném IAE "Mã khuyến mãi không hợp lệ" | Khớp expected | PASS |
| TC_JU_26 | Đầu vào không hợp lệ | giá 0 (qty 1); qty 0 (giá 100.000) | Ném IAE | Khớp expected | PASS |

---

## 3. TestNG Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ShowServlet`)
| ID | Group | Tên Test Case | Điều kiện / Mock | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_NG_01 | `smoke` | `LoginServlet.doGet` khi chưa đăng nhập | Không mock session | Forward `/WEB-INF/views/login.jsp` | Khớp expected | PASS |
| TC_NG_02 | `smoke` | `LoginServlet.doPost` đúng thông tin | `authService.login` trả `admin` | `session.currentUser` được set, redirect `/shows` | Khớp expected | PASS |
| TC_NG_03 | regression | `LoginServlet.doPost` sai mật khẩu | `login` trả `null` | `error` = "Tên đăng nhập hoặc mật khẩu không đúng", forward login.jsp | Khớp expected | PASS |
| TC_NG_04 | regression | `LoginServlet.doPost` tài khoản bị khóa | `login` ném ISE | `error` = "Tài khoản đã bị khóa" | Khớp expected | PASS |
| TC_NG_05 | regression | `LoginServlet.doGet` khi đã đăng nhập | `session.currentUser != null` | Redirect `/shows` (BR-AUTH-01) | Wanted but not invoked: resp.sendRedirect("/shows"); zero interactions (BUG #2) | FAIL |
| TC_NG_06 | `smoke` | `RegisterServlet.doPost` hợp lệ | `register` hợp lệ | `success` được set, forward login.jsp | Khớp expected | PASS |
| TC_NG_07 | regression | `RegisterServlet.doPost` mật khẩu lỗi | `register` ném IAE | `error` set, giữ `username`, forward register.jsp | Khớp expected | PASS |
| TC_NG_08 | `smoke` | `LogoutServlet.doGet` có session | `getSession(false)` trả session | `invalidate()`, redirect `/login` | Khớp expected | PASS |
| TC_NG_09 | `smoke` | `ShowServlet.doGet` chưa đăng nhập | `getSession(false)` = null | Redirect `/login`, không gọi `findAll`/`search` (BR-SHOW-01) | Khớp expected | PASS |
| TC_NG_10 | regression | `ShowServlet.doGet` có `keyword=dune` | Đã đăng nhập, `search("dune")` | Gọi `search("dune")`, forward shows.jsp | Khớp expected | PASS |
| TC_NG_11 | regression | `ShowServlet.doPost` giá vé không phải số | `ticketPrice="abc"` | `error` = "Giá vé và số ghế phải là số hợp lệ", không gọi `create` | Khớp expected | PASS |

---

## 4. Selenium POM Test Cases (`login.jsp`, `register.jsp`, `shows.jsp`)
| ID | Tên Test Case | Các bước thực hiện | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Đăng ký thành công (dữ liệu động) | Mở `/register`, nhập username `sel<10 số timestamp>`, email, `Abc12345` x2, bấm `#btn-register` | `#success-msg` chứa "Đăng ký thành công" trên trang login | Khớp expected | PASS |
| TC_SE_02 | Xác nhận mật khẩu không khớp | Nhập `mismatch_user`, mật khẩu `Abc12345`, xác nhận `Abc99999` | `#error-msg` chứa "không khớp"; `#username` vẫn `mismatch_user` | Khớp expected | PASS |
| TC_SE_03 | Đăng nhập admin thành công | `/login`, `admin` / `Admin123`, bấm `#btn-login` | Chuyển `/shows`, `#welcome-user` chứa `admin` | Khớp expected | PASS |
| TC_SE_04 | Sai mật khẩu | `admin` / `Wrong123` | `#error-msg` chứa "không đúng" | Khớp expected | PASS |
| TC_SE_05 | Tài khoản bị khóa | `locked` / `Locked123` | `#error-msg` chứa "bị khóa" | Khớp expected | PASS |
| TC_SE_06 | Thêm suất chiếu mới | Đăng nhập, điền form với mã `MV-<6 số timestamp>`, bấm `#btn-save` | `#success-msg` "Thêm suất chiếu mới thành công", có dòng mới trong bảng | Khớp expected | PASS |
| TC_SE_07 | Sửa suất chiếu | Thêm rồi bấm `#btn-edit-{id}`, đổi tên phim "After Edit", lưu | "Cập nhật suất chiếu thành công", dòng cập nhật đúng, không tạo bản ghi mới | Khớp expected | PASS |
| TC_SE_08 | Xóa suất chiếu | Thêm rồi bấm `#btn-delete-{id}` | "Đã xóa suất chiếu thành công", dòng biến mất | Khớp expected | PASS |
| TC_SE_09 | Tìm kiếm theo từ khóa | Nhập `dune` vào `#search-input`, bấm `#btn-search` | Chỉ hiển thị `MV-002`, không có `MV-001` | MV-001 vẫn hiển thị khi tìm 'dune' (expected: false, actual: true) (BUG #3) | FAIL |
| TC_SE_10 | Truy cập /shows khi chưa đăng nhập | `driver.get("/shows")` | Chuyển về `/login` (BR-SHOW-01) | Khớp expected | PASS |

---

## 5. Bug đã phát hiện (theo `BUSINESS_RULES.md`)
| Bug | Vị trí | Mô tả | Test phát hiện |
| :--- | :--- | :--- | :--- |
| #1 | `TicketPricingService` (nhánh MEMBER10) | Không áp dụng trần 80.000 VNĐ | TC_JU_24 |
| #2 | `LoginServlet.doGet` | Không redirect `/shows` khi đã đăng nhập | TC_NG_05 |
| #3 | `shows.jsp` (`#search-input`) | Gửi `name="q"` nhưng `ShowServlet` đọc `keyword`, nên tìm kiếm không hoạt động từ UI | TC_SE_09 |

---

## 6. Kỹ thuật thiết kế Test Case (phân vùng tương đương, giá trị biên, negative test)

Các TC được thiết kế từ `BUSINESS_RULES.md` theo ba kỹ thuật. Một TC có thể thuộc nhiều kỹ thuật.

| Kỹ thuật | Mục tiêu | Các TC tiêu biểu |
| :--- | :--- | :--- |
| **Phân vùng tương đương (EP)** | Chia input thành các nhóm hợp lệ / không hợp lệ, chọn một đại diện mỗi nhóm | TC_JU_01, TC_JU_05, TC_JU_13 (code), TC_JU_20 (bậc giảm giá 0%/10%/15%), TC_JU_19 (tìm kiếm), TC_NG_01, TC_NG_09, TC_SE_03, TC_SE_04 |
| **Giá trị biên (BVA)** | Thử các giá trị ngay trên, ngay dưới ngưỡng | TC_JU_06 (mật khẩu 32/33 ký tự), TC_JU_15 (giá 0 / 5.000.001, ghế -1 / 501), TC_JU_16 (giá 5.000.000, ghế 0 và 500), TC_JU_21 (POPCORN20 tại 399.998 / 400.000), TC_JU_23 (MEMBER10 tại 100.000 / 200.000), TC_JU_22 (trần 150.000), TC_JU_24 (trần 80.000) |
| **Negative test** | Input sai, thiếu, bị khóa hoặc chưa đăng nhập phải bị từ chối đúng cách | TC_JU_02, TC_JU_03, TC_JU_04, TC_JU_08, TC_JU_09, TC_JU_10, TC_JU_11, TC_JU_14, TC_JU_17, TC_JU_25, TC_JU_26, TC_NG_03, TC_NG_04, TC_NG_07, TC_NG_09, TC_NG_11, TC_SE_02, TC_SE_04, TC_SE_05, TC_SE_10 |

Quy tắc phân vùng/biên lấy trực tiếp từ `BUSINESS_RULES.md`: BR-AUTH-03 (username 3–20 ký tự, email, mật khẩu 6–32 ký tự), BR-SHOW-02..05 (mã 3–15 ký tự, giá 0 < x ≤ 5.000.000, ghế 0–500), BR-PRICE-02..03 (bậc giảm giá 1–3 / 4–7 / ≥8 vé, ngưỡng và trần của POPCORN20 và MEMBER10).
