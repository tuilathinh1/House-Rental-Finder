# HOUSE RENTAL FINDER

## PHÂN CÔNG VÀ KIỂM TRA - BẢN LÀM VIỆC

Tài liệu này đề xuất ba phần để các thành viên tự đọc, chạy, kiểm tra, sửa và giải thích. Nhóm tự điền tên và thống nhất phạm vi thực tế; không coi phân công dưới đây là bằng chứng một người đã hoàn thành công việc.

## Bảng phân công nhanh

| Thành viên | Việc chính | File bắt đầu và phần chuẩn bị |
| --- | --- | --- |
| Người 1 — tên: … | Tài khoản, đăng nhập, hồ sơ, quản trị và bảo mật. | `AccountService.java`, `SecurityConfig.java`, `AuthController.java`. Báo cáo mục 2 và 5.2; slide 1–3. |
| Người 2 — tên: … | Tin nhà, tìm kiếm, ảnh, API, database và sơ đồ. | `ListingController.java`, `ListingService.java`, `ListingRepository.java`, `database/schema.sql`. Báo cáo mục 3–4; slide 4–8. |
| Người 3 — tên: … | Lịch xem, chống trùng, đánh giá, thông báo và kiểm thử. | `ViewingController.java`, `ViewingService.java`, `ReviewService.java`, `src/test/`. Báo cáo mục 5.1 và 6–8; slide 9–11. |

Cả nhóm điền đóng góp thực tế, hoàn thiện báo cáo mục 9–10, chuẩn bị demo và hỏi đáp ở slide 12–13. Mỗi bạn đọc mục 2, 3 hoặc 4 bên dưới để xem danh sách kiểm tra, câu hỏi và phần bàn giao. File Java nằm trong `src/main/java/com/university/houserental/`; giao diện nằm trong `src/main/resources/templates/`.

## 1. Trước khi chia việc

- Cả nhóm đọc README, docs/So-do-va-thiet-ke.md và docs/Kiem-thu-HTTP.md. Mở đúng thư mục chứa pom.xml.
- Chạy mvn test và, nếu có Node.js, node --test src/test/js/*.test.cjs. Ghi ngày giờ, phiên bản mã, hệ điều hành và kết quả thật.
- Tạo nhánh riêng cho từng thay đổi. Một thành viên khác đọc pull request và chạy lại các kiểm tra liên quan. Không chia sẻ hoặc đưa mật khẩu thật, file .env, dữ liệu cá nhân lên Git.
- H2 mặc định mất dữ liệu khi ứng dụng dừng. Profile demo là dữ liệu giả lập và mọi tài khoản mẫu dùng chung mật khẩu do người chạy đặt; chỉ dùng trong môi trường riêng.
- Khi phát hiện lỗi, ghi bước tái hiện, vai trò, dữ liệu đầu vào, kết quả thực tế, kết quả mong đợi và phiên bản mã. Sau khi sửa, chạy lại tình huống cũ và kiểm thử liên quan.

## 2. Thành viên 1 - tài khoản và bảo mật

### 2.1 Phạm vi và tệp cần đọc

Tên thành viên: cần nhóm bổ sung. Phụ trách đăng ký, đăng nhập, hồ sơ, quản trị tài khoản và các quy tắc phiên. Bắt đầu tại entity/Account.java, security/AccountPrincipal.java, service/AccountService.java, config/SecurityConfig.java, config/AdminBootstrap.java, config/ViewingExpirationJob.java (để hiểu actor SYSTEM), controller/web/AuthController.java, ProfileController.java và AdminController.java. Giao diện ở templates/auth và templates/admin.

### 2.2 Danh sách tự kiểm tra

- [ ] Tạo một người thuê và một chủ nhà qua hai bước. Thử email trùng, email sai, mật khẩu ngắn, mật khẩu xác nhận không khớp và vai trò không hợp lệ; thử lại khi tắt JavaScript.
- [ ] Đăng nhập, đăng xuất, sửa tên và số điện thoại; thử mật khẩu cũ sai rồi đổi thành công.
- [ ] Mở hai phiên cùng tài khoản. Sau khi đổi mật khẩu ở một phiên, thử phiên còn lại và xác nhận phải đăng nhập lại.
- [ ] Tạo quản trị viên theo README. Tạo một tài khoản thử từ trang quản trị; lọc theo tên, email, điện thoại, vai trò và trạng thái, rồi thử sắp xếp phụ.
- [ ] Khóa rồi mở lại tài khoản thử; đổi vai trò rồi đổi lại. Kiểm tra phiên được tạo trước các thay đổi không được dùng lại.
- [ ] Thử tài khoản người thuê truy cập trang hoặc gửi yêu cầu tới chức năng quản trị. Kiểm tra hành vi với người chưa đăng nhập.
- [ ] Kiểm tra quy tắc giới hạn đăng nhập trong môi trường thử, không dùng tài khoản hoặc mạng thật. Sau khi vượt giới hạn, kiểm tra HTTP 429 và Retry-After.
- [ ] Xem form POST có CSRF token và trang có Content-Security-Policy. Kiểm tra nhật ký sau khi tạo tài khoản và thay quyền.

Chạy riêng: mvn test '-Dtest=AdminDashboardTest,HomePageTest,LoginRateLimitWebTest,LoginRateLimiterTest'. Sau đó chạy toàn bộ mvn test. Đọc thêm các ca tài khoản trong HouseRentalIntegrationTest và phép thử đồng thời trong ViewingConcurrencyTest.

### 2.3 Câu hỏi có thể được hỏi

Vì sao dùng BCrypt? Mật khẩu không được lưu nguyên văn. PasswordEncoder tạo hash có salt và so khớp khi đăng nhập. Cần đọc cấu hình và giải thích được điều này bằng mã thực tế, không đưa hash hoặc mật khẩu thật vào báo cáo.

Vì sao đổi vai trò rồi đổi về vẫn phải đăng nhập lại? securityVersion tăng khi mật khẩu, vai trò hoặc trạng thái hoạt động thay đổi. Bộ lọc so phiên với phiên bản hiện tại; dù vai trò trở lại giá trị cũ, phiên bản đã khác. Các cập nhật tài khoản lấy khóa để tránh ghi đè thay đổi đồng thời.

Giới hạn đăng nhập có thay thế bảo vệ tại proxy không? Không. Hiện giới hạn theo địa chỉ kết nối trong bộ nhớ mỗi tiến trình; nhiều máy chủ hoặc proxy cần cấu hình nguồn đáng tin và bộ giới hạn dùng chung. Nếu nhiều người cùng địa chỉ mạng, họ có thể dùng chung hạn mức. Đăng nhập thành công hoặc thất bại được ghi trong log ứng dụng; log lưu SHA-256 của email thay vì email nguyên văn và không lưu mật khẩu. Mã băm vẫn có thể bị đoán, vì vậy phải hạn chế quyền xem log.

### 2.3.1 Câu hỏi bổ sung về tài khoản

Hai bước đăng ký có phải xác minh email không? Không. Bước một thu thập họ tên, email và vai trò; bước hai nhận mật khẩu và mật khẩu xác nhận. Máy chủ kiểm tra định dạng và sự trùng khớp, nhưng ứng dụng chưa gửi liên kết xác minh tới hộp thư. Xem RegistrationForm và AuthController; thử nhập hai mật khẩu khác nhau.

Nếu người dùng sửa HTML để tự chọn ADMIN thì sao? Đăng ký công khai chỉ chấp nhận TENANT hoặc LANDLORD ở form và trong AccountService. Thử gửi trực tiếp vai trò ADMIN tới /register với CSRF hợp lệ và kiểm tra không tạo tài khoản. Trang quản trị có luồng tạo tài khoản riêng được giới hạn quyền ADMIN.

CSRF token giải quyết vấn đề gì? Nó giúp máy chủ kiểm tra yêu cầu thay đổi dữ liệu có token hợp lệ gắn với phiên. Spring Security bảo vệ form POST và các yêu cầu ghi API. Thử gửi một POST không có token; không được suy ra token thay thế kiểm tra vai trò hay quyền sở hữu.

Khóa tài khoản đang đăng nhập có hiệu lực khi nào? Bộ lọc đọc lại thông tin tài khoản trong các yêu cầu được xác thực. Khi tài khoản bị vô hiệu hoặc securityVersion thay đổi, phiên cũ bị vô hiệu tại yêu cầu tiếp theo và người dùng cần đăng nhập lại. Kiểm tra bằng hai phiên độc lập; đừng khẳng định phiên đang mở sẽ tự biến mất ngay khi chưa có yêu cầu mới.

Giới hạn đăng nhập có được lưu trong database không? Không. Bộ giới hạn hiện lưu trong bộ nhớ của một tiến trình, theo địa chỉ kết nối, và đặt lại khi ứng dụng khởi động lại. Trước khi dùng nhiều máy chủ hoặc reverse proxy cần có giới hạn dùng chung và cấu hình nguồn đáng tin; nhóm chưa chứng minh giải pháp này chịu được tấn công phân tán.

Khi giảng viên hỏi em đã làm gì, trả lời thế nào? Nêu việc cá nhân đã thực sự đọc, sửa hoặc kiểm tra, chỉ đến nhánh và commit thật, rồi mô tả một vấn đề đã gặp và cách xác minh. Các câu trả lời trong tài liệu là gợi ý kỹ thuật; mỗi người cần tự kiểm chứng và không nhận công việc chưa thực hiện.

### 2.4 Bàn giao

Ghi kết quả của từng ô, các lỗi hoặc thay đổi đã kiểm thử, tên nhánh và liên kết pull request thật. Cập nhật README hoặc tài liệu bảo mật khi thay đổi hành vi. Không đánh dấu hoàn thành nếu chưa trực tiếp chạy lại.

## 3. Thành viên 2 - tin nhà, ảnh và cơ sở dữ liệu

### 3.1 Phạm vi và tệp cần đọc

Tên thành viên: cần nhóm bổ sung. Đọc entity/Listing.java, Amenity.java, ListingPhoto.java, repository/ListingRepository.java, service/ListingService.java, ListingPhotoService.java, ListingExportService.java, controller/web/ListingController.java và controller/api/ListingApiController.java. Đọc database/schema.sql, database/add-check-constraints.sql, docs/API.md và docs/So-do-va-thiet-ke.md.

### 3.2 Danh sách tự kiểm tra

- [ ] Tạo và sửa tin với tiêu đề, địa chỉ, giá, diện tích, số phòng và tiện nghi. Làm mới trang để kiểm tra dữ liệu được lưu.
- [ ] Thử tiêu đề toàn khoảng trắng, giá âm, diện tích bằng 0, số phòng vượt giới hạn và nội dung quá dài. Kiểm tra cả phản hồi biểu mẫu lẫn kiểm tra máy chủ.
- [ ] Tải và xem ảnh; thử ảnh giả, quá lớn, vượt giới hạn và xóa từ tài khoản khác. Sau khi ẩn tin, kiểm tra trang chi tiết, ảnh, đánh giá trả 404, không nhận đánh giá mới và giữ đánh giá cũ.
- [ ] Khi một tin đã có bốn ảnh, thử hai lượt tải ảnh hợp lệ đồng thời. Kiểm tra chỉ một lượt thành công và tin có tối đa năm ảnh; đọc phép thử trong ViewingConcurrencyTest.
- [ ] Lọc tên, khu vực, giá tối thiểu/tối đa, phòng ngủ, diện tích và tiện nghi. Kiểm tra sắp xếp chính và phụ, kích thước trang và điều kiện còn được giữ khi chuyển trang.
- [ ] Kiểm tra API tìm kiếm, chi tiết, tiện nghi và POST/PUT/DELETE tin; thử CSRF, quyền chủ sở hữu, dữ liệu sai và tin đã ẩn theo docs/API.md.
- [ ] Xuất CSV của chủ nhà. Thử dấu phẩy, dấu ngoặc kép và nội dung bắt đầu bằng ký tự có thể tạo công thức trong ứng dụng bảng tính.
- [ ] Lưu trữ mềm tin và xác nhận tin biến mất khỏi tìm kiếm công khai. Phối hợp thành viên 3 kiểm tra các lịch đang chờ liên quan.
- [ ] Dùng database thử riêng để kiểm tra schema, khóa ngoại, CHECK, chỉ mục và hướng dẫn migration. Không chạy script migration trên database đã có constraint cùng tên.
- [ ] Chạy profile demo trên database riêng, kiểm tra số bản ghi và tính nhất quán; giải thích dữ liệu là giả lập, không phải tin nhà được xác minh.

Chạy riêng: mvn test '-Dtest=ListingApiControllerTest,ListingFormWebTest,ListingExportServiceTest,DemoDataBootstrapTest'. Chạy node --test src/test/js/*.test.cjs để kiểm tra các script giao diện. Sau đó chạy toàn bộ mvn test.

### 3.3 Câu hỏi có thể được hỏi

Quan hệ nhiều-nhiều được lưu thế nào? Listing và Amenity dùng listing_amenities; hai khóa ngoại tạo khóa chính ghép. Favorite cũng nối tài khoản và tin, đồng thời có thời điểm tạo và ràng buộc duy nhất theo cặp.

Vì sao cần DTO trong API? ListingResponse chọn những trường cần công bố và tránh đưa trực tiếp cấu trúc entity cùng quan hệ lazy ra ngoài. PageResponse giữ hợp đồng phân trang rõ ràng.

Kiểm tra ảnh gồm những gì? Service kiểm tra quyền chủ tin, số lượng, dung lượng, kiểu nội dung thực tế và số điểm ảnh, sau đó mã hóa lại. Hãy đọc mã và kiểm tra giới hạn thực tế trước khi giải thích.

H2 và MySQL khác gì? H2 mặc định chạy trong bộ nhớ. MySQL lưu bền vững và có hành vi khóa, kiểu dữ liệu, collation khác; nhóm cần kiểm tra riêng trên MySQL. Schema và migration phải được rà soát trước khi dùng với dữ liệu đã tồn tại.

### 3.3.1 Câu hỏi bổ sung về tin nhà và database

Vì sao có controller, service và repository? Controller nhận HTTP và chọn trang hoặc JSON; service xử lý quyền và nghiệp vụ; repository truy vấn dữ liệu. Ví dụ khi ẩn tin, controller chuyển ID và tài khoản phiên cho ListingService, service kiểm tra chủ sở hữu và xử lý lịch chờ. Cần chỉ được các phương thức tương ứng trong mã.

Vì sao không xóa hẳn tin? Tin được chuyển sang ARCHIVED để giữ lịch sử liên quan. Các yêu cầu đang chờ được hủy và thông báo; lịch đã xác nhận vẫn được giữ. Danh sách công khai, trang chi tiết, ảnh và đánh giá công khai không phục vụ tin đã ẩn. Không đồng nhất thao tác này với xóa vật lý trong database.

API ghi tin bảo vệ thế nào? Các phương thức POST, PUT và DELETE yêu cầu phiên có vai trò LANDLORD cùng CSRF token; service còn so chủ sở hữu của tin với người đang đăng nhập. Tài khoản chủ nhà khác bị từ chối. API đọc tin công khai chỉ trả tin AVAILABLE; ví dụ yêu cầu và các mã lỗi nằm trong docs/API.md.

Vì sao không lưu tên tiện nghi lặp trong bảng tin? Amenity là danh mục dùng chung; listing_amenities lưu các cặp khóa tin và tiện nghi để một tin có nhiều tiện nghi và một tiện nghi xuất hiện ở nhiều tin. Cần giải thích khóa chính ghép và khóa ngoại trên sơ đồ; không gọi bảng nối là bản sao của dữ liệu tiện nghi.

Chỉ mục có làm mọi truy vấn nhanh không? Không. Chỉ mục có chi phí khi ghi và chỉ có ích tùy điều kiện, thứ tự cột, dữ liệu và kế hoạch truy vấn. Các bộ lọc chứa LIKE với ký tự đại diện đầu chuỗi có thể không dùng chỉ mục B-tree như tìm theo tiền tố. Nhóm cần đo bằng dữ liệu phù hợp và EXPLAIN trước khi kết luận.

Đánh giá cũ có bị tự đặt điểm khi nâng cấp không? Không. Hai trường cleanliness và accuracy có thể để trống, nên dữ liệu cũ không bị gán điểm suy đoán. Trước khi nâng cấp MySQL cũ, đọc README, sao lưu và kiểm tra schema; script add-review-dimensions.sql chỉ dành cho schema chưa có các cột và ràng buộc tương ứng.

### 3.4 Bàn giao

Đính kèm kết quả test thật, thay đổi schema nếu có và cập nhật sơ đồ, API, tài liệu triển khai và dữ liệu demo. Ảnh ERD hiện tại nằm trong database/ERD-quan-he-hien-tai.png; sơ đồ đầy đủ các cột ở docs/So-do-va-thiet-ke.md.

## 4. Thành viên 3 - lịch xem, đánh giá và tích hợp

### 4.1 Phạm vi và tệp cần đọc

Tên thành viên: cần nhóm bổ sung. Đọc entity/ViewingRequest.java, Review.java, Notification.java, service/ViewingService.java, ReviewService.java, NotificationService.java, FavoriteService.java, config/ViewingExpirationJob.java, repository/ViewingRequestRepository.java và controller/web/ViewingController.java. Đọc ViewingConcurrencyTest, ReviewFlowIntegrationTest và các ca liên quan trong HouseRentalIntegrationTest.

### 4.2 Danh sách tự kiểm tra

- [ ] Dùng phiên người thuê gửi yêu cầu tương lai. Sửa thời gian và lời nhắn khi yêu cầu đang chờ; kiểm tra chủ nhà nhận thông báo. So sánh thời điểm gửi với giờ hẹn; dữ liệu cũ có thể không có thời điểm gửi.
- [ ] Chủ nhà xác nhận hoặc từ chối yêu cầu của tin mình. Thử chủ nhà khác và người thuê khác thao tác để kiểm tra quyền sở hữu.
- [ ] Hai người thuê tạo hai yêu cầu gần cùng giờ cho một tin. Xác nhận một yêu cầu, kiểm tra yêu cầu còn lại bị từ chối nếu cách dưới một giờ; hủy lịch hợp lệ rồi kiểm tra lại.
- [ ] Lọc lịch theo tin, khu vực, trạng thái và khoảng ngày; chủ nhà lọc thêm theo người thuê. Thử sắp xếp chính và phụ. Kiểm tra không thấy lịch của người khác.
- [ ] Tạo yêu cầu đang chờ đã đến giờ trong môi trường thử, chờ tác vụ nền và kiểm tra EXPIRED, thông báo và audit. Lịch đã xác nhận không bị chuyển thành hết hạn.
- [ ] Ẩn tin có yêu cầu đang chờ, kiểm tra yêu cầu được hủy và thông báo không bị tạo lại khi ẩn lần nữa.
- [ ] Thử đánh giá trước giờ xem; thử điểm tùy chọn ngoài 1–5 khi tạo và sửa. Kiểm tra biểu mẫu giữ nhận xét, báo lỗi và từ chối tài khoản không phải tác giả.
- [ ] Thử lưu cùng tin nhiều lần, bỏ lưu và kiểm tra danh sách yêu thích.
- [ ] Chạy toàn bộ kiểm thử và bài kiểm tra HTTP theo docs/Kiem-thu-HTTP.md trên H2 mới. Kiểm tra riêng MySQL nếu có database thử.

Chạy riêng: mvn test '-Dtest=ViewingServiceTest,ViewingConcurrencyTest,ViewingExpirationJobTest,ViewingSearchWebTest,ReviewSearchWebTest,ReviewFlowIntegrationTest,HouseRentalIntegrationTest'. Sau đó chạy toàn bộ mvn test.

### 4.3 Câu hỏi có thể được hỏi

Vì sao khóa chủ nhà trước tin và yêu cầu? Các thao tác lịch tuân theo thứ tự này để tuần tự hóa quyết định trên nhiều tin của một chủ nhà. Trước khi xác nhận, service kiểm tra lại lịch đã xác nhận. Kiểm thử đồng thời xác nhận hai yêu cầu cùng giờ cho hai tin chỉ có một yêu cầu thành công.

Khi nào lịch hết hạn? Tác vụ xử lý yêu cầu PENDING đã đến giờ, mỗi lần tối đa 100 bản ghi. Nó bắt đầu sau 60 giây và chạy lại sau 5 phút; dữ liệu tồn đọng có thể được xử lý trễ. Lịch CONFIRMED không tự chuyển sang EXPIRED.

Điều kiện đánh giá là gì? Một người thuê cần có lịch cho tin đó đã được xác nhận và đã đến giờ; mỗi cặp tác giả-tin chỉ có một đánh giá. Service kiểm tra tác giả khi sửa hoặc xóa.

### 4.3.1 Kiểm tra trùng lịch giữa các tin

Với mọi tin của cùng chủ nhà, lịch đã xác nhận phải cách nhau ít nhất một giờ. Ứng dụng khóa tài khoản chủ nhà để hai giao dịch không cùng xác nhận lịch trùng.

Khi sửa, đối chiếu thứ tự khóa chủ nhà, tin và yêu cầu với thao tác lưu trữ và thông báo. Giải thích locking read trên MySQL REPEATABLE READ; kiểm thử hiện tại chưa loại trừ mọi nguy cơ deadlock.

Chạy lại các ca: xác nhận đồng thời ở hai tin; cách đúng một giờ; hai chủ nhà khác nhau; hủy để giải phóng giờ. Kiểm tra giao dịch thất bại không tạo thông báo hoặc nhật ký sai; cập nhật tài liệu khi nghiệp vụ đổi.

### 4.3.2 Câu hỏi bổ sung về lịch, đánh giá và kiểm thử

Vì sao hai lịch đang chờ vẫn có thể cùng giờ? Hai người thuê khác nhau có thể gửi yêu cầu trùng giờ; PENDING chưa giữ chỗ. Cùng một người không thể đặt trùng giờ cho cùng tin khi yêu cầu còn chờ hoặc đã xác nhận. Khi xác nhận, hệ thống kiểm tra lịch của chủ nhà; lịch cách đúng một giờ được phép.

Nếu hai người xác nhận cùng lúc trên hai tin thì sao? Thao tác lịch khóa tài khoản chủ nhà trước, sau đó khóa tin và yêu cầu; truy vấn kiểm tra lại các lịch đã xác nhận. Kiểm thử đồng thời với H2 và MySQL cục bộ kiểm tra chỉ một giao dịch được xác nhận. Điều này không chứng minh mọi nguy cơ deadlock đã được loại bỏ ở tải lớn.

Lịch CONFIRMED đã qua có tự chuyển thành EXPIRED không? Không. Tác vụ nền chỉ xử lý yêu cầu PENDING đã đến giờ. Mỗi lượt lấy tối đa 100 yêu cầu và có thể xử lý chậm nếu tồn đọng. Nếu cần trạng thái hoàn thành buổi xem, nhóm phải thiết kế thêm thay vì tự coi CONFIRMED là bằng chứng đã xem thực tế.

Điều kiện đánh giá có chứng minh người thuê thật sự đã đến xem không? Không. Ứng dụng kiểm tra có lịch CONFIRMED và đã đến thời điểm hẹn; nó không xác thực việc hai bên đã gặp. Đây là giới hạn nghiệp vụ hiện tại. Chỉ tác giả được sửa hoặc xóa; hai điểm phụ là tùy chọn và phải trong khoảng 1–5 nếu được cung cấp.

Thông báo có phải WebSocket không? Không. Số thông báo chưa đọc được trình duyệt kiểm tra định kỳ khi tab đang hiển thị và khi quay lại tab; nó có thể trễ và cần kết nối mạng. Trang thông báo cho phép đánh dấu đã đọc hoặc chưa đọc. Nếu tắt JavaScript, tải lại trang để cập nhật số.

100 bài kiểm thử Java thành công có nghĩa là ứng dụng đã an toàn hoàn toàn không? Không. Kết quả chỉ chứng minh các điều kiện được kiểm tra ở phiên bản và môi trường đã chạy. Cần kiểm tra giao diện trên các kích thước màn hình, thử MySQL và triển khai thật, ghi bằng chứng cùng phiên bản mã. Số bài có thể thay đổi khi nhóm thêm hoặc sửa test.

### 4.4 Bàn giao

Ghi kết quả kiểm thử, các ranh giới chưa hỗ trợ và cách khóa khi xử lý lịch giữa các tin. Cập nhật trạng thái, thông báo, kiểm thử và kịch bản demo nếu thay đổi nghiệp vụ.

## 5. Công việc cả nhóm trước khi nộp

- [ ] Từng người đọc và giải thích được mã phần mình, đồng thời hiểu luồng giữa ba phần.
- [ ] Chạy ứng dụng và kiểm tra giao diện ở 1920x1080, 768x1024, 375x667; lưu ảnh và ghi lỗi thực tế. Kiểm tra menu, focus bàn phím, form, thông báo và JavaScript.
- [ ] Kiểm tra toàn bộ CRUD, số thuộc tính, bộ lọc, ràng buộc và dữ liệu mẫu theo đề; sửa hoặc báo rõ mục chưa đạt.
- [ ] Hoàn thiện báo cáo 25-30 trang theo đề. Bản Word hiện có mới là bản thảo; cần thêm ảnh thật, minh chứng, thông tin nhóm và phản ánh cá nhân.
- [ ] Chọn nền tảng, triển khai công khai và xác minh HTTPS, database, tài khoản từng vai trò, backup và khả năng truy cập. Hiện chưa có URL công khai được xác minh.
- [ ] Từng người thực hiện commit có ý nghĩa và review thật theo yêu cầu; không tạo lịch sử hoặc thống kê đóng góp giả.
- [ ] Dùng House-Rental-Finder-Thuyet-trinh-moi.pptx làm cơ sở; cập nhật tên, số liệu và tình trạng thực tế. Chuẩn bị demo trực tiếp, phương án dự phòng và 5-10 phút hỏi đáp.

## 6. Mẫu ghi nhận kết quả

Thành viên và ngày kiểm tra: cần điền. Nhánh và commit: cần điền. Chức năng và vai trò thử: cần điền. Dữ liệu đầu vào và các bước: cần điền. Kết quả mong đợi: cần điền. Kết quả thực tế, ảnh hoặc log phù hợp: cần điền. Lỗi và liên kết issue: cần điền. Người kiểm tra lại, ngày và kết quả sau sửa: cần điền.

Nguồn cần đối chiếu là final_project_description_v3.pdf do giảng viên cung cấp, mã trong repository, README và tài liệu của Labs 7-9 mà nhóm đang sử dụng. Cập nhật tài liệu này khi các yêu cầu hoặc mã thay đổi.
