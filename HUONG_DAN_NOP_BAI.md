# Hướng dẫn chạy test & nộp bài (làm trên VS Code)

## 1. Chuẩn bị (chỉ làm một lần)
1. Cài **JDK 17** và **Maven 3.9+**. Kiểm tra: `java -version`, `mvn -v`.
2. Cài **Google Chrome** (Selenium cần Chrome).
3. Trong VS Code cài extension **Extension Pack for Java** (có Maven).
4. Mở thư mục repo (đã clone và đã chép đè các file trong zip).

## 2. Chạy test (theo thứ tự)
```
mvn test -Pjunit
mvn test -Ptestng -Dgroups=smoke
mvn test -Ptestng -Dtestng.suite=testng-smoke.xml
mvn test -Ptestng
mvn test -Pselenium
```
Sau mỗi lệnh, báo cáo nằm ở `target/surefire-reports/`, ảnh chụp lỗi ở `target/screenshots/`.
Lưu ý: một vài test **sẽ FAIL có chủ đích** (TC_JU_24, TC_NG_05, TC_SE_09). Đó là bug đã cài sẵn trong code, không phải lỗi của bạn. Đừng sửa `src/main`, cũng đừng sửa test cho xanh.

## 3. Điền kết quả thật vào bài
Chạy một lần sau khi đã chạy đủ các lệnh trên:
```
python tools/cap_nhat_ket_qua.py
```
Script sẽ:
- điền cột **Actual Result** và **Trạng thái** (PASS/FAIL) vào `testcase.md`;
- tạo `KET_QUA_CHAY_TEST.md` với bảng tóm tắt số TC PASS/FAIL và thông báo lỗi của từng TC fail.

Sau đó mở `testcase.md` và `KET_QUA_CHAY_TEST.md` để kiểm tra lại.

## 4. Hoàn thiện `AI_EVIDENCE.md`
Thay toàn bộ *[Prompt thực tế]* và *[Ghi rõ]* bằng nội dung bạn thật sự đã làm với AI (copy prompt từ lịch sử chat, ghi phần bạn phải sửa). Không nộp phần bạn chưa hiểu.

## 5. Đẩy lên GitHub và kiểm tra CI
```
git add .
git commit -m "Hoàn thành bài test SOF309"
git push
```
Vào tab **Actions** trên GitHub để xem 3 job (JUnit, TestNG smoke, Selenium). Job JUnit và Selenium sẽ đỏ do bug có chủ đích; job TestNG smoke phải xanh.

## 6. Đóng gói nộp LMS
- Đặt tên file: `<TenSV>_<MSSV>_SOF309_Assignment.zip`.
- Nội dung: toàn bộ source, `testcase.md`, `KET_QUA_CHAY_TEST.md`, `AI_EVIDENCE.md`, `.github/workflows/`, `tools/`, và (nếu có) thư mục `target/screenshots/` cùng `target/surefire-reports/`.
- Không cần nộp `target/tomcat.*`.

## 7. Chuẩn bị bảo vệ
Dùng bảng trong `README.md` (Yêu cầu 6). Nên mở sẵn `KET_QUA_CHAY_TEST.md` và một ảnh chụp trong `target/screenshots/` để trình bày, và giải thích 3 bug đã phát hiện.
