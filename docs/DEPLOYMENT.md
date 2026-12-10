# Chạy chung và chuẩn bị triển khai

## Chạy tại máy với Docker Compose

Phần cấu hình này dành cho môi trường phát triển trên một máy. Cần cài Docker Desktop và khởi động Docker Engine trước. Trong thư mục chứa `pom.xml`:

Cấu hình đã được kiểm tra cú pháp YAML, nhưng chưa được chạy thử bằng Docker trong môi trường tạo project. Nhóm cần chạy và kiểm tra theo các bước dưới đây trên máy có Docker trước khi sử dụng. Compose cấu hình xoay nhật ký Docker cho từng container ứng dụng và MySQL, tối đa ba tệp, mỗi tệp 10 MB; nhóm cần xác minh trên máy chạy Docker. Khi chạy trực tiếp bằng Maven, việc lưu và xoay nhật ký phụ thuộc môi trường chạy.

1. Sao chép `.env.example` thành `.env`.
2. Đặt `MYSQL_PASSWORD` và `MYSQL_ROOT_PASSWORD` thành hai mật khẩu riêng. Để tạo quản trị viên ban đầu, đặt đồng thời `APP_ADMIN_EMAIL` và `APP_ADMIN_PASSWORD`; mật khẩu quản trị cần ít nhất 12 ký tự và tối đa 72 byte UTF-8. Có thể để trống cả hai nếu chưa cần quản trị viên.
3. Chạy `docker compose up --build` và mở `http://localhost:8080/`.
4. Dừng bằng `Ctrl+C` hoặc `docker compose down`. Volume `mysql_data` vẫn giữ dữ liệu sau khi dừng thông thường.

Compose mặc định chỉ công bố cổng ứng dụng trên `127.0.0.1`; MySQL không mở cổng cho máy khác. `.env` nằm trong `.gitignore` và không được đưa lên Git. Tài khoản MySQL cùng database được tạo lúc volume còn mới. Việc thay mật khẩu trong `.env` sau khi database đã khởi tạo không tự đổi mật khẩu lưu trong MySQL; cần thay đổi trong MySQL trước, rồi cập nhật `.env`.

**Không chạy `docker compose down -v` nếu cần giữ dữ liệu** vì tùy chọn đó xóa volume. Sao lưu và thử khôi phục dữ liệu trước những thay đổi ảnh hưởng đến cơ sở dữ liệu. Đây là cấu hình phát triển: trước khi công khai cần thêm HTTPS, cấu hình proxy tin cậy, quản lý bí mật, sao lưu và cơ chế giới hạn đăng nhập dùng chung nếu có nhiều máy chủ. Chưa có URL triển khai công khai trong repository này.

## Chạy bằng Java và MySQL đã cài

Làm theo [README](../README.md). Profile `mysql` dùng `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`; mặc định Hibernate đang dùng `ddl-auto=update`. Trước khi triển khai thật cần xây dựng và thử nghiệm quy trình migration có phiên bản, không dựa vào `update` như cơ chế migration chính thức.

Khi nâng cấp database MySQL cũ chưa có hai cột điểm đánh giá tùy chọn, sao lưu và kiểm tra schema trước; xem `database/add-review-dimensions.sql` và README. Không chạy script trên schema mới hoặc sau khi Hibernate đã thêm cột. Dữ liệu đánh giá cũ giữ điểm mới trống. Nếu database cũ chưa có thời điểm tạo yêu cầu xem, kiểm tra schema và xem `database/add-viewing-created-at.sql` theo README; không gán thời điểm giả cho các yêu cầu cũ.

## Kiểm tra sau khi triển khai

Kiểm tra đăng ký, đăng nhập cho từng vai trò, tìm tin, gửi và xác nhận lịch, tải ảnh và phân quyền. Chạy `mvn test` ở bản mã tương ứng; cấu hình GitHub Actions chạy kiểm thử H2 trên mỗi push và pull request sau khi repository được đưa lên GitHub. Workflow không tự triển khai và không thay thế kiểm thử MySQL, trình duyệt hoặc kiểm tra bảo mật.

## Đưa ứng dụng lên máy chủ Linux để nhóm tự triển khai

Đây là một phương án tham khảo cho bài tập, chưa được chạy thử trong môi trường tạo project. Nhóm cần một máy chủ Linux có IP công khai, tên miền trỏ về IP đó, Docker Engine cùng Docker Compose và quyền quản trị máy chủ. Dịch vụ máy chủ hoặc tên miền có thể phát sinh phí; nhóm tự chọn và kiểm tra điều kiện nhà cung cấp trước khi sử dụng. Chưa có URL công khai hoặc tài khoản dịch vụ trong project.

1. Đưa project lên GitHub, sau đó clone repository trên máy chủ và vào thư mục chứa `pom.xml`.
2. Sao chép `.env.example` thành `.env`; đặt hai mật khẩu MySQL riêng và đặt email cùng mật khẩu quản trị riêng. Dùng mật khẩu dài, khó đoán; có thể dùng chữ và số để tránh nhầm ký tự đặc biệt khi nhập. Không commit `.env` hay gửi mật khẩu vào nhóm chat công khai. Dữ liệu tài khoản MySQL được tạo lúc volume còn mới; đổi `.env` sau đó không tự đổi mật khẩu trong MySQL.
3. Tạo file `compose.production.yml` trên máy chủ với nội dung sau. Cookie đăng nhập sẽ chỉ được gửi qua HTTPS, vì vậy phải hoàn tất bước cấu hình tên miền và HTTPS mới kiểm tra đăng nhập được.

```yaml
services:
  app:
    environment:
      SERVER_FORWARD_HEADERS_STRATEGY: framework
      SERVER_SERVLET_SESSION_COOKIE_SECURE: "true"
```

4. Từ thư mục project, kiểm tra và chạy:

```bash
docker compose -f docker-compose.yml -f compose.production.yml config -q
docker compose -f docker-compose.yml -f compose.production.yml up -d --build
docker compose ps
curl -I http://127.0.0.1:8080/
```

Lần đầu có thể phải chờ MySQL khởi tạo. Compose chỉ mở ứng dụng ở địa chỉ loopback của máy chủ; không mở MySQL ra Internet. Dùng `docker compose logs --tail=100 app` khi cần xem lỗi, và kiểm tra thông tin nhạy cảm trước khi chia sẻ log.

5. Cài Caddy trên máy chủ theo [tài liệu cài đặt chính thức](https://caddyserver.com/docs/install). Trỏ bản ghi DNS của tên miền đến máy chủ, mở cổng 80 và 443 trên firewall và tường lửa của nhà cung cấp. Đặt cấu hình Caddyfile bên dưới, thay tên miền minh họa bằng tên miền thật, rồi kiểm tra và nạp lại cấu hình theo hướng dẫn cài đặt Caddy:

```caddyfile
rental.example.com {
    reverse_proxy 127.0.0.1:8080
}
```

Với DNS và cổng được cấu hình đúng, Caddy có thể tự cấp và gia hạn chứng chỉ HTTPS. Xem [Automatic HTTPS](https://caddyserver.com/docs/automatic-https) và [reverse_proxy](https://caddyserver.com/docs/caddyfile/directives/reverse_proxy). Ứng dụng tin thông tin chuyển tiếp do proxy cung cấp, nên chỉ cho phép proxy đáng tin truy cập cổng ứng dụng; không công khai cổng 8080. Cấu hình này chưa được kiểm thử đầu cuối với Docker và Caddy.

6. Mở `https://TEN_MIEN_CUA_NHOM/` từ thiết bị khác. Thử đăng nhập từng vai trò, tìm tin, thêm tin, ảnh, lịch xem, thông báo và đăng xuất; kiểm tra quyền truy cập trái vai trò. Ghi URL và kết quả thật vào báo cáo. Khi gặp lỗi, kiểm tra DNS, firewall, tình trạng dịch vụ Caddy và log ứng dụng.
7. Cấu hình sao lưu định kỳ volume MySQL và thử khôi phục vào môi trường riêng. Trước khi cập nhật: sao lưu, cập nhật mã đã được nhóm kiểm tra, build lại bằng lệnh Compose ở trên và kiểm tra lại các luồng chính. Không dùng `docker compose down -v` khi cần giữ dữ liệu. Cần xây dựng migration có phiên bản trước khi vận hành dữ liệu quan trọng; `ddl-auto=update` hiện chỉ phù hợp giai đoạn thử nghiệm.

Profile `demo` tạo nhiều tài khoản dùng chung một mật khẩu, chỉ chạy trong môi trường riêng, không bật trên website công khai. Để đáp ứng yêu cầu dữ liệu mẫu khi trình bày, nhóm cần xây dựng và kiểm tra bộ dữ liệu riêng an toàn và chứng minh số lượng thực tế. Giới hạn đăng nhập hiện ở bộ nhớ từng tiến trình; nếu công khai hoặc chạy nhiều instance, cần bổ sung giới hạn dùng chung và kiểm thử bảo mật. Hướng dẫn này không thay thế việc nhóm kiểm tra an toàn và vận hành trước khi công bố.
