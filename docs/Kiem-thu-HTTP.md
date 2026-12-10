# Kiểm tra luồng HTTP cục bộ

Script `scripts/http-smoke.py` tạo tài khoản và tin thử, tải ảnh, gọi API, gửi/sửa/xác nhận lịch, thử quyền và tạo tài khoản quản trị thứ hai. Script **thay đổi dữ liệu** và giả định database H2 vừa được tạo, không có dữ liệu cũ. Chỉ chạy trên ứng dụng tạm ở máy cục bộ, không chạy trên MySQL đang sử dụng hoặc trên ứng dụng công khai. Dữ liệu H2 trong bộ nhớ mất khi dừng ứng dụng.

## Chuẩn bị

Cần Python 3, các thư viện `requests` và `Pillow`, Java và Maven. Ví dụ trong PowerShell, từ thư mục chứa `pom.xml`:

```powershell
python -m pip install requests Pillow
$env:APP_ADMIN_EMAIL = 'admin@example.com'
$env:APP_ADMIN_PASSWORD = 'example-password-123'
mvn spring-boot:run '-Dspring-boot.run.arguments=--server.port=18080'
```

Giữ cửa sổ ứng dụng đang chạy, mở PowerShell khác ở cùng thư mục và thực hiện:

```powershell
python scripts/http-smoke.py
```

Script dùng `http://localhost:18080` theo mặc định. Có thể đổi cổng bằng biến `HRF_SMOKE_BASE` trỏ tới localhost. Nếu tất cả kiểm tra qua, script in thông báo thành công; nếu không, nó dừng ở bước lỗi. Dừng ứng dụng bằng Ctrl+C sau khi thử. Mật khẩu trên chỉ dùng cho phiên thử cục bộ và không được dùng làm mật khẩu triển khai.

## Phạm vi và kết quả gần nhất

Ngày 10/12/2026, script được chạy thành công trên Spring Boot với H2 trong bộ nhớ. Kiểm tra gồm đăng ký và đăng nhập người thuê/chủ nhà, tạo tin, lọc, xuất CSV, tải và đọc ảnh, xem nhiều ảnh trên trang chi tiết, từ chối trang chi tiết, ảnh và trang đánh giá sau khi tin được ẩn, từ chối đánh giá mới, từ chối ảnh giả kèm thông báo trên trang quản lý, yêu thích, tạo và sửa lịch, API số thông báo chưa đọc và kiểm tra không lưu cache, chuyển trạng thái đọc/chưa đọc, chủ nhà xác nhận, kiểm tra hạn chế đánh giá trước giờ hẹn, kiểm tra người thuê không thể sửa tin hoặc ảnh của chủ nhà, và quản trị viên tạo/tìm tài khoản.

Đây là kiểm tra HTTP tự động, không chạy JavaScript trong trình duyệt và không xác minh bố cục, responsive, Docker, HTTPS hoặc hệ thống công khai. Hãy chạy lại sau mỗi thay đổi quan trọng và ghi nhận kết quả thực tế mới.
