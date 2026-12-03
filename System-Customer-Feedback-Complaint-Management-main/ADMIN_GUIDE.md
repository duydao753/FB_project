# Hướng Dẫn & Đặc Tả Chức Năng Quản Trị (Admin)

Tài liệu này mô tả các chức năng quản trị hệ thống **Quản lý Phản hồi & Khiếu nại Cư dân (BQL)** trên cả Backend (Spring Boot) và Frontend (React + Ant Design).

---

## 1. Phân quyền truy cập

- **Vai trò được phép:** `CS_MANAGER` (trên Frontend tương ứng vai trò `manager`).
- **Bảo mật API:** Toàn bộ endpoint quản trị dưới `/api/admin/**` và `/api/accounts/**` đều yêu cầu JWT hợp lệ và được bảo vệ bởi `@PreAuthorize("hasRole('CS_MANAGER')")` trong [AdminController.java](src/main/java/com/bql/feedback/controller/AdminController.java).
- **Đường dẫn giao diện:** `/admin` (hiển thị trên thanh menu **Quản trị Admin** khi đăng nhập bằng tài khoản `CS_MANAGER`).

---

## 2. Chi tiết các nhóm chức năng Admin

### 2.1. Quản lý Nhân viên & Cấp tài khoản (`Staff` + `UserAccount`)
Cho phép Quản lý thêm mới nhân sự và cấp tài khoản đăng nhập ngay lập tức:
- **Xem danh sách nhân viên:** Hiển thị họ tên, vai trò (`CS_STAFF`, `DEPT_STAFF`, `CS_MANAGER`), phòng ban (`CUSTOMER_SERVICE`, `TECHNICAL`, `CLEANING`, `SECURITY`, `ACCOUNTING`), trạng thái trực ngoài giờ (`onDuty`), và trạng thái hoạt động (`active`).
- **Thêm nhân viên & Cấp tài khoản:**
  - Tạo đồng thời bản ghi `Staff` và `UserAccount` (trạng thái `APPROVED`, `active = true`).
  - Mật khẩu được mã hóa bằng **BCrypt** trước khi lưu.
  - Chỉ cho phép tạo vai trò thuộc nhóm nhân viên (`CS_STAFF`, `DEPT_STAFF`, `CS_MANAGER`).
- **Cập nhật thông tin nhân viên:** Chỉnh sửa họ tên, vai trò, phòng ban, trạng thái trực ngoài giờ hoặc vô hiệu hóa. Khi thay đổi `role` hoặc `active`, hệ thống tự động đồng bộ sang `UserAccount` liên kết.
- **Ràng buộc an toàn:** Quản lý không thể tự vô hiệu hóa chính tài khoản nhân viên đang đăng nhập.

---

### 2.2. Quản lý Tài khoản, Duyệt đăng ký & Bảo mật đăng nhập (`UserAccount`)
Quản lý tập trung toàn bộ tài khoản (cả nhân viên và cư dân):
- **Duyệt tài khoản cư dân mới (`PENDING`):**
  - Xem danh sách cư dân/người thuê mới đăng ký đang chờ duyệt.
  - Thực hiện **Duyệt (`approve`)** để kích hoạt hoặc **Từ chối (`reject`)**.
- **Khóa / Mở khóa tài khoản (`active` / `DISABLED`):**
  - Bật hoặc vô hiệu hóa tài khoản bất kỳ (chặn tự khóa chính mình).
  - Tự động đồng bộ trạng thái `active` sang hồ sơ `Staff` hoặc `Customer` tương ứng.
- **Gỡ khóa đăng nhập tạm thời (Brute-force Unlock):**
  - Hệ thống tự động khóa tạm thời tài khoản nếu đăng nhập sai quá ngưỡng cấu hình (`app.security.login.max-failed-attempts`, mặc định 5 lần / 15 phút).
  - Giao diện đánh dấu trạng thái **Bị khóa brute-force** và cho phép Admin bấm **Gỡ khóa login** ngay lập tức.
- **Đặt lại mật khẩu (Reset Password):**
  - Admin có thể cấp mật khẩu mới (tối thiểu 6 ký tự) cho bất kỳ tài khoản nào; hệ thống mã hóa BCrypt và tự động xóa trạng thái khóa đăng nhập sai.

---

### 2.3. Quản lý Cư dân & Chống spam (`Customer`)
Kiểm soát quyền gửi phản ánh của cư dân để hạn chế spam hoặc nội dung vi phạm:
- **Theo dõi chỉ số tin cậy:** Xem số lần vi phạm (`spamStrikes`) và điểm tin cậy đánh giá (`ratingTrustScore`, thang 0–100).
- **Khóa / Mở khóa cư dân (`blocked`):**
  - Khóa quyền gửi phản hồi/khiếu nại của cư dân vi phạm.
  - Khi mở khóa, Admin có thể tùy chọn **Đặt lại điểm spam về 0** (`resetSpamStrikes = true`) để khôi phục `spamStrikes = 0` và `ratingTrustScore = 100`.

---

### 2.4. Quản lý Danh mục & Từ khóa tự động phân loại (`FeedbackCategory`)
Cấu hình các loại sự cố và bộ từ khóa giúp hệ thống tự động phân loại phiếu khi cư dân gửi phản hồi:
- **Thêm mới / Cập nhật danh mục:**
  - `code`: Mã danh mục duy nhất (tự động chuẩn hóa chữ hoa, ví dụ: `ELEVATOR`).
  - `name`: Tên hiển thị (ví dụ: *Sự cố thang máy*).
  - `group`: Nhóm sự cố (`TECHNICAL`, `SANITATION`, `SECURITY`, `NOISE`, `SERVICE_FEE`, `STAFF_ATTITUDE`, `OTHER`).
  - `defaultPriority`: Mức độ ưu tiên mặc định (`LOW`, `NORMAL`, `HIGH`, `CRITICAL`) gắn liền với SLA xử lý.
  - `keywords`: Danh sách từ khóa phân tách bởi dấu phẩy (tự động loại bỏ khoảng trắng thừa và trùng lặp).
- **Bật / Tắt hiển thị danh mục:** Ẩn danh mục không còn sử dụng mà không làm mất dữ liệu lịch sử của các phiếu cũ.

---

### 2.5. Nhật ký Hệ thống (Audit Log)
Theo dõi minh bạch mọi thay đổi trạng thái và chuyển cấp xử lý trong toàn hệ thống (tối đa 500 bản ghi gần nhất mỗi lần truy vấn, mặc định 100):
- **Lịch sử đổi trạng thái (`StatusHistory`):** Thời gian, mã phiếu (`FB-...`), trạng thái cũ → mới, vai trò & ID người thực hiện, ghi chú.
- **Lịch sử chuyển cấp (`EscalationHistory`):** Thời gian, mã phiếu, cấp độ (`level`), lý do chuyển cấp, loại chuyển cấp (**Thủ công** hoặc **Tự động do quá hạn SLA**), ghi chú.

---

## 3. Danh sách API Backend

| Phương thức | Endpoint | Mô tả |
|---|---|---|
| `POST` | `/api/admin/staff` | Tạo mới nhân viên và tài khoản đăng nhập |
| `PUT` | `/api/admin/staff/{staffId}` | Cập nhật thông tin nhân viên |
| `GET` | `/api/admin/accounts` | Lấy danh sách toàn bộ tài khoản |
| `PATCH` | `/api/admin/accounts/{accountId}/status` | Khóa / mở khóa tài khoản (`{ "active": boolean }`) |
| `POST` | `/api/admin/accounts/{accountId}/unlock-login` | Gỡ khóa đăng nhập sai nhiều lần |
| `POST` | `/api/admin/accounts/{accountId}/reset-password` | Đặt lại mật khẩu (`{ "newPassword": "..." }`) |
| `GET` | `/api/accounts/pending` | Lấy danh sách tài khoản cư dân chờ duyệt |
| `POST` | `/api/accounts/{accountId}/approve` | Duyệt tài khoản cư dân |
| `POST` | `/api/accounts/{accountId}/reject` | Từ chối tài khoản cư dân |
| `PATCH` | `/api/admin/customers/{customerId}/block` | Khóa / mở khóa cư dân (`{ "blocked": boolean, "resetSpamStrikes": boolean }`) |
| `POST` | `/api/admin/categories` | Thêm danh mục & từ khóa tự động |
| `PUT` | `/api/admin/categories/{id}` | Cập nhật danh mục & từ khóa |
| `PATCH` | `/api/admin/categories/{id}/active?active=true\|false` | Bật / tắt trạng thái danh mục |
| `GET` | `/api/admin/audit-logs/status-histories?limit=100` | Xem nhật ký đổi trạng thái |
| `GET` | `/api/admin/audit-logs/escalations?limit=100` | Xem nhật ký chuyển cấp (escalation) |

---

## 4. Các file mã nguồn liên quan

- **Backend:**
  - Controller: [AdminController.java](src/main/java/com/bql/feedback/controller/AdminController.java)
  - Service: [AdminService.java](src/main/java/com/bql/feedback/service/AdminService.java)
  - Unit Test: [AdminServiceTests.java](src/test/java/com/bql/feedback/service/AdminServiceTests.java)
- **Frontend (`FE-FSD-antd`):**
  - API Entity: `src/entities/admin.js`
  - Giao diện Admin: `src/pages/admin-management.jsx`
  - Định tuyến & Menu: `src/app/routes.jsx`, `src/widgets/app-header.jsx`

---

## 5. Kiểm tra & Tạo tài khoản Admin (`CS_MANAGER`)

Trong source code không có seeder tạo sẵn tài khoản cứng, vì vậy tài khoản Admin nằm trực tiếp trong database SQL Server `feedbackdb` (bảng `staff` và `user_accounts`).

### 5.1. Kiểm tra tài khoản Admin hiện có
```sql
SELECT id, username, role, account_status, active, staff_id
FROM user_accounts
WHERE role = 'CS_MANAGER';
```

### 5.2. Tạo nhanh tài khoản Admin mới (`admin` / `123456`)
Nếu database chưa có tài khoản `CS_MANAGER`, chạy đoạn SQL sau vào `feedbackdb`:

```sql
INSERT INTO staff (full_name, role, department, active, on_duty)
VALUES (N'Quản trị viên BQL', 'CS_MANAGER', 'CUSTOMER_SERVICE', 1, 1);

DECLARE @staffId BIGINT = SCOPE_IDENTITY();

INSERT INTO user_accounts (username, password, role, account_status, customer_id, staff_id, active, created_at)
VALUES ('admin', '123456', 'CS_MANAGER', 'APPROVED', NULL, @staffId, 1, GETDATE());
```

Sau khi chạy SQL, **khởi động lại Backend** để [PasswordMigrationRunner.java](src/main/java/com/bql/feedback/security/PasswordMigrationRunner.java) tự động chuyển mật khẩu plain-text `'123456'` sang mã hóa **BCrypt**.

### 5.3. Đăng nhập vào trang Admin
1. Mở Frontend và vào `/login`.
2. Đăng nhập bằng tài khoản `admin` / `123456` (hoặc tài khoản `CS_MANAGER` đã có).
3. Chọn **Quản trị Admin** trên thanh menu hoặc truy cập `/admin`.

