# Quên mật khẩu qua email (module `passwordreset`)

## Luồng
1. Khách vào `/forgot`, nhập email đã đăng ký → `POST /api/auth/forgot-password`.
2. Backend tạo token ngẫu nhiên (DB chỉ lưu bản hash SHA-256), gửi mail có link `.../reset-password?token=...`.
3. Khách bấm link → trang `/reset-password` → nhập mật khẩu mới → `POST /api/auth/reset-password`.
4. Áp dụng cho tài khoản cư dân APPROVED và PENDING (không gửi cho REJECTED/DISABLED).
5. Token dùng 1 lần, hết hạn sau 30 phút, tối đa 3 yêu cầu/giờ/tài khoản.
   API luôn trả cùng một thông báo dù email có tồn tại hay không (chống dò email).

## Cấu hình Gmail
1. Bật **Xác minh 2 bước** cho Gmail dùng để gửi.
2. Vào https://myaccount.google.com/apppasswords → tạo **Mật khẩu ứng dụng** (16 ký tự).
3. Đặt biến môi trường trước khi chạy backend:
   ```
   MAIL_USERNAME=tenban@gmail.com
   MAIL_PASSWORD=abcdefghijklmnop          # mật khẩu ứng dụng, viết liền
   PASSWORD_RESET_URL=http://localhost:5173/reset-password
   ```
   Nếu chưa đặt `MAIL_USERNAME`, hệ thống KHÔNG gửi mail mà in link ra log (tiện test local).

## Code nằm ở đâu (sửa về sau)
| Muốn sửa | File |
|---|---|
| Nội dung / giao diện email | `passwordreset/PasswordResetMailService.java` → `buildHtml()` |
| Đổi nhà cung cấp gửi mail | `passwordreset/PasswordResetMailService.java` → `sendResetLink()` |
| Thời hạn link, giới hạn số lần | `application.properties` → `app.password-reset.*` |
| Logic nghiệp vụ | `passwordreset/PasswordResetService.java` |
| API | `passwordreset/PasswordResetController.java` |
| Giao diện FE | `Bonus-FE-main/src/features/password-reset.jsx`, `pages/forgot.jsx`, `pages/reset-password.jsx` |

Code cũ chỉ sửa vài dòng: `pom.xml` (thêm spring-boot-starter-mail), `SecurityConfig` (mở 2 API công khai),
`RateLimitFilter` (áp rate limit cho 2 API mới), `application*.properties` (cấu hình mail), `routes.jsx` (thêm route).
Bảng mới `password_reset_tokens` được Hibernate tự tạo (`ddl-auto=update`).

## Kiểm tra khi không thấy mail
Mọi bước đều ghi log có tiền tố `[Quên mật khẩu]` trong terminal backend:
- Lúc khởi động: `Sẽ gửi mail từ tài khoản ...` (đã cấu hình) hoặc `CHƯA cấu hình Gmail` (chưa điền MAIL_USERNAME/MAIL_PASSWORD).
- Khi khách gửi yêu cầu: `Không có cư dân nào dùng email ...`, `Tài khoản ... có trạng thái ...`, `đã yêu cầu quá 3 lần/giờ`,
  `Đã tạo link ... đang gửi mail...`, `Đã gửi mail ...` hoặc `Gửi mail ... THẤT BẠI: <lý do>`.
- Nhớ kiểm tra cả mục Spam của Gmail người nhận.
