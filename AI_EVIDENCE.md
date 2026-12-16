# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

## Phần 1: Test Plan Ngắn gọn (Y2)
- **Phạm vi kiểm thử:**
  - JUnit 5 (`com.demo.junit`): `AuthService`, `ClinicService`, `BillingService` (12 test cases, 11 Pass / 1 Fail do seeded bug `BHYT20`).
  - TestNG + Mockito (`com.demo.testng`): `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ServiceServlet` (8 test cases / 16 test methods, 4 `smoke`, 15/16 pass / 1 fail do seeded bug `ServiceServlet.doPost` thiếu auth).
  - Selenium POM (`com.demo.selenium`): E2E UI + chụp ảnh màn hình trên `login.jsp`, `register.jsp`, `services.jsp` (`AuthAndNavigationTestNG`, `ServiceManagementTestNG`, `BaseSeleniumTest`, `LoginPage`, `RegisterPage`, `ServicesPage` — chạy 8 test: 5 Pass, 3 Fail, 0 Error, 0 Skip).
- **Môi trường:** Java 17, Maven (Surefire), Embedded Tomcat 10.1.34 (chạy trên cổng `8089`), Selenium WebDriver với ChromeDriver (hỗ trợ cả headless mặc định và `-Dselenium.headless=false` để hiển thị trình duyệt), ảnh chụp lưu tại `target/screenshots/`, báo cáo tại `target/surefire-reports/`.
- **Tiêu chí hoàn thành:** Đạt ≥ 28 Test Case thực hiện (`12 + 8 + 8 = 28`), lưu ảnh chụp màn hình và báo cáo kết quả vào `testcase.md` / `AI_EVIDENCE.md`, giữ nguyên toàn bộ mã nguồn nghiệp vụ trong `src/main/`, và kiểm tra cấu hình CI/CD của repository.

---

## Phần 2: Minh chứng 5 Giai đoạn Sử dụng AI (Y6)

### Giai đoạn 1: Phân tích `BUSINESS_RULES.md` & Thiết kế Test Case
- **Prompt đã dùng:** Yêu cầu AI phân tích `BUSINESS_RULES.md` và lập bảng danh sách test case (`testcase.md`) cho JUnit 5, TestNG + Mockito, và Selenium POM theo các quy tắc nghiệp vụ của Clinic Schedule Mini.
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI hỗ trợ ánh xạ các quy tắc nghiệp vụ sang danh sách test case theo từng bộ kiểm thử và cập nhật trạng thái thực tế vào `testcase.md`.
  - Sinh viên rà soát lại các cột `Actual Result` và `Trạng thái` cho sát với log chạy thật, dọn sạch các ký hiệu trích dẫn/nháp không thuộc tài liệu Markdown, và đối chiếu 3 test fail của Selenium từ `target/surefire-reports/testng-failed.xml`.

### Giai đoạn 2: Sinh code JUnit 5 (Service & Biên)
- **Prompt đã dùng:** Yêu cầu AI viết bộ test JUnit 5 kiểm thử `AuthService`, `ClinicService`, và `BillingService` bao gồm phân vùng tương đương, giá trị biên và các mã ưu đãi/bảo hiểm.
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI sinh các test case kiểm thử luồng nghiệp vụ, chuẩn hóa dữ liệu, giá trị biên và mã giảm giá/bảo hiểm (`BHYT20`, `VIPCARE`).
  - Sinh viên kiểm tra lại các ca biên và giữ nguyên code trong `src/main/`, ghi nhận đúng 11/12 case Pass và 1 case Fail do seeded bug `BHYT20` (`calculateBillAppliesBhyt20BasedOnAfterBulkAndCap`).

### Giai đoạn 3: Sinh code TestNG + Mockito (Servlet & `smoke`)
- **Prompt đã dùng:** Yêu cầu AI viết bộ test TestNG + Mockito cho `LoginServlet`, `RegisterServlet`, `LogoutServlet`, và `ServiceServlet`, có gắn nhóm `smoke` và `regression`.
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI tạo test mock `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher` và các service liên quan, phân nhóm `smoke` và `regression`.
  - Sinh viên xác nhận 15/16 test methods pass và ghi nhận 1 method fail (`ServiceServletTest.doPostUnauthenticatedShouldRedirectToLogin:94`) do seeded bug thiếu kiểm tra đăng nhập ở `ServiceServlet.doPost()` mà không sửa `src/main/`.

### Giai đoạn 4: Sinh code Selenium POM + Screenshot/ExtentReport
- **Prompt đã dùng:** Yêu cầu AI triển khai kiểm thử E2E bằng Selenium POM (`BaseSeleniumTest`, `LoginPage`, `RegisterPage`, `ServicesPage`, `AuthAndNavigationTestNG`, `ServiceManagementTestNG`) chạy với Embedded Tomcat và lưu ảnh chụp màn hình.
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI xây dựng cấu trúc Page Object Model và các test E2E tương tác với giao diện `login.jsp`, `register.jsp`, `services.jsp` cùng cơ chế chụp screenshot (`target/screenshots/`).
  - Sinh viên sửa dấu `;` thiếu ở `ServiceManagementTestNG.java`, lưu các file Selenium (`Ctrl + S`), xử lý cách truyền tham số trên PowerShell (`mvn test "-Pselenium,!junit"` và `"-Dselenium.headless=false"` để quan sát trình duyệt trực tiếp), kiểm tra `testng-failed.xml` (5 Pass, 3 Fail), và giữ nguyên `src/main/`.

### Giai đoạn 5: Đối soát Bug thực tế & Hoàn thiện CI/CD
- **Các bug phát hiện được (Fail đúng theo `BUSINESS_RULES.md` / trạng thái seeded của hệ thống):**
  1. **`BillingService` (`BHYT20`):** Tính/kiểm tra ngưỡng áp dụng mã `BHYT20` lệch so với kỳ vọng sau giảm theo lượt (`afterBulk`), khiến `BillingServiceTest.calculateBillAppliesBhyt20BasedOnAfterBulkAndCap` fail (`expected <945000.0> but was <756000.0>`); giữ nguyên `src/main/`.
  2. **`ServiceServlet.doPost()` (thiếu kiểm tra xác thực khi chưa đăng nhập):** Khi gọi `doPost` lúc chưa đăng nhập, `response.sendRedirect("/login")` không được gọi như kỳ vọng (`ServiceServletTest.doPostUnauthenticatedShouldRedirectToLogin:94` fail); giữ nguyên `src/main/`.
  3. **`ServiceManagementTestNG` / luồng quản lý dịch vụ trên UI (bao gồm mismatch tham số `serviceId` vs `id` và các test fail ghi nhận trong `testng-failed.xml`):** Các test `editServiceSubmitsServiceIdParameterSeededBug`, `resetFormClearsInputs`, và `loginSuccessOpensServicesPageAndLogoutReturnsToLogin` nằm trong `testng-failed.xml` (trong đó có luồng liên quan việc form gửi `serviceId` nhưng servlet đọc `id`, ảnh chụp lưu tại `target/screenshots/`); giữ nguyên `src/main/`.
- **Hoàn thiện CI/CD:**
  - Hiện chưa có file workflow nào trong `.github/workflows/` của repository; toàn bộ test đang được thực thi cục bộ qua Maven (`mvn test -Pjunit`, `mvn test -Ptestng,!junit`, `mvn test "-Pselenium,!junit"`, và `mvn test "-Pselenium,!junit" "-Dselenium.headless=false"`), đồng thời giữ nguyên toàn bộ mã nguồn trong `src/main/`.