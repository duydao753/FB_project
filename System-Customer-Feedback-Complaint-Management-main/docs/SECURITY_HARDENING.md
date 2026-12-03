# Hướng dẫn bảo mật & kiểm thử lỗ hổng (IA-CF01 → IA-CF08)

## 1. Các lớp bảo mật đã cài đặt trong mã nguồn
- **IA-CF01 (Authentication):** Spring Security + JWT (`JwtService`, `JwtAuthenticationFilter`), BCrypt, khóa tạm đăng nhập sai (`LoginAttemptService`).
- **IA-CF02 (Data Privacy):** Phân quyền `@PreAuthorize` theo role, kiểm tra quyền sở hữu phiếu từ JWT (`SecurityUtils`).
- **IA-CF03 (Input Validation & XSS):** `spring-boot-starter-validation` (`@Valid`, `@Size` trên DTO), `GlobalExceptionHandler`, và `InputSanitizer` lọc script/HTML nguy hiểm trước khi lưu.
- **IA-CF04 (Secure File Upload):** Giới hạn 5 file/phiếu, 10MB/file, whitelist định dạng, đổi tên UUID, chống Path Traversal, kiểm tra quyền truy cập phiếu khi upload/list/download (`FeedbackAttachmentService`).
- **IA-CF05 (Abuse Protection):** `RateLimitFilter` (Bucket4j) theo IP cho `/api/auth/*` và `/api/feedbacks`, idempotency 2 phút, `spamStrikes`/`blocked`.
- **IA-CF06 (WAF / Reverse Proxy):** File cấu hình mẫu `deploy/nginx-waf.conf` (Nginx + ModSecurity OWASP CRS + TLS + Security Headers).
- **IA-CF07 (Security Monitoring):** `SecurityMonitoringService` ghi log `SECURITY_BLOCKED` cho các mã `401`, `403`, `429` và xuất metric `security.http.blocked` qua Spring Boot Actuator (`/actuator/metrics/security.http.blocked` — chỉ `CS_MANAGER` được xem).

## 2. Chạy quét lỗ hổng (IA-CF08)

### A. Quét thư viện Java (OWASP Dependency-Check)
Plugin `org.owasp:dependency-check-maven` đã được tích hợp sẵn trong `pom.xml`. Chạy lệnh sau để quét CVE:
```powershell
.\mvnw.cmd dependency-check:check
```
Báo cáo HTML sẽ được xuất ra tại `target/dependency-check-report.html`.

### B. Quét ứng dụng web động (OWASP ZAP)
Khi Backend (`http://localhost:8080`) và Frontend (`http://localhost:5173`) đang chạy:
```bash
docker run --rm -t ghcr.io/zaproxy/zaproxy:stable zap-baseline.py -t http://host.docker.internal:5173 -r zap-report.html
```
