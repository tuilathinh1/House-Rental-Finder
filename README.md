# House Rental Finder

**Công nghệ chính:** React + Vite cho frontend, Spring Boot cho backend và MySQL cho database. Giao diện Thymeleaf cũ vẫn còn trong project để đối chiếu. Xem [định hướng và phân công](docs/00-DINH-HUONG-REACT-SPRING-MYSQL.docx); nhóm cần cập nhật minh chứng và kết quả thực tế trước khi nộp.

Mở thư mục chứa `pom.xml` bằng IntelliJ IDEA hoặc VS Code và chọn JDK 17 trở lên. Project dùng Maven 3.6.3 trở lên, Node.js 24 và MySQL 8. Frontend React nằm trong `frontend/`, mã Java ở `src/main/java/`. Xem [yêu cầu hệ thống Spring Boot 4.1](https://docs.spring.io/spring-boot/4.1/system-requirements.html).

## Không biết mở thư mục nào?

Mở [00-BAT-DAU-O-DAY.docx](00-BAT-DAU-O-DAY.docx) để xem sơ đồ thư mục và phần phụ trách của ba bạn. Trong project:

| Bạn muốn tìm | Mở thư mục |
| --- | --- |
| Phần xử lý bằng Java | [src/main/java/com/university/houserental/](src/main/java/com/university/houserental/) |
| Giao diện React | [frontend/src/](frontend/src/) |
| Giao diện các trang | [src/main/resources/templates/](src/main/resources/templates/) |
| CSS, JavaScript và hình ảnh | [src/main/resources/static/](src/main/resources/static/) |
| Các bài kiểm thử | [src/test/](src/test/) |
| Database và sơ đồ quan hệ | [database/](database/) |
| Báo cáo, slide và phân công | [docs/](docs/) |

## Nhóm bắt đầu từ đây

1. Giải nén project, mở thư mục có `pom.xml`, rồi làm theo mục **Chạy thử** bên dưới.
2. Ba bạn đọc [phân công và câu hỏi ôn tập](docs/Phan-cong-kiem-thu-3-nguoi.docx): bạn 1 phụ trách tài khoản, bạn 2 phụ trách tin nhà, bạn 3 phụ trách lịch xem và kiểm thử.
3. Dùng [báo cáo Word](docs/Bao-cao-ky-thuat-ban-thao.docx) và [slide](docs/House-Rental-Finder-Thuyet-trinh-moi.pptx) để chỉnh sửa; bổ sung tên, kết quả và hình ảnh nhóm tự kiểm tra.
4. Xem [việc cần đối chiếu với đề](docs/Doi-chieu-yeu-cau-va-viec-con-lai.docx) và [hướng dẫn tự triển khai](docs/Huong-dan-trien-khai.docx) trước khi nộp.
5. Muốn làm chung trên GitHub, xem mục **Làm việc chung trên GitHub** bên dưới.

## Liên hệ với Lab 7–9

- **Lab 7 – Spring MVC và CRUD:** Theo dõi một tin nhà từ `controller/web/ListingController.java`, qua `service/ListingService.java` và `repository/ListingRepository.java`, đến giao diện `templates/listings/`.
- **Lab 8 – API, bảo mật và phân trang:** Xem `controller/api/ListingApiController.java`, `config/SecurityConfig.java` và `docs/API.md`. Project dùng phiên đăng nhập và CSRF; khi trình bày cần giải thích cấu hình thực tế, không mặc định giống hệt bài lab.
- **Lab 9 – Kiểm thử:** Xem `src/test/java/.../controller/ListingApiControllerTest.java`, `HouseRentalIntegrationTest.java` và `ViewingConcurrencyTest.java`. Các bài kiểm tra controller, tích hợp cơ sở dữ liệu và xử lý lịch đồng thời.

## Chạy React với MySQL

1. Bật MySQL 8. Trong MySQL Workbench, chạy câu lệnh sau để tạo database trống nếu chưa có:

   ```sql
   CREATE DATABASE IF NOT EXISTS house_rental_finder CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. Mở PowerShell trong thư mục có `pom.xml`. Nhập tên tài khoản MySQL và mật khẩu của chính bạn; mật khẩu được nhập ẩn và chỉ đặt trong cửa sổ hiện tại:

   ```powershell
   $env:DB_USERNAME = "root"
   $mysqlSecret = Read-Host "Mat khau MySQL" -AsSecureString
   $env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', $mysqlSecret).Password
   mvn spring-boot:run "-Dspring-boot.run.profiles=demo"
   ```

   Đổi `root` nếu bạn dùng tài khoản MySQL khác. Profile `demo` tạo dữ liệu khi database mới; dữ liệu sẽ được lưu trong MySQL. Nếu dùng database cũ, sao lưu và kiểm tra hướng dẫn migration ở `database/update-listing-moderation.sql` trước. Không chạy lại migration trên database đã cập nhật.

3. Mở **PowerShell thứ hai**, vào thư mục `frontend`, cài thư viện và chạy React:

   ```powershell
   cd frontend
   npm ci
   npm run dev
   ```

4. Mở địa chỉ Vite in ra, thường là [http://localhost:5173](http://localhost:5173). Giữ cả hai cửa sổ mở. Dùng `Ctrl+C` ở từng cửa sổ để dừng. Cùng một địa chỉ `localhost` nên được dùng xuyên suốt để cookie đăng nhập hoạt động.

Các tài khoản demo là `demo-owner@example.com`, `demo-tenant@example.com` và `demo-admin@example.com`; mật khẩu mặc định `demo1234` chỉ dùng trong môi trường demo riêng. Nếu đã đặt `DEMO_PASSWORD`, giá trị đó thay thế mật khẩu mặc định. Với MySQL đã có các tài khoản demo, đổi biến môi trường không thay đổi mật khẩu đã lưu.

### Tình trạng chuyển đổi

React hiện có đăng ký hai bước, đăng nhập, tìm kiếm, xem tin/ảnh, đăng và quản lý tin, yêu thích, lịch xem, đánh giá, thông báo, hồ sơ, xuất CSV và duyệt tin/quản lý tài khoản. Các màn hình lịch, tin của tôi, tài khoản và đánh giá có lọc và phân trang. Thống kê và nhật ký quản trị mới ở mức cơ bản. Giao diện cũ vẫn ở `http://localhost:8080` để đối chiếu. Cần tiếp tục kiểm thử đầy đủ trên MySQL và đối chiếu các chức năng cần nộp.

### Chạy thử không cần MySQL

Chỉ để thử và kiểm thử, có thể chạy backend với `mvn spring-boot:run "-Dspring-boot.run.profiles=h2,demo"` rồi chạy React như bước 3. H2 ở bộ nhớ sẽ mất dữ liệu khi dừng. `mvn test` chạy bộ kiểm thử H2 riêng; `npm run build` trong `frontend` kiểm tra bản build React.

Docker Compose có cấu hình frontend tại cổng 8088 cùng backend và MySQL; cần tạo `.env` từ `.env.example` trước. Cấu hình Docker cần được kiểm tra trên máy có Docker trước khi triển khai.

## Tham khảo phiên bản Thymeleaf trước đây

Trong PowerShell, từ thư mục `House-Rental-Finder`, chạy:

```powershell
mvn test
node --test src/test/js/*.test.cjs
mvn spring-boot:run
```

Đăng ký có hai bước: thông tin cá nhân, sau đó mật khẩu và xác nhận mật khẩu. Nếu tắt JavaScript, tất cả trường vẫn hiện trên cùng biểu mẫu; máy chủ luôn kiểm tra. Chưa có email xác minh. Các biểu mẫu đăng ký, tạo và sửa lịch xem, tạo và sửa đánh giá hiển thị trạng thái đang gửi và chặn gửi lặp trong cùng trang khi JavaScript được bật. Đây là hỗ trợ giao diện, không bảo đảm chống gửi trùng từ nhiều tab hoặc nhiều thiết bị.

Mở [trang chủ cũ](http://localhost:8080/) để xem giao diện Thymeleaf. Cấu hình mặc định hiện dùng MySQL; chỉ dùng H2 khi bật profile `h2`.

Kiểm tra công cụ bằng `java -version`, `mvn -version` và `node -v`. Lệnh `mvn -version` cho biết JDK Maven thực sự dùng, có thể khác JDK đã chọn trong IDE. Nếu chưa cài Node.js, vẫn có thể chạy ứng dụng và bộ kiểm thử Java bằng Maven; cần Node.js để chạy kiểm thử JavaScript.

Để chạy với dữ liệu giả lập, bật profile `demo`. Mật khẩu mặc định của tài khoản mẫu là `demo1234`, chỉ dùng trên máy riêng để học:

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Đăng nhập bằng `demo-owner@example.com`, `demo-tenant@example.com` hoặc `demo-admin@example.com`, cùng mật khẩu `demo1234` nếu chưa đặt biến `DEMO_PASSWORD`. Có thể đặt biến này thành mật khẩu khác từ 8 ký tự trước khi chạy. Trên database mới, profile tạo 122 tài khoản giả lập, 100 tin, 160 lịch, 100 đánh giá, 20 tin yêu thích và 30 thông báo kèm tiện nghi. Ba ảnh minh họa do AI tạo được dùng luân phiên cho các tin; nhà và ảnh không đại diện cho bất động sản thật. Profile không tạo lại dữ liệu nếu tài khoản mẫu chính đã tồn tại. Khi dùng H2, dữ liệu được tạo lại sau lần khởi động tiếp theo.

Tin mới cần quản trị viên duyệt tại `/admin/listings`. Chủ nhà có thể sửa tin bị từ chối để gửi lại. Với MySQL cũ, sao lưu và xem `database/update-listing-moderation.sql` trước khi cập nhật; không chạy script trên schema mới.

Đăng nhập thành công hoặc thất bại được ghi vào log ứng dụng cùng dấu thời gian và SHA-256 của email nhập vào; log không ghi mật khẩu hoặc email nguyên văn. Mã băm cố định vẫn có thể bị đoán từ danh sách email, nên cần giới hạn quyền xem log. Đây là log ứng dụng, không nằm trong bảng nhật ký thao tác. Đăng nhập được giới hạn 10 lần gửi trong 10 phút cho mỗi địa chỉ kết nối; lần tiếp theo trả HTTP 429 và thời gian chờ. Giới hạn hiện lưu trong bộ nhớ của từng tiến trình, đặt lại khi khởi động và không dùng thông tin `X-Forwarded-For` do trình duyệt tự gửi. Nếu chạy sau proxy hoặc nhiều máy chủ, cần cấu hình proxy đáng tin cậy và dùng bộ giới hạn dùng chung (ví dụ Redis hoặc tại gateway) trước khi triển khai công khai. Người dùng chung một địa chỉ mạng có thể cùng bị ảnh hưởng.

Ứng dụng gửi Content-Security-Policy giới hạn tài nguyên cùng nguồn, chặn nhúng trang vào khung và hạn chế nguồn gửi biểu mẫu. Các hộp xác nhận cần JavaScript; nếu người dùng tắt JavaScript, thao tác vẫn gửi trực tiếp nên cần xem lại nội dung nút trước khi nhấn.

Để tạo tài khoản quản trị ban đầu, đặt biến môi trường trước khi chạy ứng dụng. Mật khẩu cần ít nhất 12 ký tự và tối đa 72 byte UTF-8:

```powershell
$env:APP_ADMIN_EMAIL = "admin@example.com"
$env:APP_ADMIN_PASSWORD = "ThayBangMatKhauRieng"
mvn spring-boot:run
```

Đăng nhập rồi mở `/admin/accounts`. Quản trị viên có thể tạo tài khoản cho cả ba vai trò, sửa họ tên và số điện thoại, tìm theo tên, email, điện thoại, vai trò và trạng thái, đổi vai trò hoặc ngừng hoạt động tài khoản khác. Các thay đổi thông tin do quản trị viên thực hiện được ghi vào nhật ký. Danh sách hỗ trợ sắp xếp và phân trang. Tài khoản ban đầu chỉ được tạo nếu email chưa tồn tại. Khi tạo tài khoản cho người khác, hãy chuyển mật khẩu tạm qua kênh an toàn và nhắc họ đổi mật khẩu. Không đưa mật khẩu thật vào Git.

Khi mật khẩu, vai trò hoặc trạng thái hoạt động thay đổi, các phiên cũ bị yêu cầu đăng nhập lại ở lần truy cập tiếp theo. Đổi quyền rồi đổi lại hoặc khóa rồi mở lại không khôi phục phiên cũ.

Khi nhóm cần lưu dữ liệu giữa các lần chạy, tạo database MySQL riêng tên `house_rental_finder`, đặt hai biến môi trường `DB_USERNAME`, `DB_PASSWORD` cho tài khoản có quyền trên database đó, rồi chạy `mvn spring-boot:run "-Dspring-boot.run.profiles=mysql"`. Có thể đặt `DB_URL` nếu dùng tên database hoặc địa chỉ khác.

File `database/schema.sql` mô tả cấu trúc MySQL hiện tại và chỉ dùng để khởi tạo một database trống. Ứng dụng cũng có thể tạo bảng bằng Hibernate khi chạy profile `mysql`. Dữ liệu thử được tạo bằng profile `demo`; có thể bật cùng lúc hai profile bằng `-Dspring-boot.run.profiles=mysql,demo` sau khi đặt các biến môi trường tương ứng.

Schema mới có các ràng buộc CHECK cho vai trò, giá/diện tích/số phòng/trạng thái tin, điểm đánh giá và trạng thái lịch. Với database cũ, không mặc định rằng Hibernate sẽ bổ sung các CHECK này: sao lưu, kiểm tra dữ liệu và tên constraint hiện có rồi xem hướng dẫn trong `database/add-check-constraints.sql`. Script dành cho MySQL 8.0.16 trở lên, chạy một lần trên schema cũ; không chạy trên database mới đã nhập `schema.sql`.

Đánh giá có thêm hai điểm tùy chọn về sạch sẽ và độ chính xác của tin. Với database cũ chưa có hai cột này, sao lưu và xem `SHOW CREATE TABLE reviews` trước khi áp dụng một lần `database/add-review-dimensions.sql` trên MySQL 8.0.16 trở lên. Không chạy script trên schema mới hoặc sau khi Hibernate đã thêm cột; nếu database ở trạng thái một phần, cần kiểm tra và xử lý riêng. Đánh giá cũ giữ giá trị trống, không tự gán điểm. Hibernate `ddl-auto=update` không thay thế migration có phiên bản.

Tài liệu API JSON tìm kiếm và quản lý tin, cùng danh sách tiện nghi nằm trong [docs/API.md](docs/API.md), cùng bản mô tả [OpenAPI](docs/openapi.yaml).

[Sơ đồ kiến trúc, ERD và luồng lịch xem](docs/So-do-va-thiet-ke.md) có nguồn Mermaid chỉnh sửa được. Bản ảnh gồm [kiến trúc](docs/diagrams/Kien-truc-he-thong.png), [luồng lịch](docs/diagrams/Luong-lich-xem.png) và [quan hệ dữ liệu](database/ERD-quan-he-hien-tai.png); báo cáo Word đã có các hình này. Khi sửa mã hoặc Mermaid, nhóm cần cập nhật ảnh tương ứng.

[Bản thảo báo cáo kỹ thuật Word có thể chỉnh sửa](docs/Bao-cao-ky-thuat-ban-thao.docx) và [nguồn Markdown](docs/Bao-cao-ky-thuat-ban-thao.md) là bản thảo cho cả nhóm; cần bổ sung minh chứng và kiểm tra lại độ dài sau khi chỉnh sửa.

Slide làm việc mới nhất có [bản PowerPoint chỉnh sửa được](docs/House-Rental-Finder-Thuyet-trinh-moi.pptx). Phần ghi chú trình bày nằm trong PowerPoint. Nhóm cần cập nhật tên và kết quả mới trước khi nộp.

Xem [hướng dẫn chạy và tự triển khai bằng Word](docs/Huong-dan-trien-khai.docx) hoặc [nguồn Markdown](docs/DEPLOYMENT.md) hoặc [quy trình làm việc nhóm](docs/CONTRIBUTING.md). Docker Compose và GitHub Actions được cung cấp để nhóm sử dụng; cấu hình chưa tự tạo ứng dụng công khai.

Có thể kiểm tra nhiều luồng qua HTTP bằng [hướng dẫn kiểm tra cục bộ](docs/Kiem-thu-HTTP.md); script tạo dữ liệu thử và chỉ nên chạy trên H2 mới, riêng biệt.

Lịch xem mới hiển thị thời điểm gửi, khác với thời gian hẹn. Dữ liệu cũ chưa có thời điểm gửi vẫn để trống. Với MySQL cũ, sao lưu và kiểm tra `SHOW CREATE TABLE viewing_requests` trước khi áp dụng một lần `database/add-viewing-created-at.sql`; không chạy nếu cột đã tồn tại hoặc database đã dùng schema mới.

Lịch đã xác nhận của cùng chủ nhà phải cách nhau ít nhất một giờ, kể cả khi thuộc các tin khác nhau. Các người thuê khác nhau vẫn có thể gửi yêu cầu đang chờ trùng giờ; khi chủ nhà xác nhận, hệ thống kiểm tra lại và từ chối lịch bị xung đột. Cùng một người không thể tạo hoặc sửa thành hai yêu cầu đang chờ hoặc đã xác nhận cho cùng tin tại cùng thời điểm; sau khi hủy hoặc bị từ chối có thể đặt lại. Hủy lịch sẽ giải phóng khung giờ.

Yêu cầu đang chờ sau giờ hẹn được tác vụ nền chuyển sang `EXPIRED`, ghi nhật ký và thông báo cho người thuê. Tác vụ bắt đầu sau 60 giây, chạy mỗi 5 phút và xử lý tối đa 100 yêu cầu mỗi lần, nên trạng thái có thể cập nhật trễ khi có nhiều yêu cầu. Có thể tắt bằng cấu hình `app.viewing-expiration.enabled=false`; đồng hồ và múi giờ máy chủ phải được cấu hình đúng.

Trong mục lịch xem, người thuê và chủ nhà có thể kết hợp bộ lọc tên tin, khu vực, trạng thái và khoảng ngày. Chủ nhà có thêm bộ lọc tên người thuê. Mỗi người chỉ xem được các lịch thuộc tài khoản của mình; danh sách hỗ trợ sắp xếp chính, sắp xếp phụ khi bằng nhau và phân trang. Người thuê có thể sửa thời gian hoặc lời nhắn của yêu cầu đang chờ trước giờ xem; chủ nhà được thông báo khi yêu cầu thay đổi. Nếu ngày giờ gửi lên sai định dạng, biểu mẫu giải thích lỗi và giữ lời nhắn; máy chủ vẫn kiểm tra quyền khi sửa lịch.

Trang chủ hiển thị số thông báo chưa đọc và kiểm tra lại mỗi 15 giây khi tab đang hiển thị, hoặc khi người dùng quay lại tab. Trong trung tâm thông báo, người nhận có thể đánh dấu đã đọc hoặc chưa đọc. Đây là cập nhật định kỳ, có thể trễ; nếu tắt JavaScript, cần tải lại trang.

Trang đánh giá của mỗi tin có thể lọc theo người viết, từ khóa, số sao và khoảng ngày; kết quả hỗ trợ phân trang và sắp xếp chính, phụ. Người thuê được viết đánh giá khi đã có lịch xem được xác nhận và đến giờ, và chỉ sửa hoặc xóa đánh giá của mình.

Chủ nhà có thể tìm trong danh sách tin của mình theo tên, khu vực, trạng thái và khoảng giá, đồng thời sắp xếp và phân trang. Khi tìm tin, có thể chọn thứ tự chính theo thời gian hoặc giá, rồi chọn diện tích hoặc số phòng ngủ làm tiêu chí phụ khi giá trị chính bằng nhau. Các tiêu chí được giữ khi chuyển trang. Trên trang kết quả, JavaScript tô sáng phần tên tin và khu vực khớp với từ khóa đã tìm; khi tắt JavaScript, nội dung vẫn hiển thị bình thường.

Khách có thể chọn tên tin trong kết quả tìm kiếm để mở trang chi tiết, xem mô tả, tiện nghi và toàn bộ ảnh của tin đang hiển thị. Tin đã ẩn không có trang chi tiết, ảnh hoặc danh sách đánh giá công khai và không nhận đánh giá mới; dữ liệu đánh giá cũ vẫn được giữ.

Khi chủ nhà chọn ảnh cho tin, trình duyệt có thể hiển thị ảnh xem trước và báo sớm nếu file quá 2 MB hoặc có kiểu không phù hợp. Ảnh chỉ được lưu sau khi nhấn tải lên và vượt qua kiểm tra nội dung ở máy chủ. Với lỗi kiểm tra nội dung hoặc tin đã ẩn, trang quản lý hiển thị lý do và yêu cầu chọn lại ảnh; tệp vượt giới hạn multipart có thể được báo ở trang lỗi chung.

## Chọn đúng thư mục

| Thư mục | Nội dung |
| --- | --- |
| `src/main/resources/templates/` | Trang chủ và các nhóm trang `listings/` (tìm, đăng, sửa tin), `viewings/` (yêu cầu xem), `auth/` (đăng nhập). |
| `src/main/resources/static/` | File CSS, JavaScript và ảnh trong `css/`, `js/`, `images/`. |
| `src/main/java/com/university/houserental/controller/` | `web/` trả về trang Thymeleaf. `api/` trả về JSON. Cả hai gọi chung service. |
| `…/houserental/entity/`, `…/houserental/repository/` | Các bảng Account, Listing, ViewingRequest và truy vấn JPA theo ERD. |
| `…/houserental/service/` | Nghiệp vụ tìm nhà, quản lý tin, gửi và xác nhận yêu cầu. |
| `…/houserental/dto/`, `…/houserental/exception/` | Dữ liệu form, request, response và xử lý lỗi. |
| `…/houserental/config/` | Cấu hình Spring Security. Quy tắc ban đầu cho khách mở trang chủ và tài nguyên tĩnh. |
| `src/test/java/com/university/houserental/` | `service/` cho Mockito, `repository/` cho JPA/H2, `controller/` cho MockMvc. |

## Phân công kiểm tra cho ba người

Xem [bản Word phân công và kiểm tra cho ba thành viên](docs/Phan-cong-kiem-thu-3-nguoi.docx) hoặc [nguồn Markdown](docs/Ban-giao-ba-thanh-vien.md). Xem thêm [đối chiếu yêu cầu và việc cần hoàn thiện](docs/Doi-chieu-yeu-cau-va-viec-con-lai.docx) trước khi nộp.

| Người | Bắt đầu ở đâu | Phần bàn giao đầu tiên |
| --- | --- | --- |
| 1 · Tài khoản và phân quyền | `Account`, `AccountService`, `SecurityConfig`, `AuthController`, `AdminController` | Kiểm tra đăng ký, đăng nhập, vai trò, khóa tài khoản và giải thích BCrypt, CSRF, phiên đăng nhập. |
| 2 · Tin nhà và tìm kiếm | `Listing`, `ListingService`, `ListingController`, `ListingApiController`, `templates/listings/` | Kiểm tra đăng, sửa, ẩn tin, bộ lọc và API. Giải thích JPA, phân trang và quyền chủ sở hữu. |
| 3 · Hẹn xem và kiểm thử | `ViewingRequest`, `ViewingService`, `ViewingController`, `templates/viewings/`, `src/test/` | Kiểm tra luồng gửi và xác nhận lịch, chạy test, giải thích các trường hợp 403, xung đột trạng thái và test Mockito. |

Ba bạn thống nhất model và cách xác định tài khoản đang đăng nhập trước khi sửa các phần liên quan.

Project đã có các luồng chính, 10 bảng dữ liệu và tài liệu làm việc. Nhóm cần tiếp tục đối chiếu các tiêu chí còn chưa xác minh, kiểm tra giao diện, bổ sung minh chứng thật và tự triển khai công khai trước khi nộp.

## Làm việc chung trên GitHub

Giải nén gói project vào thư mục riêng, mở terminal tại thư mục chứa `pom.xml`, sau đó tạo repository GitHub trống và chạy:

```powershell
git init -b main
git add .
git commit -m "Initial Spring Boot project"
git remote add origin URL_REPOSITORY_CUA_BAN
git push -u origin main
```

Thay `URL_REPOSITORY_CUA_BAN` bằng URL của repository. Mời hai bạn cùng nhóm vào repository trong phần Settings → Collaborators. Sau khi nhận lời mời, mỗi bạn clone repository về máy và làm theo mục Chạy thử.

`.gitignore` loại trừ file cấu hình bí mật, kết quả build và các bản tài liệu cũ được giữ lại trên máy. Dùng các file Word và PowerPoint được liên kết ở trên; kiểm tra `git status` trước khi commit để xác nhận đúng file nhóm muốn chia sẻ.

Mỗi người có thể tạo nhánh riêng bằng `git switch -c ten-nhanh`, commit thay đổi và push nhánh lên GitHub. Tạo pull request để ít nhất một thành viên khác xem trước khi gộp vào `main`.

Các trang tìm tin, lịch xem, đánh giá và tài khoản hiển thị tổng số và khoảng kết quả đang xem; với trang rỗng không hiển thị khoảng không hợp lệ.

Biểu mẫu tạo đánh giá kiểm tra số sao và nội dung trên máy chủ. Nếu chưa đủ điều kiện hoặc đã đánh giá, trang giải thích lý do và giữ lại nội dung để người dùng xem lại; quyền và điều kiện vẫn được kiểm tra trong service.
