# Tổng quan Toàn bộ Hệ thống Quản lý Phản hồi & Khiếu nại Cư dân

Tài liệu mô tả kiến trúc, công nghệ, các phân hệ chức năng và hướng dẫn vận hành toàn bộ dự án gồm Backend (`System-Customer-Feedback-Complaint-Management-main`) và Frontend (`Bonus-FE-main`).

---

## 1. Công nghệ & Kiến trúc

### Backend (`System-Customer-Feedback-Complaint-Management-main`)
- **Framework:** Spring Boot `4.1.2` (Java `17`)
- **Cơ sở dữ liệu:** Microsoft SQL Server (`feedbackdb` cho chạy thật, `feedbackdb_test` cho integration test) qua Spring Data JPA / Hibernate
- **Bảo mật:** Spring Security, JWT (`jjwt 0.12.6`), BCrypt, Bucket4j Rate Limiter, Bean Validation, Spring Boot Actuator
- **Gửi Email:** `spring-boot-starter-mail` (Gmail SMTP)
- **Tài liệu API:** `springdoc-openapi-starter-webmvc-ui` (Swagger UI)

### Frontend (`Bonus-FE-main`)
- **Framework:** React `18.3`, Vite `5.4`, Ant Design `5.22`, React Router `6`
- **Kiến trúc thư mục (FSD - Feature-Sliced Design):**
  - `src/app/` — Khởi tạo ứng dụng, cấu hình API, bảng định tuyến (`routes.jsx`)
  - `src/pages/` — Các trang màn hình theo vai trò
  - `src/widgets/` — Khối giao diện dùng chung (`app-header.jsx`, `ticket-stats.jsx`, `auth-shell.jsx`, ...)
  - `src/features/` — Nghiệp vụ độc lập (gửi phiếu, phân loại, giao việc, đổi mật khẩu, đánh giá sao, quản lý tài khoản, ...)
  - `src/entities/` — Mô hình dữ liệu & hàm gọi API (`user.jsx`, `ticket.jsx`, `account.js`, `customer.js`, `staff.js`, ...)
  - `src/shared/` — Tiện ích dùng chung (`api.js`, `lib.js`, `ui.jsx`, `config.js`)

---

## 2. Phân quyền người dùng

| Vai trò (Backend / Frontend) | Mô tả | Phạm vi chức năng chính |
|---|---|---|
| `CUSTOMER` / `customer` | Cư dân (Chủ hộ / Người thuê) | Đăng ký, gửi phản hồi/khiếu nại, đính kèm tệp, theo dõi tiến độ, phản hồi trao đổi, đánh giá sao, mở lại phiếu, sửa hồ sơ & đổi mật khẩu |
| `CS_STAFF` / `cs_staff` | Nhân viên CSKH | Tiếp nhận hàng đợi phiếu, phân loại, gộp phiếu trùng, giao việc cho bộ phận, trả lời cư dân, chuyển cấp, xem danh sách cư dân/nhân sự |
| `DEPT_STAFF` / `dept_staff` | Nhân viên bộ phận kỹ thuật/dịch vụ | Xem danh sách việc được giao, cập nhật trạng thái xử lý, gửi kết quả điều tra & giải pháp |
| `CS_MANAGER` / `manager` | Quản lý CSKH | Toàn quyền báo cáo thống kê, duyệt phương án phiếu khẩn cấp/chuyển cấp, duyệt tài khoản cư dân mới, quản lý/xóa mềm/khôi phục tài khoản |

---

## 3. Các phân hệ chức năng chính

### 3.1. Xác thực & Quản lý mật khẩu
- **Đăng nhập / Đăng ký cư dân:** `AuthController` (`/api/auth/login`, `/api/auth/register`) & `auth.jsx`. Tài khoản cư dân mới đăng ký ở trạng thái `PENDING` chờ Quản lý duyệt.
- **Quên mật khẩu:** `PasswordResetController` (`/api/auth/forgot-password`) sinh mật khẩu tạm ngẫu nhiên 10 ký tự, bật `mustChangePassword = true` và gửi qua Gmail (`PasswordResetMailService`).
- **Đổi mật khẩu:** `AuthController` (`/api/auth/change-password`) & `change-password.jsx`. Cư dân có thể đổi ngay trong trang **Hồ sơ** (`/customer/profile`); nhân viên/quản lý đổi qua menu **Hồ sơ** (`/change-password`).

### 3.2. Tiếp nhận & Xử lý phản hồi / khiếu nại
- **Gửi phiếu & chống trùng:** `FeedbackController` (`POST /api/feedbacks`) hỗ trợ đính kèm tối đa 5 tệp (`FeedbackAttachmentController`), chống bấm đúp trong 2 phút và cảnh báo phiếu nghi trùng trong 24 giờ.
- **Phân loại & giao việc:** Nhân viên CSKH phân loại (`PATCH /api/feedbacks/{id}/classification`), giao việc cho bộ phận (`POST /api/feedbacks/{id}/assignments`).
- **Xử lý & báo cáo kết quả:** Nhân viên bộ phận xem việc (`GET /api/assignments/mine`) và nộp kết quả xử lý (`PATCH /api/assignments/{id}/result`).
- **Chuyển cấp & phê duyệt:** Phiếu khẩn cấp/phức tạp được chuyển cấp (`POST /api/feedbacks/{id}/escalation`) để Quản lý phê duyệt (`POST /api/feedbacks/{id}/approval`).
- **Đánh giá & mở lại phiếu:** Khi phiếu ở trạng thái `RESOLVED` hoặc `CLOSED` và đã có giải pháp, cư dân có thể đánh giá 1–5 sao (`POST /api/feedbacks/{id}/rating`) hoặc yêu cầu mở lại (`POST /api/feedbacks/{id}/reopen`, tối đa 3 lần).

### 3.3. Quản lý tài khoản & Duyệt cư dân
- **Duyệt cư dân mới:** `AccountApprovalController` (`/api/accounts/pending`, `/{id}/approve`, `/{id}/reject`) tại tab **Chờ duyệt**.
- **Quản lý nhân viên & khách hàng:** `AccountManagementController` & `manage-accounts.jsx`:
  - Tạo, cập nhật thông tin, khóa/mở khóa tài khoản.
  - Đặt lại mật khẩu tạm (tự sinh ngẫu nhiên hoặc nhập tay) và hiển thị trực tiếp cho Quản lý sao chép.
  - **Xóa mềm & Khôi phục:** `DELETE /api/accounts/{id}` và tab **Đã xóa** (`POST /api/accounts/{id}/restore`).

### 3.4. Báo cáo thống kê
- `DashboardController` (`GET /api/dashboard`) & `manager-dashboard.jsx`, `ticket-stats.jsx`: thống kê tổng phiếu, phiếu chờ duyệt, đã chuyển cấp, tỷ lệ giải quyết, điểm hài lòng trung bình và biểu đồ phân bố theo trạng thái, mức ưu tiên, loại phản hồi.

---

## 4. Hướng dẫn chạy & kiểm thử dự án

### 4.1. Chuẩn bị cơ sở dữ liệu (SQL Server)
Tạo 2 database trên SQL Server (`localhost:1433`):
```sql
CREATE DATABASE feedbackdb;
CREATE DATABASE feedbackdb_test;
```

### 4.2. Chạy Backend
```powershell
cd System-Customer-Feedback-Complaint-Management-main
.\mvnw.cmd spring-boot:run
```
Backend mặc định chạy tại `http://localhost:8080`.

### 4.3. Chạy Frontend
```powershell
cd Bonus-FE-main
npm install
npm run dev
```
Frontend mặc định chạy tại `http://localhost:5173` (kết nối Backend qua biến `VITE_API_URL=http://localhost:8080` trong `.env`).

### 4.4. Kiểm thử toàn hệ thống
- **Backend (76 unit & integration tests):**
  ```powershell
  cd System-Customer-Feedback-Complaint-Management-main
  .\mvnw.cmd test
  ```
- **Frontend (kiểm tra kiến trúc FSD & build production):**
  ```powershell
  cd Bonus-FE-main
  npm run check:fsd
  npm run build
  ```
