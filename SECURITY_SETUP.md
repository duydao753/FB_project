# Tài liệu Cấu hình & Thiết lập Bảo mật Hệ thống

Tài liệu này tổng hợp toàn bộ các lớp bảo mật từ **IA-CF01 → IA-CF08** đã được tích hợp trong dự án **Quản lý Phản hồi & Khiếu nại Cư dân (Sunrise Apartment)**.

---

## 1. Bảng tổng hợp các lớp bảo mật

| Mã | Hạng mục | Thành phần chính | Trạng thái |
|---|---|---|---|
| **IA-CF01** | Secure Authentication | Spring Security + JWT, BCrypt, khóa đăng nhập sai | Đã hoàn thành |
| **IA-CF02** | Data Privacy & Authorization | `@PreAuthorize`, `SecurityUtils`, kiểm tra chủ sở hữu | Đã hoàn thành |
| **IA-CF03** | Input Validation & XSS | `@Valid`, `GlobalExceptionHandler`, `InputSanitizer`, `ContactValidationUtil` | Đã hoàn thành |
| **IA-CF04** | Secure File Upload | Whitelist định dạng, UUID, chống Path Traversal, kiểm tra quyền phiếu | Đã hoàn thành |
| **IA-CF05** | Abuse Protection | `RateLimitFilter` (Bucket4j), Idempotency 2 phút, `spamStrikes` | Đã hoàn thành |
| **IA-CF06** | Web Application Firewall | `deploy/nginx-waf.conf` (Nginx + ModSecurity OWASP CRS) | Đã có cấu hình |
| **IA-CF07** | Security Monitoring | `SecurityMonitoringService` + Spring Boot Actuator (`401/403/429`) | Đã hoàn thành |
| **IA-CF08** | Vulnerability Assessment | `dependency-check-maven` + hướng dẫn OWASP ZAP | Đã tích hợp |

---

## 2. Chi tiết từng thiết lập bảo mật

### IA-CF01 — Xác thực an toàn (Authentication)
- **JWT Stateless:** Cấu hình tại `SecurityConfig.java`, `JwtService.java`, `JwtAuthenticationFilter.java`.
  - Thuật toán ký: `HS256` (yêu cầu `JWT_SECRET` tối thiểu 32 byte).
  - Thời hạn mặc định: `480` phút (`app.security.jwt.expiration-minutes`).
- **Mã hóa mật khẩu:** Dùng `BCryptPasswordEncoder` (`PasswordMigrationRunner` tự động mã hóa các tài khoản cũ nếu còn plain-text).
- **Chống dò mật khẩu (Brute-force):** `LoginAttemptService.java` khóa tạm tài khoản sau `5` lần nhập sai liên tiếp trong `15` phút (`app.security.login.max-failed-attempts`, `app.security.login.lock-minutes`).
- **Bắt buộc đổi mật khẩu tạm:** `MustChangePasswordFilter.java` chặn các API nghiệp vụ khi `mustChangePassword = true`, chỉ cho phép gọi `POST /api/auth/change-password`.

### IA-CF02 — Phân quyền & Bảo vệ dữ liệu (Data Privacy)
- Tất cả các endpoint `/api/**` đều yêu cầu JWT hợp lệ, ngoại trừ:
  - `POST /api/auth/login`, `POST /api/auth/register`
  - `POST /api/auth/forgot-password`, `POST /api/auth/reset-password`
  - `GET /actuator/health`
- Phân quyền theo vai trò (`CUSTOMER`, `CS_STAFF`, `DEPT_STAFF`, `CS_MANAGER`) bằng `@PreAuthorize` trên từng Controller.
- `SecurityUtils.java` trích xuất `accountId`, `customerId`, `staffId`, `role` trực tiếp từ JWT — không tin cậy ID gửi từ body hoặc header tự tạo.
- Cư dân chỉ được xem/tương tác trên phiếu thuộc `customerId` của chính mình.

### IA-CF03 — Kiểm tra đầu vào & Chống XSS
- **Bean Validation:** Bật `spring-boot-starter-validation` với `@Valid`, `@Size` trên DTO và xử lý lỗi tập trung tại `GlobalExceptionHandler.java`.
- **Chuẩn hóa liên hệ:** `ContactValidationUtil.java` kiểm tra regex Email và SĐT Việt Nam (`0...` hoặc `+84...`).
- **Chống XSS:** `InputSanitizer.java` loại bỏ thẻ `<script>`, `<style>`, thẻ HTML và URI nguy hiểm (`javascript:`, `vbscript:`, `data:text/html`) trước khi lưu dữ liệu vào database.

### IA-CF04 — Tải lên tệp đính kèm an toàn
- Cấu hình tại `application.properties` và `FeedbackAttachmentService.java`:
  - Giới hạn tối đa **5 tệp/phiếu**, mỗi tệp tối đa **10MB** (`10485760` bytes).
  - Chỉ chấp nhận định dạng ảnh/tài liệu an toàn (`JPG`, `PNG`, `WEBP`, `GIF`, `PDF`).
  - Đổi tên tệp lưu trữ bằng UUID và chuẩn hóa đường dẫn chống Path Traversal.
  - Kiểm tra quyền truy cập phiếu (`ensureFeedbackAccessible`) cho cả 3 thao tác: **tải lên**, **xem danh sách**, và **tải xuống**.

### IA-CF05 — Chống spam & Lạm dụng (Rate Limiting)
- `RateLimitFilter.java` sử dụng thư viện **Bucket4j** (Token Bucket) chạy trước JWT Filter:
  - Nhóm `auth` (`/api/auth/login`, `/register`, `/forgot-password`, `/reset-password`): mặc định **10 request/phút/IP**.
  - Nhóm `feedback` (`POST /api/feedbacks`, `/attachments`): mặc định **20 request/phút/IP**.
  - Vượt ngưỡng trả về HTTP `429 Too Many Requests` kèm header `Retry-After`.
- Chống gửi trùng phiếu trong `2` phút (`idempotency-window-minutes`) và phát hiện trùng lặp trong `24` giờ (`duplicate-window-hours`).

### IA-CF06 — Tường lửa ứng dụng web (WAF / Reverse Proxy)
- File cấu hình mẫu đặt tại: `System-Customer-Feedback-Complaint-Management-main/deploy/nginx-waf.conf`.
- Bao gồm:
  - Ép HTTPS (TLS 1.2 / 1.3), bật `modsecurity on` với OWASP Core Rule Set (CRS).
  - Gắn Security Headers (`Strict-Transport-Security`, `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy`).
  - Chặn truy cập công khai `/swagger-ui` và `/v3/api-docs` ở môi trường production.
  - Truyền IP thật qua `X-Forwarded-For` (khi chạy sau Nginx này, đặt `RATE_LIMIT_TRUST_XFF=true` cho Backend).

### IA-CF07 — Giám sát bảo mật (Security Monitoring)
- `SecurityMonitoringService.java` ghi log có cấu trúc `SECURITY_BLOCKED status=... method=... path=... reason=...` và tăng bộ đếm Micrometer `security.http.blocked` cho các mã `401`, `403`, `429`.
- Tích hợp `spring-boot-starter-actuator`:
  - `GET /actuator/health` (công khai).
  - `GET /actuator/metrics/security.http.blocked` (chỉ tài khoản `CS_MANAGER` được truy cập).

### IA-CF08 — Đánh giá & Quét lỗ hổng
- **Quét thư viện Maven (CVE):** Plugin `org.owasp:dependency-check-maven` đã khai báo trong `pom.xml` (ngưỡng `failBuildOnCVSS = 7`).
  ```powershell
  cd System-Customer-Feedback-Complaint-Management-main
  .\mvnw.cmd dependency-check:check
  ```
- **Quét ứng dụng web động (OWASP ZAP):**
  ```bash
  docker run --rm -t ghcr.io/zaproxy/zaproxy:stable zap-baseline.py -t http://host.docker.internal:5173 -r zap-report.html
  ```

---

## 3. Lưu ý khi đưa lên môi trường Production
Không lưu mật khẩu thật trong `application.properties`. Sử dụng profile `prod` (`application-prod.properties`) và truyền qua biến môi trường:
- `JWT_SECRET` (chuỗi bí mật >= 32 ký tự)
- `CS_MANAGER_USERNAME` / `CS_MANAGER_PASSWORD`
- `MAIL_USERNAME` / `MAIL_PASSWORD` (Mật khẩu ứng dụng Gmail 16 ký tự)
- `PASSWORD_RESET_URL` (URL Frontend thật)
- `RATE_LIMIT_TRUST_XFF=true` (chỉ bật khi đứng sau Reverse Proxy / Nginx tin cậy)
