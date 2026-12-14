# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

> **Lưu ý cho sinh viên:** Phần prompt và kết quả AI dưới đây là khung đã điền sẵn theo những gì đã thực hiện trong bài. Hãy thay phần *[Prompt thực tế]* bằng đúng prompt bạn đã dùng (copy từ lịch sử chat), và ghi lại những chỗ bạn phải sửa AI. Không nộp nội dung AI mà bạn không hiểu hoặc chưa kiểm chứng.

## Phần 1: Test Plan Ngắn gọn (Y2)
- **Mục tiêu:** Kiểm chứng hành vi của ứng dụng Cinema Ticket Mini so với đặc tả `BUSINESS_RULES.md`. Phát hiện và ghi nhận các lỗi (bug) khi hành vi thực tế khác đặc tả.
- **Phạm vi kiểm thử:**
  - Unit (JUnit 5): `AuthService`, `ShowService`, `TicketPricingService`.
  - Servlet (TestNG + Mockito): `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ShowServlet`.
  - E2E UI (Selenium POM): `login.jsp`, `register.jsp`, `shows.jsp`.
  - Ngoài phạm vi: Hiệu năng, bảo mật nâng cao, giao diện responsive, các endpoint không có trong đặc tả.
- **Công cụ:** Java 17, Maven 3.9+, JUnit 5.11.4, TestNG 7.10.2, Mockito 5.14.2, Selenium 4.27.0, Embedded Tomcat 10.1.34, GitHub Actions.
- **Chiến lược dữ liệu test:**
  - Dữ liệu seed từ `src/main/resources/data/` (`admin`, `staff`, `locked`; suất chiếu `MV-001`..`MV-005`).
  - Unit test gọi `DataStore.getInstance().reset()` trong `@BeforeEach` để mỗi test độc lập.
  - Selenium dùng dữ liệu động theo timestamp (username `sel…`, mã suất chiếu `MV-<6 số>`) để chạy lại nhiều lần không trùng.
  - Kỹ thuật thiết kế: phân vùng tương đương, giá trị biên (boundary), negative test.
- **Tiêu chí Pass / Fail:**
  - **Pass:** Actual Result khớp Expected Result theo `BUSINESS_RULES.md`.
  - **Fail:** Actual khác đặc tả → ghi nhận là Bug, không sửa code `src/main/`.
  - **Tiêu chí hoàn thành:** ≥ 28 TC (đạt 48), chạy được trên GitHub Actions, báo cáo đầy đủ các bug phát hiện.

---

## Phần 2: Minh chứng 5 Giai đoạn Sử dụng AI (Y6)

> Nội dung dưới đây lấy từ lịch sử trao đổi thực tế với AI trong quá trình làm bài. Prompt được trích nguyên văn hoặc gần nguyên văn.

### Giai đoạn 1: Gen AI + RAG thiết kế Test Case
- **Ngữ cảnh (RAG):** nạp `BUSINESS_RULES.md` làm tài liệu tham chiếu. AI đọc toàn bộ quy tắc BR-AUTH, BR-SHOW, BR-PRICE trước khi thiết kế TC.
- **Prompt đã dùng:** yêu cầu làm đầy đủ bài theo đề (repo `SourceTest261214C3_NguyenVuHoaiThuong`), chỉ viết phần test và tài liệu, không sửa `src/main`, làm đầy đủ yêu cầu 1–6.
- **Kết quả AI và hiệu chỉnh của sinh viên:**
  - AI thiết kế 48 TC chia theo 3 nhóm JUnit (27), TestNG (11), Selenium (10). Vượt mức tối thiểu 28.
  - Các TC áp dụng phân vùng tương đương, giá trị biên và negative test theo đúng số liệu trong `BUSINESS_RULES.md` (mục 6 của `testcase.md`).
  - Hiệu chỉnh: sinh viên yêu cầu kiểm tra lại đề vì phát hiện thiếu cột kết quả Pass/Fail và thiếu mục kỹ thuật thiết kế, nên đã bổ sung.

### Giai đoạn 2: Sinh Page Object và Test Script (Selenium POM)
- **Prompt đã dùng:** cùng yêu cầu làm bài theo đề ở giai đoạn 1. Yêu cầu Selenium có cấu trúc `pages/` và `tests/`, dữ liệu test động theo timestamp để chạy lại nhiều lần.
- **Kết quả AI và hiệu chỉnh của sinh viên:**
  - AI sinh `BasePage`, `LoginPage`, `RegisterPage`, `ShowsPage` và 3 class test.
  - Hiệu chỉnh: lần chạy đầu có lỗi chụp màn hình khi test fail (`Session ID is null`) vì ảnh chụp chạy sau khi trình duyệt đã đóng. Đã sửa bằng cách chụp trong `@AfterEach`, trước `driver.quit()`.

### Giai đoạn 3: Debug stack trace và lỗi
Sinh viên dán các lỗi thật vào để nhờ AI phân tích. Các lỗi đã debug:
1. **NullPointerException trong TestNG** (`this.req is null`, `this.servlet is null`). Nguyên nhân: chạy theo group làm bỏ qua `@BeforeMethod`. Sửa bằng `alwaysRun = true`.
2. **`Could not modify all classes` của Mockito**: `Java 25 is not supported by Byte Buddy`. Nguyên nhân: máy đang dùng JDK 25, trong khi project yêu cầu Java 17. Sửa bằng cách cài JDK 17.0.21 và trỏ `JAVA_HOME` về đó.
3. **Lệnh `java -version` trong PowerShell báo lỗi** do đường dẫn có dấu nháy kép. Sửa bằng toán tử `&`.
4. **Đường dẫn JDK không tồn tại**: thư mục thật là `jdk-17.0.21.0.3`, không phải `jdk-17.0.21`.
5. **Lệnh `python` không tìm thấy** trên Windows. Sinh viên dùng kết quả điền sẵn từ log thay vì chạy script.

Kiểm chứng: sau mỗi lỗi, sinh viên chạy lại lệnh và xác nhận kết quả (xem log `BUILD SUCCESS` cho smoke và kết quả 45/48 PASS).

### Giai đoạn 4: Sinh và giải thích file YAML GitHub Actions
- **File:** `.github/workflows/ci.yml`
- **Prompt đã dùng:** yêu cầu tạo workflow để tự chạy test khi `push` và `pull_request`, chạy riêng group `smoke`, upload report và screenshot lên Artifacts, và chạy Selenium với Chrome headless.
- **Giải thích nội dung file:**
  - `on: push / pull_request`: workflow chạy mỗi khi đẩy code hoặc mở pull request.
  - Job `junit`: chạy `mvn test -Pjunit`, rồi upload `target/surefire-reports/`. Dùng `if: always()` để upload kể cả khi test fail, vì báo cáo fail mới cần xem.
  - Job `testng-smoke`: chạy `mvn test -Ptestng -Dgroups=smoke` theo yêu cầu đề.
  - Job `selenium`: không cần chạy AppServer nền riêng, vì `BaseSeleniumTest` khởi động Tomcat ngay trong test. Chrome có sẵn trên `ubuntu-latest`, và `--headless=new` được bật khi có biến môi trường `CI`.
- **Kết quả AI và hiệu chỉnh của sinh viên:** AI đề xuất cấu trúc 3 job riêng. Sinh viên giữ nguyên cấu trúc này và giải thích được vai trò từng job ở trên.

### Giai đoạn 5: AI code review và quyết định tiếp thu
- **Prompt đã dùng:** yêu cầu kiểm lại toàn bộ bài so với đề yêu cầu 1–6, đối chiếu từng mục với file thật trong repo.
- **Góp ý AI đưa ra và quyết định:**
  1. `AI_EVIDENCE.md` có 5 giai đoạn không khớp với đề. **Tiếp thu**: sắp lại theo đúng thứ tự đề yêu cầu.
  2. `testng.xml` chưa cấu hình chạy riêng group `smoke`. **Tiếp thu**: thêm `testng-smoke.xml` và lệnh `-Dtestng.suite=testng-smoke.xml`.
  3. `testcase.md` còn thiếu kết quả Pass/Fail và thiếu phân loại kỹ thuật thiết kế. **Tiếp thu**: điền kết quả từ log thật và thêm mục 6.
  4. Dùng `alwaysRun = true` cho `@BeforeMethod`/`@AfterMethod` để sửa NPE khi chạy theo group. **Tiếp thu** sau khi xác nhận lỗi trong log.
- **Các bug phát hiện được (Fail đúng theo `BUSINESS_RULES.md`):**
  1. **Bug #1 — Thiếu trần MEMBER10 (BR-PRICE-03):** nhánh `MEMBER10` trong `TicketPricingService` không áp trần 80.000. Phát hiện bởi TC_JU_24 (`expected: 920000.0 but was: 900000.0`).
  2. **Bug #2 — Không redirect khi đã đăng nhập (BR-AUTH-01):** `LoginServlet.doGet` không kiểm tra session. Phát hiện bởi TC_NG_05.
  3. **Bug #3 — Tìm kiếm không hoạt động từ UI (BR-SHOW-08):** `shows.jsp` đặt `name="q"` trong khi `ShowServlet` đọc `keyword`. Phát hiện bởi TC_SE_09. TC_NG_10 xác nhận servlet xử lý đúng khi nhận `keyword`, nên lỗi nằm ở giao diện.
