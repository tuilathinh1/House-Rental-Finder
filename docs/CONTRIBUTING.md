# Hướng dẫn làm việc nhóm

Đọc [hướng dẫn Git và kiểm thử](huong-dan/03-GIT-VA-KIEM-THU.md) và [phân công hai người](huong-dan/02-CAU-TRUC-VA-PHAN-CONG.md). Tạo nhánh riêng, kiểm thử thay đổi, commit có ý nghĩa và tạo Pull Request để người còn lại xem trước khi gộp.

Không đưa mật khẩu, `.env`, `backend/target`, `frontend/node_modules` hoặc dữ liệu cá nhân thật lên Git. Chạy `mvn test` trong `backend/` và `npm run build` trong `frontend/` trước khi chia sẻ thay đổi liên quan.

Khi thay đổi entity hoặc quan hệ, cập nhật schema, [sơ đồ](So-do-va-thiet-ke.md), dữ liệu mẫu và các kiểm thử liên quan. Khi thay đổi API, cập nhật [API.md](API.md) và [openapi.yaml](openapi.yaml). Nếu thay đổi hành vi người dùng, cập nhật hướng dẫn, slide và kịch bản demo tương ứng.
