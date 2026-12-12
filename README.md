# House Rental Finder

Ứng dụng tìm nhà cho thuê cho project môn Web Application Development. Người thuê có thể tìm và lưu tin, yêu cầu xem nhà; chủ nhà đăng tin và phản hồi lịch; quản trị viên quản lý tài khoản và duyệt tin.

**Công nghệ:** React + Vite · Spring Boot + Spring Security · MySQL. Giao diện Thymeleaf cũ vẫn được giữ trong backend để đối chiếu.

## Bắt đầu

1. Mở [hướng dẫn chạy project](docs/huong-dan/01-CHAY-DU-AN.md) để cấu hình MySQL, chạy backend và React.
2. Xem [cấu trúc và phân công hai người](docs/huong-dan/02-CAU-TRUC-VA-PHAN-CONG.md) để biết nên sửa file nào.
3. Trước khi chia sẻ code, làm theo [hướng dẫn Git và kiểm thử](docs/huong-dan/03-GIT-VA-KIEM-THU.md).
4. Xem [hướng dẫn triển khai](docs/huong-dan/04-TRIEN-KHAI.md) khi nhóm chuẩn bị đưa project lên Internet.

Danh sách đầy đủ nằm trong [thư mục hướng dẫn](docs/huong-dan/README.md). Tài liệu Word cho nhóm: [định hướng, yêu cầu và phân công](docs/huong-dan/00-DINH-HUONG-REACT-SPRING-MYSQL.docx).

## Cấu trúc

| Thư mục | Làm gì? |
| --- | --- |
| `frontend/` | Giao diện React và kết nối API. |
| `backend/` | Spring Boot, API, nghiệp vụ, bảo mật và kiểm thử. |
| `database/` | Schema MySQL, script cập nhật và sơ đồ quan hệ. |
| `docs/huong-dan/` | Hướng dẫn chạy, phân công, Git, kiểm thử và triển khai. |
| `docs/` | Tài liệu API, Word, slide và sơ đồ. |
| `scripts/` | Script hỗ trợ chạy và kiểm tra project. |
| `.github/` | Kiểm thử tự động trên GitHub Actions. |

## Chạy và kiểm thử nhanh

Sau khi tạo database MySQL theo hướng dẫn, mở PowerShell tại thư mục gốc project:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\chay-backend-mysql.ps1 -Demo
```

Mở PowerShell thứ hai tại thư mục gốc:

```powershell
cd frontend
npm ci
npm run dev
```

Mở [http://localhost:5173](http://localhost:5173). Dừng từng cửa sổ bằng `Ctrl+C`. Để thử không cần MySQL, xem hướng dẫn H2 trong [hướng dẫn chạy](docs/huong-dan/01-CHAY-DU-AN.md); H2 không giữ dữ liệu sau khi dừng.

Để kiểm thử, chạy `mvn test` trong `backend/` và `npm run build` trong `frontend/`. Chi tiết xem [Git và kiểm thử](docs/huong-dan/03-GIT-VA-KIEM-THU.md).

## Tài liệu kỹ thuật

- [API hiện có](docs/API.md) · [OpenAPI bản đầu](docs/openapi.yaml) — cần cập nhật OpenAPI cho các endpoint React mới.
- [Sơ đồ Mermaid và quan hệ](docs/So-do-va-thiet-ke.md) · [schema MySQL](database/schema.sql).
- [Bản thảo báo cáo Word](docs/Bao-cao-ky-thuat-ban-thao.docx) · [slide chỉnh sửa được](docs/House-Rental-Finder-Thuyet-trinh-moi.pptx). Hai file này là bản cũ, cần cập nhật theo code và kết quả thực tế.
- [Quy trình đóng góp](docs/CONTRIBUTING.md).

## Tình trạng

Các luồng chính đã có giao diện React; Thymeleaf cũ chưa được xóa. Cấu hình mặc định trỏ tới MySQL, nhưng nhóm cần tự xác nhận kết nối và kiểm thử đầy đủ với database MySQL của mình. Chưa có URL công khai được xác minh; cấu hình Docker cần được thử trên máy có Docker. Không đưa mật khẩu thật hoặc dữ liệu cá nhân lên repository.
