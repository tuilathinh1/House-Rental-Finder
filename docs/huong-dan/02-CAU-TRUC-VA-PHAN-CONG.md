# Tìm file và phân công

| Thư mục | Nội dung | Phụ trách gợi ý |
| --- | --- | --- |
| `frontend/` | React, giao diện, gọi API và CSS. | Người làm frontend |
| `backend/` | Spring Boot, API, nghiệp vụ, bảo mật và kiểm thử Java. | Người làm backend |
| `database/` | `schema.sql`, script cập nhật schema và ảnh ERD. | Người làm backend/database |
| `docs/huong-dan/` | Cách chạy, kiểm thử, dùng Git và tự triển khai. | Cả nhóm |
| `docs/` | API, bản thảo Word, slide và các tài liệu khác. | Cả nhóm |
| `scripts/` | Script hỗ trợ chạy hoặc kiểm tra project. | Cả nhóm |
| `.github/workflows/` | Cấu hình tự động kiểm tra khi push/PR. | Cả nhóm |

## Người 1: Backend và database

- `backend/src/main/java/.../controller/api/`: nhận và trả dữ liệu API.
- `backend/src/main/java/.../service/`: quy tắc đăng tin, lịch xem, tài khoản và thông báo.
- `backend/src/main/java/.../entity/` và `repository/`: cấu trúc dữ liệu Java và truy vấn.
- `backend/src/main/java/.../config/`: bảo mật, phân quyền và dữ liệu demo.
- `backend/src/test/`: các bài kiểm thử. `backend/pom.xml`: thư viện Maven.

## Người 2: Frontend và tích hợp

- `frontend/src/pages/Public.jsx`: tìm nhà, chi tiết, đăng nhập và đăng ký.
- `frontend/src/pages/Landlord.jsx`: tin và ảnh của chủ nhà.
- `frontend/src/pages/Tenant.jsx`: yêu thích và lịch xem.
- `frontend/src/pages/Admin.jsx`: quản trị tài khoản và duyệt tin.
- `frontend/src/pages/Account.jsx`: hồ sơ và thông báo.
- `frontend/src/api.js`: kết nối backend và CSRF. `frontend/src/style.css`: giao diện.

Cả hai cùng thống nhất API, review thay đổi, kiểm thử, cập nhật Word/slide và tập trình bày. Tên file có chữ **3-nguoi** là tài liệu cũ; phân công hai người hiện tại nằm trong [tài liệu Word định hướng](00-DINH-HUONG-REACT-SPRING-MYSQL.docx).

`backend/src/main/resources/templates/` và `static/` chứa giao diện Thymeleaf cũ để đối chiếu. Không cần xóa khi làm React.
