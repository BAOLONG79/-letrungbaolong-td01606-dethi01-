# Báo cáo kết quả kiểm thử — Clinic Schedule Mini

## 1. JUnit 5 (`mvn test -Pjunit`)
- **Testcase:** 12 test case trong `testcase.md` (`AuthServiceTest`, `ClinicServiceTest`, `BillingServiceTest`).
- **Kết quả:** 11 Pass, 1 Fail (seeded bug tại `BillingService` / `BHYT20`; giữ nguyên `src/main/`).
- **Báo cáo gốc:** `target/surefire-reports/`.

## 2. TestNG (`mvn test "-Ptestng,!junit"`)
- **Testcase:** 8 test case / 16 test method (có phân nhóm `smoke` trong `testng.xml`).
- **Kết quả:** 15/16 Pass, 1 Fail (seeded bug tại `ServiceServlet.doPost()` khi chưa đăng nhập; giữ nguyên `src/main/`).
- **Báo cáo gốc:** `target/surefire-reports/`.

## 3. Selenium POM (`mvn test "-Pselenium,!junit"`)
- **Testcase:** 8 test case UI (Page Object `*Page.java`, `BaseSeleniumTest`, các lớp test UI).
- **Kết quả:** 5 Pass, 3 Fail, 0 Error, 0 Skip; giữ nguyên `src/main/`.
- **Báo cáo & ảnh chụp:** `target/surefire-reports/`, `testng-failed.xml`, `target/screenshots/`.