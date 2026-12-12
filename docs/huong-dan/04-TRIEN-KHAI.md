# Chuẩn bị triển khai

Đề yêu cầu ứng dụng truy cập được bằng URL công khai và HTTPS. Hiện repository có Docker Compose để thử trên máy; **chưa có URL công khai được xác minh**.

## Thử bằng Docker trên máy

Nếu máy có Docker Desktop, từ thư mục gốc project:

1. Sao chép `.env.example` thành `.env` và điền các mật khẩu riêng ngay trên máy. Không đưa `.env` lên Git.
2. Chạy `docker compose up --build`.
3. Mở [http://localhost:8088](http://localhost:8088) để xem React. Spring Boot ở cổng 8080; MySQL nằm trong mạng nội bộ của Compose.
4. Dừng bằng `Ctrl+C` hoặc `docker compose down`. Volume MySQL được giữ lại; không thêm `-v` nếu cần giữ dữ liệu.

Docker Compose chưa được kiểm thử trên máy hiện tại. Hãy chạy thử trước khi dùng để nộp.

## Đưa lên Internet

Nhóm cần chọn nhà cung cấp, cấu hình tên miền và HTTPS, database MySQL, biến môi trường bí mật, sao lưu và kiểm tra quyền truy cập. Nếu dùng cấu hình Compose hiện tại sau reverse proxy, proxy cần chuyển đến **frontend ở cổng 8088** để người dùng thấy React. Sau khi triển khai, kiểm tra URL từ thiết bị khác, đăng nhập từng vai trò, tạo/duyệt tin và các lỗi phân quyền. Ghi lại nền tảng, URL và kết quả thật trong báo cáo.

Không bật dữ liệu demo có mật khẩu dùng chung trên website công khai. Giới hạn đăng nhập hiện lưu trong bộ nhớ từng tiến trình; triển khai nhiều instance cần thiết kế lại và kiểm tra. Không coi `ddl-auto=update` là hệ thống migration hoàn chỉnh.
