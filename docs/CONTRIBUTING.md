# Hướng dẫn làm việc nhóm

1. Clone repository, đọc README và chạy `mvn test` trước khi bắt đầu.
2. Tạo nhánh riêng cho công việc, ví dụ `feature/tim-lich` hoặc `fix/kiem-tra-quyen`.
3. Chỉ sửa phần được phân công sau khi thống nhất thay đổi giao diện giữa các phần. Không đưa mật khẩu, `.env`, thư mục `target` hoặc dữ liệu cá nhân thật vào Git.
4. Chạy `mvn test`, kiểm tra thủ công các màn hình liên quan và ghi lại kết quả.
5. Commit từng thay đổi có ý nghĩa với thông điệp rõ ràng, ví dụ `feat(viewing): filter requests by date`.
6. Push nhánh và tạo pull request; một thành viên khác xem lại trước khi gộp. Ba người tự thực hiện và ghi nhận đóng góp thật của mình.

Khi thay đổi entity hoặc quan hệ, cập nhật schema, [sơ đồ](So-do-va-thiet-ke.md), dữ liệu mẫu và các kiểm thử liên quan. Khi thay đổi API, cập nhật [API.md](API.md) và [openapi.yaml](openapi.yaml). Nếu thay đổi hành vi người dùng, cập nhật hướng dẫn, slide và kịch bản demo tương ứng.
