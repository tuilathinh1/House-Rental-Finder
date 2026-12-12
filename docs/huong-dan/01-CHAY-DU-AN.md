# Chạy project trên Windows

Project có hai phần chạy riêng: **Spring Boot** ở cổng 8080 và **React** ở cổng 5173. Database chính là MySQL. Mở thư mục gốc `House-Rental-Finder` trong File Explorer; thư mục này chứa `backend`, `frontend` và `docker-compose.yml`.

## 1. Chuẩn bị

- Java 17 trở lên, Maven, Node.js 24 và MySQL 8.
- Kiểm tra công cụ bằng `java -version`, `mvn -version`, `node -v` và `npm -v`.
- Mở MySQL Workbench, đăng nhập bằng tài khoản MySQL của bạn và tạo database nếu chưa có:

```sql
CREATE DATABASE IF NOT EXISTS house_rental_finder
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Nếu đã có database cũ, sao lưu và kiểm tra cấu trúc trước khi cập nhật; xem các script trong `database/`. Không chạy lại migration trên database đã được cập nhật.

Phiên bản này bổ sung cột `province` và `ward` cho bảng `listings`. Với cấu hình hiện tại, Hibernate được đặt ở `ddl-auto=update` để thử thêm hai cột khi khởi động; hãy sao lưu database và kiểm tra kết quả trên MySQL. Tin cũ không có hai trường này vẫn được giữ, nhưng sẽ không xuất hiện khi lọc tỉnh/phường cho đến khi chủ tin mở **Sửa**, chọn lại địa phương và lưu. Không suy đoán địa phương từ địa chỉ cũ.

Khi dùng profile `demo`, các tin demo cũ còn khớp tên gốc, chủ tin, khu vực và địa chỉ do chương trình tạo được cập nhật tên và địa phương; tin không khớp sẽ không bị đổi tự động. Giá và các thông tin khác được giữ lại. Dữ liệu demo mới có tên đa dạng hơn. Đăng tin mới cần kết nối mạng để tải danh sách tỉnh và phường; nếu không tải được, thử lại sau.

## 2. Chạy backend

Mở PowerShell **tại thư mục gốc project**, nhập:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\chay-backend-mysql.ps1 -Demo
```

Nhập tên tài khoản MySQL, hoặc nhấn Enter để dùng `root`. Nhập mật khẩu MySQL khi được hỏi; mật khẩu không hiện trên màn hình. Chờ đến khi thấy `Started HouseRentalApplication`. Giữ cửa sổ này mở.

`-Demo` tạo dữ liệu thử khi database còn trống. Nếu database đã có tài khoản demo, dữ liệu demo không tự tạo lại. Tài khoản MySQL cần quyền tạo/cập nhật bảng trong database này.

## 3. Chạy frontend

Mở **cửa sổ PowerShell thứ hai** tại thư mục gốc project:

```powershell
cd frontend
npm ci
npm run dev
```

Mở địa chỉ Vite in ra, thường là [http://localhost:5173](http://localhost:5173). Giữ cả hai cửa sổ PowerShell mở. Dùng `Ctrl+C` trong từng cửa sổ để dừng ứng dụng.

## 4. Tài khoản thử

| Vai trò | Email | Mật khẩu mặc định |
| --- | --- | --- |
| Chủ nhà | `demo-owner@example.com` | `demo1234` |
| Người thuê | `demo-tenant@example.com` | `demo1234` |
| Admin | `demo-admin@example.com` | `demo1234` |

Đây là dữ liệu giả lập cho môi trường riêng. Nếu biến `DEMO_PASSWORD` đã được đặt hoặc database đã có tài khoản demo, mật khẩu thực tế có thể khác. Không dùng mật khẩu demo khi triển khai công khai.

## Nếu chưa kết nối được MySQL

Kiểm tra dịch vụ MySQL đang chạy, tên tài khoản, mật khẩu và database đã tạo. Hãy nhập mật khẩu trên máy của bạn; không đưa mật khẩu lên Git hoặc gửi trong nhóm.

Có thể tạm thử giao diện bằng H2 trong bộ nhớ. Từ thư mục gốc project:

```powershell
cd backend
mvn spring-boot:run "-Dspring-boot.run.profiles=h2,demo"
```

Sau đó chạy React như bước 3. **H2 mất dữ liệu khi dừng** và chỉ là phương án thử tạm; cần kiểm thử lại trên MySQL.
