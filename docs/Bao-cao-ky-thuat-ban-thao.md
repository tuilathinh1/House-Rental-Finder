# HOUSE RENTAL FINDER

## BẢN THẢO BÁO CÁO KỸ THUẬT

Học phần: Web Application Development  
Nhóm: Cần bổ sung tên, mã số sinh viên, lớp và giảng viên  
Phiên bản: Bản làm việc dựa trên mã nguồn hiện có, tháng 12/2026

Bản này hỗ trợ nhóm hoàn thiện báo cáo. Các nội dung về người thực hiện, nhật ký nhóm, triển khai công khai, phản hồi người dùng và cảm nhận cá nhân phải do nhóm xác nhận và bổ sung. Chưa xem đây là báo cáo nộp cuối cùng hoặc bằng chứng đã đáp ứng mọi tiêu chí của đề.

## 1. Tóm tắt đề tài

House Rental Finder là ứng dụng web giúp người tìm nhà tra cứu tin cho thuê và liên hệ thông qua yêu cầu xem nhà. Chủ nhà có thể đăng và quản lý tin, còn quản trị viên quản lý quyền truy cập và theo dõi hoạt động. Hệ thống tập trung vào một luồng có thể giải thích và kiểm thử: người thuê tìm tin, gửi thời gian mong muốn, chủ nhà phản hồi, sau đó người thuê theo dõi trạng thái.

Giao diện được kết xuất ở máy chủ bằng Thymeleaf, nghiệp vụ được viết bằng Java và Spring Boot, dữ liệu được truy cập qua Spring Data JPA. H2 được dùng để chạy thử nhanh trong bộ nhớ. MySQL là lựa chọn lưu trữ có cấu hình riêng. Phiên bản hiện tại cung cấp API JSON công khai để tìm tin, xem chi tiết tin và lấy danh sách tiện nghi bên cạnh các trang HTML.

Các chức năng đã có gồm đăng ký và đăng nhập, ba vai trò, quản lý hồ sơ, đăng và tìm tin, ảnh, tiện nghi, yêu thích, lịch xem, đánh giá, thông báo, xuất CSV và trang quản trị. Một số yêu cầu của đề vẫn cần thực hiện hoặc xác minh thêm, đặc biệt là chất lượng dữ liệu mẫu, kiểm tra ba kích thước màn hình, lịch sử cộng tác và triển khai công khai.

Đường dẫn triển khai: Chưa có, nhóm cần bổ sung sau khi triển khai thật. Tài khoản demo: hai email mẫu được mô tả trong README; mật khẩu do người chạy tự đặt qua biến môi trường. Tài khoản quản trị cũng được cấu hình qua biến môi trường, không lưu mật khẩu trong mã nguồn.

## 2. Phân tích yêu cầu

### 2.1 Bài toán và người dùng

Thông tin nhà cho thuê thường phân tán, khó so sánh theo giá và diện tích, trong khi lịch liên hệ có thể nằm rải rác trong nhiều cuộc trò chuyện. Hệ thống này không xử lý ký hợp đồng hay thanh toán. Phạm vi hiện tại kết thúc ở quản lý tin, yêu cầu xem và đánh giá sau lịch hẹn đủ điều kiện.

Khách chưa đăng nhập có thể xem và tìm tin. Người thuê tạo tài khoản, lưu tin, gửi và theo dõi lịch, sửa yêu cầu đang chờ và đánh giá khi có lịch đã xác nhận, đã đến giờ. Chủ nhà quản lý tin của mình và phản hồi yêu cầu. Quản trị viên quản lý tài khoản, xem số liệu tổng quan và nhật ký.

### 2.2 User stories ưu tiên

- US01 - Bắt buộc: Là khách, tôi muốn tìm tin theo khu vực và giá để chọn nhà phù hợp ngân sách.
- US02 - Bắt buộc: Là khách, tôi muốn lọc theo diện tích, phòng ngủ và tiện nghi để thu hẹp kết quả.
- US03 - Bắt buộc: Là khách, tôi muốn xem ảnh và mô tả để hiểu tin trước khi liên hệ.
- US04 - Bắt buộc: Là người dùng mới, tôi muốn đăng ký tài khoản để sử dụng chức năng phù hợp vai trò.
- US05 - Bắt buộc: Là người dùng, tôi muốn đăng nhập và đăng xuất để bảo vệ phiên làm việc.
- US06 - Bắt buộc: Là người dùng, tôi muốn sửa hồ sơ và đổi mật khẩu để quản lý thông tin của mình.
- US07 - Bắt buộc: Là người thuê, tôi muốn lưu tin yêu thích để xem lại sau.
- US08 - Bắt buộc: Là người thuê, tôi muốn gửi lịch xem để đề nghị chủ nhà cho xem nhà.
- US09 - Bắt buộc: Là người thuê, tôi muốn sửa yêu cầu đang chờ để thay đổi thời gian hoặc lời nhắn.
- US10 - Bắt buộc: Là người thuê, tôi muốn hủy lịch còn hiệu lực để báo cho chủ nhà biết.
- US11 - Bắt buộc: Là người thuê, tôi muốn lọc lịch của mình để tìm một yêu cầu cụ thể.
- US12 - Bắt buộc: Là chủ nhà, tôi muốn đăng và chỉnh sửa tin của mình để cập nhật thông tin cho thuê.
- US13 - Bắt buộc: Là chủ nhà, tôi muốn lưu trữ mềm tin không còn hiển thị để giữ lịch sử liên quan.
- US14 - Bắt buộc: Là chủ nhà, tôi muốn tải và xóa ảnh của tin để người thuê có thêm thông tin.
- US15 - Bắt buộc: Là chủ nhà, tôi muốn xác nhận hoặc từ chối yêu cầu để quản lý thời gian xem.
- US16 - Bắt buộc: Là chủ nhà, tôi muốn hệ thống chặn lịch xác nhận xung đột giữa các tin của mình để tránh hẹn trùng.
- US17 - Nên có: Là người thuê đã có lịch xem hợp lệ, tôi muốn đánh giá để chia sẻ nhận xét về tin.
- US18 - Nên có: Là người dùng, tôi muốn xem thông báo để biết khi yêu cầu liên quan thay đổi.
- US19 - Bắt buộc: Là quản trị viên, tôi muốn tạo, tìm, khóa và thay đổi vai trò tài khoản để quản lý truy cập.
- US20 - Nên có: Là quản trị viên, tôi muốn xem nhật ký thao tác và tổng quan để hỗ trợ kiểm tra.

### 2.3 Yêu cầu phi chức năng và giới hạn

Bảo mật: mật khẩu phải được băm, thao tác thay đổi dữ liệu dùng CSRF token, quyền được kiểm tra ở lớp bảo mật và nghiệp vụ. Khả dụng: giao diện cần sử dụng được trên điện thoại, máy tính bảng và máy tính. Khả năng bảo trì: phân tách controller, service và repository, có kiểm thử tự động và hướng dẫn cấu hình.

Chưa có phép đo tải, chỉ tiêu số người dùng đồng thời hay bằng chứng kiểm thử ba kích thước màn hình. Nhóm cần xác định mục tiêu phù hợp, thực hiện đo và báo cáo kết quả thực tế; không nên coi các mục tiêu dự kiến là kết quả đã đạt.

### 2.4 Đối chiếu chức năng với tiêu chí đề bài

Đề yêu cầu ít nhất bốn thực thể chính có đầy đủ các thao tác tạo, đọc, cập nhật và xóa, mỗi thực thể có 6–8 thuộc tính có ý nghĩa, và tìm kiếm nâng cao với ít nhất năm lựa chọn lọc. Nhóm chọn đối chiếu lần lượt tài khoản, tin, yêu cầu xem và đánh giá. Đây là phương pháp kiểm tra phạm vi, không phải xác nhận giảng viên đã chấp nhận cách phân loại thực thể hay cách tính thuộc tính.

Tài khoản cho phép đăng ký hoặc tạo bởi quản trị, đọc và cập nhật hồ sơ, thay đổi vai trò và trạng thái hoạt động. Quản trị có thể lọc theo tên, email, điện thoại, vai trò và trạng thái. Vô hiệu hóa giữ lại bản ghi nên cần xác nhận với giảng viên rằng thao tác này đáp ứng yêu cầu xóa mềm; không gọi đó là xóa vật lý. Lọc và thay đổi quyền cần được thử bằng tài khoản quản trị cũng như tài khoản không có quyền.

Tin nhà có tạo, xem, sửa và lưu trữ mềm; tìm kiếm công khai kết hợp nhiều điều kiện về nội dung, khu vực, giá, phòng, diện tích và tiện nghi. Khi đối chiếu thuộc tính, cần phân biệt thông tin thực sự phục vụ nghiệp vụ với khóa kỹ thuật hoặc thời điểm hệ thống tự tạo. Việc lưu trữ ảnh hưởng tới lịch đang chờ, do đó kiểm thử không dừng ở việc tin biến mất khỏi danh sách.

Yêu cầu xem có tạo, xem, chỉnh sửa khi đang chờ và hủy theo điều kiện. Chủ nhà phản hồi, còn tác vụ nền xử lý quá hạn. Các tùy chọn lọc bao gồm thông tin tin, khu vực, người thuê ở trang chủ nhà, trạng thái và khoảng ngày. Hủy là chuyển trạng thái để bảo toàn lịch sử; nhóm cần làm rõ với giảng viên điều kiện này có được tính là delete và các thuộc tính hiện tại có đáp ứng tiêu chí số lượng hay không.

Đánh giá có tạo, đọc, sửa và xóa bởi người có quyền. Danh sách có các điều kiện tác giả, từ khóa, điểm và khoảng ngày. Quy tắc tạo phụ thuộc lịch xem đã xác nhận và đã đến giờ. Người thuê có thể chấm riêng độ sạch sẽ và độ chính xác của thông tin; nhóm cần đối chiếu cách tính thuộc tính có ý nghĩa với giảng viên.

Các yêu cầu còn phụ thuộc hoạt động ngoài mã nguồn gồm lịch sử cộng tác thực, địa chỉ triển khai truy cập công khai, kiểm tra giao diện trên thiết bị, ảnh minh chứng và thông tin nhóm. Mỗi bằng chứng nên ghi phiên bản mã, ngày, môi trường và người thực hiện để tránh dùng kết quả cũ sau khi chức năng đã thay đổi.

## 3. Kiến trúc hệ thống

### 3.1 Các lớp

Trình duyệt gửi yêu cầu HTTP đến ứng dụng Spring Boot. Spring Security xác thực phiên và kiểm tra vai trò. Controller nhận tham số, gọi service và chọn trang Thymeleaf hoặc trả JSON. Service thực hiện quy tắc nghiệp vụ và quản lý giao dịch. Repository dùng Spring Data JPA để truy vấn và cập nhật cơ sở dữ liệu. Sơ đồ kiến trúc, ERD và luồng lịch xem nằm trong tệp So-do-va-thiet-ke.md.

Ví dụ luồng tìm kiếm: controller nhận khu vực, khoảng giá và các bộ lọc khác; service kiểm tra điều kiện không âm và khoảng giá hợp lệ; repository thực hiện truy vấn tham số hóa đối với tin AVAILABLE; controller đưa trang kết quả đến Thymeleaf. Phân trang được thực hiện bởi Spring Data thay vì đưa toàn bộ dữ liệu về trình duyệt.

![Hình: Kiến trúc ứng dụng](diagrams/Kien-truc-he-thong.png)

### 3.2 Lựa chọn công nghệ

Spring Boot giảm lượng cấu hình thủ công so với servlet thuần và có hệ sinh thái cho validation, bảo mật và JPA. Thymeleaf phù hợp với nhóm cần kết hợp giao diện và backend trong một dự án Maven, giảm số hệ thống cần vận hành so với một frontend độc lập. Đổi lại, giao diện động phức tạp có thể cần thêm JavaScript hoặc một frontend tách biệt sau này.

MySQL là cơ sở dữ liệu quan hệ phù hợp với khóa ngoại và các truy vấn có cấu trúc. H2 giúp chạy thử và kiểm thử nhanh nhưng không thay thế việc kiểm tra MySQL vì hai hệ quản trị có thể khác nhau về cú pháp, ràng buộc và cách khóa. Chưa có lựa chọn nền tảng hosting đã triển khai để so sánh; nhóm cần quyết định và ghi lại lý do sau.

### 3.3 Mẫu thiết kế và API

Ứng dụng dùng cách tổ chức MVC: controller xử lý yêu cầu, model thể hiện dữ liệu và Thymeleaf tạo view. Repository che bớt chi tiết truy cập dữ liệu khỏi service. Spring quản lý vòng đời bean; không nên tự gán rằng mọi thành phần là Singleton theo mẫu thiết kế cổ điển nếu chưa phân tích phạm vi bean và trạng thái của chúng.

API JSON hiện có GET /api/v1/listings để tìm tin, GET /api/v1/listings/{id} để xem chi tiết và GET /api/v1/amenities để lấy tiện nghi. Đường dẫn có tiền tố phiên bản v1, trả kết quả phân trang và phản hồi lỗi JSON cho tham số không hợp lệ. Chủ nhà cũng có thể tạo, sửa và lưu trữ tin qua API có xác thực phiên và CSRF; API chưa cung cấp CRUD cho các thực thể khác. Ví dụ tham số và hợp đồng response nằm trong API.md và openapi.yaml.

### 3.3.1 Đường đi của một yêu cầu tìm kiếm

Khi người dùng mở danh sách tin, trình duyệt gửi yêu cầu GET đến /listings. Các trường như khu vực, giá, diện tích và tiện nghi được truyền dưới dạng tham số URL. Phương thức search của ListingController đọc tham số và kiểm tra kích thước trang, số trang và kiểu sắp xếp. Sau đó controller chuyển các điều kiện sang ListingService. Service kiểm tra giới hạn và quan hệ giữa giá tối thiểu với giá tối đa trước khi gọi ListingRepository.

Repository chỉ chọn các tin có trạng thái AVAILABLE và kết hợp các điều kiện được cung cấp. PageRequest mang số trang, kích thước và sắp xếp tới tầng truy cập dữ liệu. ListingSort dùng danh sách giá trị cho phép cho tiêu chí chính và phụ, thêm ID làm thứ tự phân giải cuối cùng. Kết quả bao gồm danh sách tin và thông tin tổng số, số trang. ListingPhotoService xác định ảnh đầu tiên của các tin trên trang để giao diện hiển thị hình thu nhỏ. Thymeleaf nhận model và sinh HTML; trình duyệt không nhận entity JPA trực tiếp dưới dạng JSON.

Khi chuyển trang, đường dẫn cần giữ lại các tham số lọc và sắp xếp. Nếu dữ liệu thay đổi giữa hai lần truy vấn, kết quả hai trang có thể thay đổi; phân trang hiện không cố định một ảnh chụp dữ liệu xuyên suốt nhiều yêu cầu. Nhóm có thể kiểm tra bằng cách tạo nhiều tin thử, chọn kích thước 10, lọc và chuyển trang, sau đó so sánh điều kiện được giữ trên URL với dữ liệu hiển thị.

### 3.3.2 Yêu cầu JSON và mã trạng thái

Ví dụ tìm kiếm bằng API công khai GET /api/v1/listings. Ví dụ yêu cầu: /api/v1/listings?district=Quan%201&minRent=2000000&maxRent=5000000&page=0&size=10&order=priceAsc. District trong ví dụ chỉ minh họa đầu vào; dữ liệu trả về phụ thuộc nội dung đã nhập. Trang đầu được đánh số 0. Giá biểu thị theo VND mỗi tháng; minBedrooms là số phòng ngủ tối thiểu, minArea là diện tích tối thiểu theo mét vuông.

Phản hồi thành công là một đối tượng JSON có content là mảng kết quả, pageNumber, pageSize, totalElements, totalPages, first và last. Mỗi phần tử được ánh xạ sang ListingResponse, gồm id, title, district, address, monthlyRent, bedrooms, area, description và createdAt. Cách ánh xạ này xác định rõ dữ liệu công khai thay vì trả trực tiếp toàn bộ đối tượng entity và các quan hệ của nó.

Tham số không hợp lệ, ví dụ kích thước trang không thuộc 10, 20, 50, 100 hoặc giá trị số sai kiểu, được xử lý là HTTP 400. Với lỗi API, phản hồi có status, message, timestamp và fieldErrors khi có lỗi gắn với tham số. Không nên giả định mọi lỗi đều có cùng nội dung fieldErrors: cần đối chiếu docs/API.md, openapi.yaml và kiểm thử API theo phiên bản mã đang chạy.

Các thao tác tạo, sửa và lưu trữ tin có thể dùng form web hoặc API POST, PUT, DELETE. API ghi yêu cầu phiên chủ nhà, CSRF token và kiểm tra quyền sở hữu trong service. Các thao tác tài khoản và lịch xem chưa có API ghi; việc mở rộng cần xác thực và kiểm thử riêng.

### 3.3.3 Xác thực, phân quyền và phiên

Với trang công khai, SecurityConfig cho phép khách xem trang chủ, danh sách tin, đánh giá và ảnh của tin đang hiển thị. Khi người dùng truy cập chức năng yêu cầu đăng nhập, Spring Security điều hướng đến trang đăng nhập. Đăng nhập thành công tạo phiên; các form POST được bảo vệ bằng CSRF token. Ứng dụng lấy danh tính từ phiên, không tin vào một email tùy ý gửi trong form.

Kiểm tra quyền gồm hai tầng. Quy tắc URL giới hạn vai trò, chẳng hạn chỉ LANDLORD vào phần quản lý tin và chỉ ADMIN vào trang quản trị. Tầng service tiếp tục kiểm tra bản ghi cụ thể có thuộc tài khoản hay không. Ví dụ hai người cùng có vai trò chủ nhà nhưng người thứ nhất vẫn không được sửa tin của người thứ hai. Cần thử cả truy cập bằng giao diện lẫn gửi trực tiếp yêu cầu với ID không thuộc tài khoản.

Khi mật khẩu, vai trò hoặc trạng thái thay đổi, security version trong bản ghi tăng để phiên cũ không tiếp tục sử dụng quyền cũ ở yêu cầu kế tiếp. Kiểm tra này yêu cầu đọc lại thông tin người dùng ở mỗi yêu cầu được xác thực, đổi lại phải cân nhắc chi phí truy vấn khi số người dùng tăng. Hiện chưa có số liệu tải để kết luận về hiệu năng tại quy mô lớn.

### 3.3.4 Giao dịch và khả năng khôi phục

Một thao tác nghiệp vụ có thể thay đổi nhiều bảng. Khi tạo yêu cầu xem hợp lệ, service ghi yêu cầu, nhật ký và thông báo trong cùng giao dịch. Nếu một phần thất bại và giao dịch bị rollback, hệ thống không nên giữ lại trạng thái chỉ được ghi một phần. Tương tự, quá trình lưu trữ tin xử lý các yêu cầu PENDING tương ứng theo quy tắc hiện tại.

Việc kiểm thử rollback cần tạo điều kiện thất bại trong môi trường riêng và đọc lại dữ liệu sau khi thao tác kết thúc. Không được suy ra mọi trường hợp rollback đã được kiểm tra chỉ vì service có chú thích @Transactional. Việc sao lưu, phục hồi và migration cần được thử độc lập; báo cáo triển khai phải ghi thời điểm, môi trường và kết quả thực tế.

### 3.4 Luồng truy cập theo vai trò

Khách truy cập có thể mở trang chủ, trang danh sách tin, ảnh công khai và danh sách đánh giá. Trang tìm tin dùng GET để có thể lưu hoặc chia sẻ đường dẫn kèm bộ lọc. Ảnh được trả về qua GET /photos/{id}, nhưng service chỉ phục vụ ảnh của tin AVAILABLE. Khách chưa đăng nhập muốn gửi biểu mẫu được chuyển đến màn hình đăng nhập theo cấu hình Spring Security.

Người thuê có thể mở /favorites, /viewings/mine và tạo yêu cầu xem. Các biểu mẫu thêm, bỏ yêu thích, sửa hoặc hủy lịch là POST và có CSRF token. Người thuê được xem đánh giá công khai và có thể gửi, sửa hoặc xóa đánh giá trong phạm vi quy tắc nghiệp vụ. Controller không dựa vào tên người dùng trên form để xác định tác giả; email được lấy từ Principal của phiên đã xác thực.

Chủ nhà mở /listings/new và /listings/mine để quản lý tin, /viewings/received để xem yêu cầu. SecurityConfig kiểm tra vai trò LANDLORD, còn service đối chiếu email phiên với chủ của tin trước khi sửa, ẩn hoặc quản lý ảnh. Việc có vai trò chủ nhà không cho phép thao tác lên tin của chủ nhà khác. GET /listings/export xuất danh sách tin thuộc chủ nhà đang đăng nhập.

Quản trị viên mở /admin, /admin/accounts và /admin/audit. Trang tài khoản cho phép tìm theo họ tên, email, điện thoại, vai trò và trạng thái. Khi cập nhật quyền, service ngăn quản trị viên tự khóa tài khoản hoặc tự bỏ quyền ADMIN. Quy tắc này không thay thế chính sách quản lý vòng đời quản trị viên ở môi trường vận hành thực tế.

### 3.5 Phạm vi chức năng theo thực thể

Account: người dùng tự tạo tài khoản TENANT hoặc LANDLORD, xem/sửa hồ sơ và đổi mật khẩu. ADMIN tạo thêm tài khoản, thay vai trò và bật/tắt. Tắt tài khoản là ngừng hoạt động, không xóa vật lý. Bộ lọc quản trị có năm điều kiện: tên, email, điện thoại, vai trò và trạng thái. Cần đối chiếu với giảng viên xem ngừng hoạt động có được chấp nhận là thao tác delete cho tiêu chí CRUD hay không.

Listing: chủ nhà tạo, xem và sửa tin của mình, chọn lưu trữ mềm thay vì xóa vật lý. Danh sách công khai tìm theo tên, khu vực, giá tối thiểu/tối đa, số phòng, diện tích và tiện nghi. Tin có ảnh liên quan và chức năng xuất CSV. Lưu trữ tin đồng thời hủy yêu cầu xem đang chờ theo nghiệp vụ.

ViewingRequest: người thuê gửi, xem và sửa yêu cầu PENDING còn trước giờ xem; chủ nhà xác nhận hoặc từ chối; người thuê hủy yêu cầu đủ điều kiện. Tác vụ nền có thể chuyển yêu cầu chờ quá hạn thành EXPIRED. Lịch sử không bị xóa vật lý. Bộ lọc gồm tin, khu vực, người thuê khi là chủ nhà, trạng thái và khoảng ngày. Cần đối chiếu cách tính số thuộc tính và yêu cầu CRUD của đề với thực thể này.

Review: người thuê có lịch xem hợp lệ tạo đánh giá một lần cho mỗi tin, xem danh sách và sửa/xóa đánh giá của mình. Bộ lọc gồm tác giả, từ khóa, số sao, ngày bắt đầu và ngày kết thúc. Đánh giá có điểm chung, nhận xét và hai điểm tùy chọn về sạch sẽ, độ chính xác của tin; nhóm cần đối chiếu cách tính thuộc tính nghiệp vụ với giảng viên.

### 3.6 Các quyết định và giới hạn kiến trúc

Một ứng dụng Spring Boot duy nhất phục vụ trang Thymeleaf và API đọc dữ liệu cùng quản lý tin. Cách tổ chức này giúp nhóm sử dụng chung xác thực, mô hình dữ liệu và một quá trình build. Nó cũng tạo sự phụ thuộc giữa triển khai giao diện và máy chủ: chỉ sửa giao diện vẫn cần đóng gói lại ứng dụng. Nếu sau này cần ứng dụng di động hoặc một frontend độc lập, nhóm phải mở rộng hợp đồng API và lựa chọn cơ chế xác thực phù hợp cho những thao tác chưa được cung cấp.

Controller tập trung chuyển đổi yêu cầu, kiểm tra dữ liệu biểu mẫu và chọn phản hồi. Service chịu trách nhiệm các quy tắc như quyền sở hữu, thời điểm và trạng thái; repository diễn đạt truy vấn. Việc phân lớp làm quy tắc có thể được kiểm thử mà không cần thao tác qua giao diện, nhưng chỉ hiệu quả nếu các đường đi mới đều gọi cùng service thay vì viết lại quy tắc trực tiếp trong controller.

Các quan hệ nhiều-nhiều giữa tin và tiện nghi dùng bảng nối, tránh lặp danh sách tiện nghi trong mỗi tin. Ảnh và lịch có vòng đời phụ thuộc tin, còn lịch sử thông báo và nhật ký cần giữ được sau nhiều thay đổi. Việc không xóa vật lý tin giúp giữ quan hệ lịch sử, đổi lại mọi truy vấn công khai phải kiểm tra trạng thái; cần rà soát cả trang chi tiết, ảnh và đánh giá chứ không chỉ danh sách tìm kiếm.

Spring Data JPA cung cấp phân trang và ánh xạ quan hệ, nhưng truy vấn có nhiều liên kết vẫn có nguy cơ phát sinh nhiều lần đọc. Nhóm cần đo số truy vấn và thời gian trên dữ liệu đại diện trước khi đề xuất tối ưu, chẳng hạn chỉ chọn dữ liệu cần hiển thị hoặc tải các quan hệ cần thiết một cách có kiểm soát. Chưa có số đo tải nên không kết luận hệ thống chịu được số người dùng đồng thời cụ thể.

## 4. Thiết kế cơ sở dữ liệu

Schema hiện tại có 10 bảng: accounts, listings, viewing_requests, amenities, listing_amenities, listing_photos, favorites, reviews, notifications và audit_events. Sơ đồ trong So-do-va-thiet-ke.md mô tả 58 cột, các khóa và quan hệ. Trong đó listing_amenities là bảng nối thuần, còn favorites cũng nối tài khoản với tin và lưu thêm thời điểm tạo.

Một tài khoản chủ nhà có thể sở hữu nhiều tin. Một tin có nhiều ảnh và có thể nhận nhiều yêu cầu xem. Một người thuê có thể gửi nhiều yêu cầu. Tin và tiện nghi tạo quan hệ nhiều-nhiều qua listing_amenities. Cặp tài khoản và tin là duy nhất trong favorites; cặp tác giả và tin là duy nhất trong reviews.

Phân tích phụ thuộc hàm, khóa và chỉ mục được mô tả chi tiết trong So-do-va-thiet-ke.md. Các quan hệ dùng khóa ngoại được MySQL thực thi. Nhật ký lưu actor bằng email tại thời điểm thao tác và resource_type/resource_id dạng tổng quát, nên không có khóa ngoại cho các thông tin đó. Điều này hỗ trợ ghi lịch sử nhiều loại đối tượng nhưng cần được giải thích khi đánh giá chuẩn hóa.

Tin được lưu trữ mềm thay vì xóa vật lý. Hệ thống hủy các yêu cầu PENDING của tin khi chủ nhà lưu trữ và gửi thông báo; lịch đã xác nhận được giữ lại. Schema hiện không khai báo ON DELETE CASCADE cho các quan hệ này. Schema mới dùng CHECK cho vai trò, giá và các giới hạn cơ bản của tin, trạng thái lịch và điểm đánh giá. Các quy tắc liên quan nhiều bảng vẫn do service kiểm tra. Database cũ cần được sao lưu, rà soát dữ liệu và áp dụng migration theo README.

### 4.1 Từ điển dữ liệu - tài khoản và tin

accounts. Khóa chính id kiểu BIGINT tự tăng. Email VARCHAR(190) bắt buộc và duy nhất; password_hash VARCHAR(255), name VARCHAR(120), role VARCHAR(20), enabled BIT và security_version BIGINT bắt buộc. Phone VARCHAR(30) có thể để trống. CHECK giới hạn role theo ba giá trị TENANT, LANDLORD và ADMIN. security_version thay đổi khi mật khẩu, vai trò hoặc trạng thái hoạt động thay đổi và được so với phiên đăng nhập.

listings. Khóa chính id kiểu BIGINT, owner_id là khóa ngoại bắt buộc tới accounts. Title VARCHAR(160), district VARCHAR(120), address VARCHAR(250), description VARCHAR(3000), status VARCHAR(20) và created_at DATETIME(6) bắt buộc. Monthly_rent DECIMAL(14,0), bedrooms INT và area INT lưu giá theo VND/tháng, số phòng và diện tích m². CHECK yêu cầu giá ít nhất 1, phòng ngủ từ 0 đến 100, diện tích từ 1 đến 100000 và status thuộc AVAILABLE hoặc ARCHIVED.

viewing_requests. Khóa chính id; listing_id và tenant_id lần lượt trỏ tới listings và accounts. Requested_at DATETIME(6) là thời gian muốn xem; created_at DATETIME(6) là lúc gửi yêu cầu và để NULL đối với dữ liệu cũ chưa biết thời gian; status VARCHAR(20) lưu PENDING, CONFIRMED, DECLINED, CANCELLED hoặc EXPIRED, còn message VARCHAR(500) lưu lời nhắn. Chỉ mục status, requested_at hỗ trợ truy vấn các yêu cầu đang chờ đã đến giờ. Quan hệ tới tin và người thuê đều bắt buộc.

### 4.2 Từ điển dữ liệu - tiện nghi, ảnh và lưu tin

amenities. Id BIGINT là khóa chính và name VARCHAR(60) bắt buộc, duy nhất. Danh mục mặc định được khởi tạo bằng AmenityBootstrap. Danh mục tiện nghi trong phiên bản hiện tại chưa có màn hình quản trị CRUD đầy đủ.

listing_amenities. Hai cột listing_id và amenity_id đồng thời là khóa ngoại tới listings, amenities và tạo khóa chính ghép. Bảng này không có id riêng hoặc thuộc tính mô tả. Một cặp không thể xuất hiện hai lần, trong khi mỗi bên có thể tham gia nhiều cặp khác nhau.

listing_photos. Id BIGINT là khóa chính, listing_id là khóa ngoại bắt buộc. Content_type VARCHAR(20), created_at DATETIME(6) và data MEDIUMBLOB bắt buộc. Service kiểm tra kích thước và định dạng trước khi lưu. Dữ liệu nhị phân nằm trong database, do đó dung lượng sao lưu tăng theo số ảnh.

favorites. Id BIGINT là khóa chính, account_id và listing_id là khóa ngoại bắt buộc; created_at DATETIME(6) ghi thời điểm lưu. Khóa duy nhất trên cặp account_id, listing_id ngăn trùng một tin yêu thích của cùng người dùng. Khi xóa yêu thích, ứng dụng xóa bản ghi liên kết, không xóa tin.

### 4.3 Từ điển dữ liệu - đánh giá, thông báo và nhật ký

reviews. Id BIGINT là khóa chính; author_id và listing_id là khóa ngoại bắt buộc. Rating INT, comment VARCHAR(1500) và created_at DATETIME(6) bắt buộc. Cleanliness và accuracy là hai điểm 1–5 tùy chọn; đánh giá cũ có thể để trống. Điểm phải từ 1 đến 5 theo CHECK; cặp author_id, listing_id duy nhất. Điều kiện người viết có lịch xem đã xác nhận và đến giờ được kiểm tra bằng service và truy vấn viewing_requests, không nằm trong CHECK của bảng.

notifications. Id BIGINT là khóa chính, recipient_id là khóa ngoại tới accounts. Message VARCHAR(500), created_at DATETIME(6) và read_flag BIT bắt buộc. Chỉ mục recipient_id, created_at hỗ trợ danh sách thông báo theo người nhận và thời gian. Tài khoản chỉ đánh dấu đọc được thông báo gắn với mình.

audit_events. Id BIGINT là khóa chính. Action VARCHAR(60), actor VARCHAR(190), resource_type VARCHAR(60), resource_id BIGINT và created_at DATETIME(6) bắt buộc. Actor và loại/ID tài nguyên là thông tin văn bản và số được ghi lại, không phải khóa ngoại. Chỉ mục riêng trên actor và created_at hỗ trợ truy vấn nhật ký. Cần đánh giá thêm nhu cầu chống sửa nhật ký và chính sách lưu giữ nếu triển khai thực tế.

### 4.4 Tính toàn vẹn và migration

Các CHECK trong schema bổ sung một lớp bảo vệ khi dữ liệu đi qua đường khác ngoài giao diện. Không nên suy ra CHECK giải quyết được mọi nghiệp vụ: ví dụ không thể kết luận một đánh giá có lịch xem hợp lệ chỉ bằng giới hạn rating. Việc kiểm tra này nằm trong ReviewService và phụ thuộc truy vấn những bảng khác. Quyền sửa/xóa cũng phải được kiểm tra theo phiên và chủ sở hữu ở tầng ứng dụng.

Các cột chuỗi trong schema mẫu dùng collation utf8mb4_unicode_ci không phân biệt hoa thường. Vì vậy, so sánh chuỗi trong CHECK của MySQL có thể chấp nhận cách viết khác hoa/thường; service vẫn kiểm tra đúng các mã được định nghĩa. Nếu cần database tự bảo đảm chữ hoa tuyệt đối, nhóm cần thiết kế collation hoặc ràng buộc phù hợp, kèm migration và kiểm thử cho hệ quản trị đích.

Với database mới, schema.sql có bốn CHECK được đặt tên. Với database đã tồn tại, nhóm phải sao lưu, kiểm tra bản ghi vi phạm và xem những constraint đã có trước khi dùng add-check-constraints.sql. MySQL DDL có thể commit theo từng câu lệnh; nếu migration lỗi giữa chừng phải xác định lệnh nào đã thành công trước khi tiếp tục. Script không phải hệ thống migration có phiên bản và không được chạy lại tùy tiện.

Về chuẩn hóa, các bảng có khóa chính đơn hoặc khóa ghép của bảng nối. Các phụ thuộc hàm và giới hạn phân tích được ghi trong So-do-va-thiet-ke.md. Địa chỉ và district cần được xem xét theo cách định nghĩa dữ liệu thực tế; không khẳng định mọi phụ thuộc bắc cầu đã được loại bỏ nếu nhóm chưa phân tích đầy đủ quy tắc của miền nghiệp vụ.

### 4.5 Ý nghĩa của khóa và ràng buộc

Bảng accounts dùng id làm khóa chính và email có ràng buộc duy nhất. Quá trình đăng ký chuẩn hóa email về chữ thường và kiểm tra trùng trước khi lưu; ràng buộc ở database bảo vệ thêm khi hai yêu cầu đồng thời cùng vượt qua bước kiểm tra ban đầu. Mật khẩu không lưu ở dạng nguyên văn: cột password_hash chứa kết quả mã hóa một chiều bằng BCrypt. security_version dùng để phát hiện phiên được tạo trước thay đổi quan trọng đối với tài khoản.

Mỗi listing tham chiếu một account là chủ sở hữu. Mỗi viewing_request tham chiếu một listing và một account là người thuê. Một tin có thể có nhiều lịch xem, còn một người thuê có thể gửi yêu cầu cho nhiều tin. Khóa ngoại giúp ngăn tham chiếu tới bản ghi không tồn tại, nhưng không tự chứng minh tài khoản đó có vai trò phù hợp hoặc được phép tạo yêu cầu ở thời điểm đó; các điều kiện này nằm trong service.

Bảng listing_amenities có khóa chính ghép listing_id và amenity_id để cùng một tiện nghi không bị gắn lặp cho một tin. Bảng favorites có khóa chính riêng và ràng buộc duy nhất trên cặp account_id, listing_id. Reviews cũng có ràng buộc duy nhất trên cặp author_id, listing_id, tương ứng quy tắc mỗi người chỉ có một đánh giá cho một tin tại một thời điểm. Không coi khóa duy nhất là thay thế cho thông báo lỗi dễ hiểu ở giao diện.

Các CHECK trong schema MySQL mới giới hạn vai trò tài khoản, giá và một số thuộc tính tin, trạng thái yêu cầu xem và điểm đánh giá. Những ràng buộc này không mô tả đầy đủ các quy tắc theo thời gian hoặc liên bảng. Ví dụ, trạng thái CONFIRMED chỉ biểu diễn một giá trị hợp lệ; quy tắc chỉ chủ tin được xác nhận và lịch không xung đột phải do nghiệp vụ thực thi trong giao dịch.

### 4.6 Dữ liệu tham chiếu và vòng đời bản ghi

Các tiện nghi được dùng làm dữ liệu tham chiếu để chủ nhà chọn và khách lọc. Chúng được lưu riêng thay vì lặp lại danh sách văn bản trong từng tin, nhờ đó một tên tiện nghi có thể được nhiều tin sử dụng. Khi cần thêm hoặc đổi bộ tiện nghi, nhóm phải xem cả dữ liệu hiện có, ràng buộc duy nhất, hành vi form và tác động tới bộ lọc.

Tin bị ẩn bằng trạng thái ARCHIVED thay vì xóa vật lý. Các yêu cầu đang chờ gắn với tin được hủy theo quy tắc ứng dụng, còn lịch đã xác nhận được giữ lại. Ảnh và danh sách đánh giá của tin đã ẩn không được mở công khai; tin đã ẩn không nhận đánh giá mới, nhưng đánh giá cũ vẫn được giữ trong cơ sở dữ liệu. Đây là quyết định nghiệp vụ đang có trong mã và không đồng nghĩa rằng ứng dụng đã hoàn thành một chính sách lưu trữ hoặc xóa dữ liệu cá nhân cho môi trường vận hành thực tế.

Thông báo gắn với recipient_id và trạng thái đọc. Audit event lưu actor, action, resource_type, resource_id và thời điểm; trường resource_id là mã theo loại tài nguyên và không phải khóa ngoại chung tới nhiều bảng. Nhật ký hỗ trợ giải thích thao tác đã được ứng dụng ghi nhận, nhưng không thay thế hệ thống log tập trung, sao lưu hoặc giám sát tính toàn vẹn.

### 4.7 Chỉ mục và giới hạn hiệu năng

Schema có chỉ mục trên cặp status, requested_at của viewing_requests, hỗ trợ truy vấn tìm yêu cầu đang chờ đã đến giờ. Notifications có chỉ mục recipient_id, created_at phục vụ danh sách thông báo theo người nhận và thời gian. Listing_photos có chỉ mục listing_id; audit_events có chỉ mục riêng cho actor và created_at. Các khóa duy nhất trên email và một số cặp quan hệ cũng được database hỗ trợ bằng chỉ mục.

Một chỉ mục không bảo đảm mọi truy vấn đều nhanh. Việc tìm chuỗi chứa từ khóa thường dùng điều kiện LIKE có ký tự đại diện ở đầu, vì vậy chỉ mục B-tree thông thường có thể không giúp tìm theo từ khóa như mong muốn. Bộ lọc kết hợp nhiều điều kiện, dữ liệu lệch và cách sắp xếp đều ảnh hưởng kế hoạch thực thi. Nhóm cần dùng EXPLAIN trên MySQL và dữ liệu đại diện trước khi quyết định bổ sung chỉ mục; tài liệu này không đưa ra số đo chưa thực hiện.

Khi lưu ảnh trực tiếp trong database, việc sao lưu dễ gói dữ liệu cùng bản ghi nhưng kích thước database tăng theo số ảnh. Giới hạn hiện tại là tối đa năm ảnh mỗi tin, tối đa 2 MB mỗi ảnh và giới hạn số pixel khi đọc. Ở quy mô lớn hơn, có thể cân nhắc lưu tệp tại dịch vụ đối tượng, giữ metadata trong database và bổ sung cơ chế dọn dẹp, sao lưu và phân quyền.

### 4.8 Từ điển các cột trong schema MySQL

Bảng dưới đây liệt kê 58 cột theo database/schema.sql. PK là khóa chính; FK chỉ khóa ngoại; UNIQUE cùng cột khác là ràng buộc duy nhất trên cả nhóm cột, không phải trên từng cột riêng lẻ. Các điều kiện CHECK và quy tắc liên bảng được giải thích ở các phần trước.

#### 4.8.1 accounts

| Cột | Kiểu dữ liệu | Ràng buộc |
| --- | --- | --- |
| id | bigint | PK; NOT NULL; tự tăng |
| email | varchar(190) | UNIQUE; NOT NULL |
| enabled | bit(1) | NOT NULL |
| name | varchar(120) | NOT NULL |
| password_hash | varchar(255) | NOT NULL |
| phone | varchar(30) | NULL |
| role | varchar(20) | NOT NULL |
| security_version | bigint | NOT NULL |

#### 4.8.2 amenities

| Cột | Kiểu dữ liệu | Ràng buộc |
| --- | --- | --- |
| id | bigint | PK; NOT NULL; tự tăng |
| name | varchar(60) | UNIQUE; NOT NULL |

#### 4.8.3 audit_events

| Cột | Kiểu dữ liệu | Ràng buộc |
| --- | --- | --- |
| id | bigint | PK; NOT NULL; tự tăng |
| action | varchar(60) | NOT NULL |
| actor | varchar(190) | NOT NULL |
| created_at | datetime(6) | NOT NULL |
| resource_id | bigint | NOT NULL |
| resource_type | varchar(60) | NOT NULL |

#### 4.8.4 favorites

| Cột | Kiểu dữ liệu | Ràng buộc |
| --- | --- | --- |
| id | bigint | PK; NOT NULL; tự tăng |
| created_at | datetime(6) | NOT NULL |
| account_id | bigint | FK → accounts.id; UNIQUE cùng listing_id; NOT NULL |
| listing_id | bigint | FK → listings.id; UNIQUE cùng account_id; NOT NULL |

#### 4.8.5 listing_amenities

| Cột | Kiểu dữ liệu | Ràng buộc |
| --- | --- | --- |
| listing_id | bigint | PK; FK → listings.id; NOT NULL |
| amenity_id | bigint | PK; FK → amenities.id; NOT NULL |

#### 4.8.6 listing_photos

| Cột | Kiểu dữ liệu | Ràng buộc |
| --- | --- | --- |
| id | bigint | PK; NOT NULL; tự tăng |
| content_type | varchar(20) | NOT NULL |
| created_at | datetime(6) | NOT NULL |
| data | mediumblob | NOT NULL |
| listing_id | bigint | FK → listings.id; NOT NULL |

#### 4.8.7 listings

| Cột | Kiểu dữ liệu | Ràng buộc |
| --- | --- | --- |
| id | bigint | PK; NOT NULL; tự tăng |
| address | varchar(250) | NOT NULL |
| area | int | NOT NULL |
| bedrooms | int | NOT NULL |
| created_at | datetime(6) | NOT NULL |
| description | varchar(3000) | NOT NULL |
| district | varchar(120) | NOT NULL |
| monthly_rent | decimal(14,0) | NOT NULL |
| status | varchar(20) | NOT NULL |
| title | varchar(160) | NOT NULL |
| owner_id | bigint | FK → accounts.id; NOT NULL |

#### 4.8.8 notifications

| Cột | Kiểu dữ liệu | Ràng buộc |
| --- | --- | --- |
| id | bigint | PK; NOT NULL; tự tăng |
| created_at | datetime(6) | NOT NULL |
| message | varchar(500) | NOT NULL |
| read_flag | bit(1) | NOT NULL |
| recipient_id | bigint | FK → accounts.id; NOT NULL |

#### 4.8.9 reviews

| Cột | Kiểu dữ liệu | Ràng buộc |
| --- | --- | --- |
| id | bigint | PK; NOT NULL; tự tăng |
| comment | varchar(1500) | NOT NULL |
| created_at | datetime(6) | NOT NULL |
| rating | int | NOT NULL |
| cleanliness | int | NULL; 1–5 nếu có |
| accuracy | int | NULL; 1–5 nếu có |
| author_id | bigint | FK → accounts.id; UNIQUE cùng listing_id; NOT NULL |
| listing_id | bigint | FK → listings.id; UNIQUE cùng author_id; NOT NULL |

#### 4.8.10 viewing_requests

| Cột | Kiểu dữ liệu | Ràng buộc |
| --- | --- | --- |
| id | bigint | PK; NOT NULL; tự tăng |
| message | varchar(500) | NOT NULL |
| created_at | datetime(6) | NULL đối với dữ liệu cũ |
| requested_at | datetime(6) | NOT NULL |
| status | varchar(20) | NOT NULL |
| listing_id | bigint | FK → listings.id; NOT NULL |
| tenant_id | bigint | FK → accounts.id; NOT NULL |

## 5. Chi tiết triển khai

### 5.1 Xử lý lịch và đồng thời

Khi gửi yêu cầu, service kiểm tra thời gian ở tương lai, khóa tài khoản chủ nhà rồi khóa tin, xác nhận tin còn hiển thị và kiểm tra lịch đã xác nhận của chủ nhà trong khoảng dưới một giờ. Hai người thuê khác nhau có thể gửi yêu cầu PENDING trùng giờ. Cùng một người không thể có hai yêu cầu đang chờ hoặc đã xác nhận cho cùng tin vào cùng thời điểm; sau khi hủy hoặc bị từ chối có thể đặt lại. Khi xác nhận, service khóa theo cùng thứ tự, khóa yêu cầu, kiểm tra quyền và kiểm tra lại xung đột. Locking read giúp lấy trạng thái đã cam kết mới nhất khi dùng MySQL với mức cô lập REPEATABLE READ.

Khóa tài khoản chủ nhà tuần tự hóa các quyết định lịch cho nhiều tin của cùng người. Kiểm thử đồng thời xác nhận hai yêu cầu cùng giờ ở hai tin: chỉ một yêu cầu thành công. Hủy lịch trước giờ xem giải phóng khung giờ; lịch cách đúng một giờ được chấp nhận. Chủ nhà khác có lịch độc lập.

Tác vụ nền kiểm tra yêu cầu PENDING đã đến giờ nhưng chưa được phản hồi và chuyển sang EXPIRED, đồng thời ghi nhật ký và tạo thông báo. Mỗi lần xử lý tối đa 100 yêu cầu, bắt đầu sau 60 giây và lặp lại sau 5 phút. Do đó thời gian chuyển trạng thái có thể trễ, nhất là khi tồn đọng nhiều yêu cầu. Khóa và kiểm tra trạng thái được thực hiện lại trong giao dịch trước khi cập nhật để tránh xử lý trùng hoặc ghi đè quyết định vừa được thực hiện.

![Hình: Luồng yêu cầu xem nhà](diagrams/Luong-lich-xem.png)

### 5.2 Bảo mật và phân quyền

Mật khẩu được mã hóa bằng BCrypt. Spring Security yêu cầu CSRF token cho thao tác thay đổi dữ liệu. Các biểu thức JPA dùng tham số, còn nội dung do người dùng nhập được Thymeleaf thoát khi hiển thị qua th:text. Service kiểm tra chủ sở hữu tin, người gửi yêu cầu và tác giả đánh giá trước khi thay đổi dữ liệu.

Một bộ giới hạn trong bộ nhớ cho phép tối đa 10 lần gửi đăng nhập trong 10 phút theo địa chỉ kết nối. Khi vượt ngưỡng ứng dụng trả HTTP 429 và Retry-After. Bộ giới hạn đặt lại khi tiến trình khởi động và không dùng chung giữa các máy. Khi chạy sau proxy, cần cấu hình địa chỉ nguồn đáng tin cậy và một bộ giới hạn dùng chung hoặc tại gateway. Cần HTTPS ở môi trường triển khai công khai; chưa có bằng chứng triển khai HTTPS trong phiên bản này. Log ứng dụng ghi kết quả đăng nhập thành công hoặc thất bại cùng mã SHA-256 của email, không ghi mật khẩu hay email nguyên văn. Đây là log ứng dụng, không phải bảng audit; mã băm cố định vẫn có thể bị đoán và cần được bảo vệ.

### 5.3 Ảnh, thông báo và xuất dữ liệu

Ứng dụng cho phép tối đa năm ảnh mỗi tin, giới hạn kích thước và kiểm tra nội dung ảnh PNG/JPEG trước khi lưu. Dữ liệu ảnh được mã hóa lại và lưu trong cơ sở dữ liệu. Đây là lựa chọn đơn giản cho đồ án, nhưng có thể làm database tăng nhanh; với hệ thống lớn hơn cần đánh giá lưu trữ đối tượng, chính sách xóa và sao lưu.

Thông báo được lưu trong cơ sở dữ liệu và gắn với người nhận; người dùng có thể đánh dấu đã đọc hoặc chưa đọc. Trang chủ tự kiểm tra số chưa đọc mỗi 15 giây khi tab đang hiển thị và khi quay lại tab. Đây là cập nhật định kỳ, không phải WebSocket, SSE hoặc email; nếu JavaScript tắt, cần tải lại trang. Danh sách tin của chủ nhà có chức năng xuất CSV và xử lý đầu ô có thể bị diễn giải như công thức bảng tính.

### 5.4 Xử lý lỗi

Các tham số không đúng kiểu, không hợp lệ hoặc thao tác sai trạng thái được xử lý ở controller/service và trả mã phù hợp. Các lỗi web quan trọng có trang thông báo, API có cấu trúc lỗi gồm status, message, timestamp và fieldErrors. Cần tiếp tục kiểm tra lỗi thực tế ở tất cả form và tình huống mất kết nối, thay vì suy ra ứng dụng đã xử lý đầy đủ mọi lỗi.

### 5.4.1 Kiểm tra dữ liệu theo lớp

Ở trình duyệt, biểu mẫu đăng tin sử dụng các thuộc tính required, min, max, maxlength và JavaScript để hiển thị thông báo bên cạnh trường. JavaScript loại trường hợp toàn khoảng trắng cho những trường cần nội dung và ngăn gửi biểu mẫu nhiều lần trong khi chờ. Nếu JavaScript tắt, HTML vẫn giữ các ràng buộc cơ bản, nhưng máy chủ vẫn phải coi dữ liệu từ trình duyệt là không đáng tin.

Ở máy chủ, ListingForm dùng Bean Validation cho độ dài, khoảng giá, số phòng và diện tích; controller nhận BindingResult và hiển thị form khi có lỗi. ListingService kiểm tra điều kiện tìm kiếm, tiện nghi tồn tại và quyền sở hữu. Các CHECK ở database bảo vệ thêm phạm vi dữ liệu. Ba lớp có vai trò bổ trợ: giao diện giúp người dùng sửa lỗi, service bảo vệ nghiệp vụ và database bảo vệ một phần tính toàn vẹn.

Đối với ảnh, service trước tiên kiểm tra quyền và số lượng. Nội dung tải lên phải đọc được bằng ImageIO, định dạng thực phải là PNG hoặc JPEG, kích thước file và tổng điểm ảnh không vượt giới hạn, ảnh sau mã hóa lại cũng phải trong giới hạn. Chỉ kiểm tra phần mở rộng tên file hoặc Content-Type từ client là không đủ vì cả hai có thể bị giả mạo.

### 5.4.2 Trạng thái lịch và tình huống biên

PENDING là yêu cầu mới chưa được chủ nhà xử lý. Chủ của tin có thể chuyển sang CONFIRMED hoặc DECLINED nếu điều kiện còn hợp lệ. Người thuê có thể chuyển PENDING hoặc CONFIRMED sang CANCELLED khi thời gian xem còn trong tương lai. Tác vụ nền chuyển PENDING đã đến giờ thành EXPIRED. Không có thao tác chung cho phép tùy ý đổi ngược một yêu cầu đã xử lý thành PENDING.

Khi thay đổi lịch đang chờ, service kiểm tra người thực hiện là người thuê sở hữu yêu cầu, tin còn hiển thị, thời gian cũ chưa đến và thời gian mới trong tương lai. Nếu thời gian mới nằm trong khoảng xung đột với lịch đã xác nhận của cùng chủ nhà, thao tác bị từ chối. Khi lưu thành công, hệ thống ghi UPDATE_VIEWING và thông báo cho chủ nhà.

Lưu trữ tin lấy khóa tin, thay status thành ARCHIVED và xử lý các yêu cầu PENDING gắn với tin. Mỗi yêu cầu bị hủy được ghi nhật ký và gửi thông báo cho người thuê. Nếu tin đã lưu trữ, thao tác lặp không tạo thêm thông báo. Các lịch đã xác nhận không bị tự động hủy theo quy tắc hiện tại; nhóm cần giải thích quyết định này và xem có phù hợp yêu cầu thực tế không.

### 5.5 Báo cáo sử dụng AI

Trợ lý AI Codex đã hỗ trợ xây dựng và chỉnh sửa mã nguồn, kiểm thử và bản thảo tài liệu theo yêu cầu trong cuộc trao đổi này. Ví dụ có thể kiểm tra trong mã gồm bộ lọc tìm tin và tài liệu API, kiểm tra xung đột lịch cùng kiểm thử đồng thời, cấu hình giới hạn đăng nhập và các tài liệu nhóm. Các thành viên cần trực tiếp đọc, chạy, giải thích và đánh giá từng phần trước khi nộp.

Nhóm cần tự bổ sung thông tin chính xác về các câu lệnh hoặc yêu cầu AI đã sử dụng, những thay đổi do từng thành viên thực hiện, lỗi đã phát hiện, bài học và đánh giá riêng. Không suy đoán tỷ lệ phần trăm công sức hoặc tạo thông tin đóng góp không có chứng cứ.

### 5.5.1 Phạm vi và cách ghi nhận

Công cụ được ghi nhận trong quá trình tạo bản làm việc là Codex. Yêu cầu của người dùng là tạo project House Rental Finder bằng Spring Boot, áp dụng kiến thức từ Lab 7 đến Lab 9, chuẩn bị tài liệu có thể chỉnh sửa và chia công việc thành ba phần để từng người tự kiểm tra, sửa và trình bày. Trợ lý đã trực tiếp tạo, chỉnh sửa và chạy kiểm thử trong thư mục project, đồng thời hỗ trợ đọc đề, viết tài liệu và tạo slide. Không coi nội dung do công cụ tạo là bằng chứng rằng thành viên đã tự thực hiện hoặc hiểu hết từng phần.

Mỗi ví dụ dưới đây mô tả công việc có thể đối chiếu với mã nguồn và kết quả kiểm thử, thay vì gán cho một thành viên chưa được xác nhận. Trước khi nộp, nhóm cần bổ sung lịch sử trao đổi, công cụ hoặc thao tác khác mà từng người thực tế đã dùng. Không ước lượng phần trăm công việc của AI hoặc của từng thành viên nếu không có căn cứ.

### 5.5.2 Tài khoản và phân quyền

Phạm vi hỗ trợ gồm các lớp Account, AccountService, SecurityConfig, biểu mẫu đăng nhập và chức năng quản lý tài khoản. Dự án dùng Spring Security cho xác thực, BCrypt cho mật khẩu, CSRF cho các thao tác thay đổi trạng thái và kiểm tra vai trò tại các đường dẫn phù hợp. Quản trị viên được tạo bằng biến môi trường; thông tin bí mật thật không nằm trong mã nguồn. Cần phân biệt xác thực người dùng với kiểm tra quyền sở hữu một bản ghi: chỉ biết một người có vai trò chủ nhà không đủ để kết luận họ sở hữu mọi tin.

Một vấn đề được phát hiện khi kiểm tra HTTP là đối chiếu toàn bộ authorities của phiên với dữ liệu tài khoản có thể khiến phiên hợp lệ bị loại khi framework thêm quyền xác thực. Bộ lọc hiện chỉ so sánh các quyền ROLE_ và security version; kiểm thử HomePageTest bao gồm tình huống quyền xác thực bổ sung và tình huống đổi quyền. Đây là thay đổi được kiểm tra ở mã và test, không phải chứng nhận hệ thống miễn nhiễm mọi lỗi bảo mật.

Người phụ trách nên mở SecurityConfig, lần theo một yêu cầu đăng nhập và một thao tác POST, rồi giải thích tại sao CSRF token cần tồn tại và vì sao kiểm tra quyền ở service vẫn quan trọng. Sau đó thử thay đổi trạng thái tài khoản bằng dữ liệu thử và quan sát phiên cũ. Nhóm cần tự ghi điều đã học từ quá trình thực hiện, tránh trình bày phần giải thích mẫu như trải nghiệm cá nhân đã xảy ra.

### 5.5.3 Cơ sở dữ liệu và tìm kiếm

Trợ lý đã hỗ trợ mô hình hóa Account, Listing, ViewingRequest cùng các bảng liên quan; tạo schema MySQL, sơ đồ quan hệ và lớp repository. Quan hệ nhiều-nhiều giữa tin và tiện nghi được thể hiện bằng bảng listing_amenities. Khóa ngoại giúp giữ liên kết giữa các bảng, trong khi các quy tắc như được phép đánh giá sau lịch đã xác nhận cần kiểm tra thêm ở tầng nghiệp vụ. Khóa ngoại đơn lẻ không đủ để diễn đạt toàn bộ quy tắc giữa nhiều bảng.

Ở chức năng tìm tin, bộ lọc được gửi tới controller và chuyển cho service/repository cùng thông tin phân trang, sắp xếp. Tham số truy vấn có giá trị rỗng được xử lý như không lọc; dữ liệu không hợp lệ phải bị từ chối. Khi đọc code, cần kiểm tra cả chiều tạo truy vấn, giới hạn kích thước trang, kết quả rỗng và việc giữ điều kiện lọc trong liên kết sang trang kế tiếp. Chỉ nhìn số lượng kết quả trên màn hình không chứng minh truy vấn trả đúng quyền truy cập hoặc chạy hiệu quả ở dữ liệu lớn.

Sơ đồ dữ liệu, script tạo bảng và entity là ba biểu diễn khác nhau của cùng thiết kế; khi thay đổi một nơi cần đối chiếu hai nơi còn lại. H2 giúp thử nhanh, nhưng hành vi khóa, collation và một số kiểu dữ liệu có thể khác MySQL. Nhóm cần tự chạy lại các tình huống liên quan trên database dự kiến dùng, ghi phiên bản và kết quả thay vì suy ra từ một lần chạy H2.

### 5.5.4 Lịch xem và kiểm tra đồng thời

Phần lịch xem minh họa yêu cầu nghiệp vụ đặc thù: yêu cầu đang chờ của các người thuê khác nhau có thể trùng giờ, nhưng khi xác nhận chỉ được chấp nhận nếu không xung đột với lịch đã xác nhận của cùng chủ nhà trong khoảng một giờ. Service khóa tài khoản chủ nhà rồi khóa tin và yêu cầu, giúp tuần tự hóa các quyết định cho nhiều tin. Tác vụ nền xử lý yêu cầu chưa được phản hồi sau giờ hẹn và tạo thông báo tương ứng.

Trợ lý đã tạo các kiểm thử đồng thời và kiểm thử hết hạn để kiểm tra những tình huống này. Khi đánh giá giải pháp, cần giải thích thứ tự lấy khóa, phạm vi giao dịch và nguyên nhân kiểm tra lại dữ liệu sau khi lấy khóa. Đối với lỗi xảy ra trong tác vụ nền, cần xem log và kết quả từng bản ghi; một lần tác vụ chạy không đồng nghĩa tất cả yêu cầu quá hạn đã được xử lý vì mỗi lượt có giới hạn số lượng.

Múi giờ và đồng hồ máy chủ ảnh hưởng thời điểm hết hạn; thời gian hiện lưu theo giờ địa phương không kèm múi giờ. Nhóm cần thống nhất múi giờ vận hành và kiểm thử lại trên database triển khai thực tế. Các kiểm thử đồng thời hiện tại không chứng minh hệ thống loại bỏ mọi nguy cơ deadlock dưới mọi tải.

### 5.5.5 Giao diện, thông báo và tài liệu

Trợ lý hỗ trợ xây dựng các trang Thymeleaf, JavaScript kiểm tra biểu mẫu, xem trước ảnh và cập nhật số thông báo. Giao diện hiển thị lỗi gần trường nhập giúp người dùng sửa dữ liệu, nhưng trình duyệt không phải ranh giới bảo mật; máy chủ vẫn phải kiểm tra. Với ảnh, phần xem trước không đồng nghĩa file đã được lưu; máy chủ kiểm tra nội dung và giới hạn trước khi ghi dữ liệu.

Số thông báo trên trang chủ được kiểm tra định kỳ bằng một yêu cầu cùng nguồn; API lấy tài khoản từ phiên hiện tại và không nhận tài khoản tùy ý từ tham số. Cách này đơn giản để triển khai trong project, nhưng có độ trễ tối đa theo chu kỳ khi tab đang hoạt động, phát sinh truy vấn định kỳ và không phải WebSocket hay SSE. Khi trình duyệt không chạy JavaScript, số được cập nhật khi người dùng tải lại trang.

Word, sơ đồ và PowerPoint là các bản làm việc có thể sửa; nội dung được đối chiếu với mã tại thời điểm tạo, không tự đồng bộ khi code thay đổi. Nhóm cần tự chụp màn hình từ ứng dụng thật, điền kết quả đo thật và cập nhật slide cùng báo cáo khi sửa chức năng. Không dùng hình minh họa hoặc kết quả cũ để khẳng định một môi trường triển khai đã hoạt động.

### 5.5.6 Quy trình nhóm xác nhận trước khi nộp

Bước 1: Mỗi thành viên đọc phần mã được giao, ghi luồng dữ liệu từ trang đến controller, service và repository, xác định các quyền truy cập cùng trường hợp lỗi. Khi gặp đoạn chưa hiểu, thành viên trao đổi với nhóm và chạy một tình huống nhỏ để kiểm chứng.

Bước 2: Tạo dữ liệu thử riêng, chạy các test liên quan và ghi môi trường, thời điểm, phiên bản mã, đầu vào, kết quả mong đợi và kết quả thực tế. Nếu phát hiện lỗi, mô tả cách tái hiện và xác nhận lại sau khi sửa. Không thay kết quả chưa chạy bằng chữ “đạt”.

Bước 3: Review thay đổi của người khác trên nhánh hoặc pull request, chạy lại kiểm thử liên quan và cập nhật sơ đồ hoặc tài liệu nếu thay đổi hợp đồng dữ liệu. Nhóm tự bổ sung đường dẫn commit, tên người review và biên bản họp dựa trên hoạt động thực tế.

Bước 4: Mỗi thành viên viết ngắn gọn điều đã hiểu, khó khăn thực sự gặp và cách khắc phục của mình. Các phần này phải do chính người đó xác nhận. Nội dung mẫu và câu hỏi gợi ý trong tài liệu bàn giao hỗ trợ chuẩn bị, không thay thế minh chứng học tập cá nhân.

### 5.6 Phân tích các trường hợp lỗi và quyết định triển khai

Một biểu mẫu có thể bị từ chối ở nhiều nơi. Trình duyệt hỗ trợ phát hiện sớm dữ liệu không đúng; controller xử lý định dạng và validation; service kiểm tra quyền và nghiệp vụ; cơ sở dữ liệu thực thi các ràng buộc đã khai báo. Các tầng này bổ sung cho nhau: dữ liệu gửi trực tiếp bằng HTTP có thể bỏ qua JavaScript, còn một điều kiện hợp lệ lúc mở form có thể thay đổi trước khi người dùng gửi.

Ví dụ xác nhận lịch gồm nhiều bước phụ thuộc. Service xác định chủ của tin, khóa tài khoản chủ nhà, rồi khóa tin và yêu cầu. Sau đó hệ thống đối chiếu chủ sở hữu, trạng thái hiển thị, thời điểm và lịch đã xác nhận trong khoảng một giờ cho mọi tin của chủ nhà. Kiểm thử đồng thời phải đọc trạng thái cuối trong database, không chỉ dựa vào thông báo của từng yêu cầu.

Các thao tác lập lịch cùng chủ nhà được tuần tự hóa, vì vậy thông lượng cho một chủ nhà có thể giảm khi có nhiều yêu cầu đồng thời. Khóa và truy vấn cần được đánh giá lại khi mở rộng quy mô; cần quan sát lỗi khóa, thử lại giao dịch phù hợp và kiểm tra MySQL trong môi trường vận hành. Không suy ra mọi nguy cơ deadlock đã được loại bỏ chỉ từ các ca thử hiện có.

Với ảnh, tên file hoặc Content-Type do trình duyệt gửi không chứng minh nội dung là ảnh hợp lệ. Service giải mã và áp dụng giới hạn kích thước, số pixel cùng số lượng ảnh mỗi tin. Khi hai lượt tải cùng lúc tại gần giới hạn, cần xác nhận số ảnh cuối cùng không vượt mức cho phép. Trình xem trước chỉ cho thấy trình duyệt đọc được tệp, không xác nhận máy chủ đã chấp nhận và lưu thành công.

Thông báo được ghi như dữ liệu gắn với người nhận và số chưa đọc được trình duyệt kiểm tra định kỳ. Ưu điểm là không cần kênh kết nối liên tục; đổi lại thông tin có thể trễ theo chu kỳ và yêu cầu đọc tăng theo số tab đang hoạt động. Trang phải xử lý tình huống mạng tạm lỗi và người dùng có thể tải lại để cập nhật. Không mô tả polling là cập nhật tức thời hay là WebSocket.

Xuất CSV cần xử lý cả cấu trúc dữ liệu lẫn cách công cụ bảng tính diễn giải nội dung. Dấu phẩy và dấu ngoặc kép phải được trích dẫn phù hợp; chuỗi bắt đầu bằng ký tự có thể tạo công thức cần được xử lý để giảm nguy cơ thực thi khi mở trong bảng tính. Kiểm thử service kiểm tra các trường hợp này, nhưng nhóm vẫn nên mở tệp thử trong phần mềm dự kiến sử dụng và xác nhận định dạng tiếng Việt.

## 6. Kiểm thử và đảm bảo chất lượng

Các bài kiểm thử tự động gồm kiểm thử service với Mockito, kiểm thử controller bằng MockMvc và kiểm thử tích hợp với H2. Ngày 10/12/2026, phiên chạy trên máy đã hoàn thành 100 bài Java bằng Eclipse Temurin 17.0.21.1, Maven 3.9.16 và H2 mặc định; 20 bài JavaScript chạy thành công bằng Node.js 24.12.0. Nhóm 17 bài tích hợp và đồng thời cũng được chạy riêng trên MySQL 8.0.44 cục bộ trong database tạm. Đây là ảnh chụp tại thời điểm kiểm tra, không bảo đảm mọi phiên bản sau đều có cùng kết quả; cần chạy lại trước khi nộp.

### 6.1 Các kịch bản cần kiểm tra

- Đăng ký hai bước, từ chối mật khẩu xác nhận không khớp và email đã tồn tại.
- Từ chối vai trò không hợp lệ khi đăng ký công khai.
- Xác thực quyền truy cập trang quản trị và ngăn người thuê tạo tài khoản quản trị.
- Đổi mật khẩu và kiểm tra phiên cũ bị vô hiệu hóa.
- Khóa tài khoản hoặc đổi vai trò, kiểm tra phiên không còn giữ quyền cũ.
- Tìm tin với nhiều điều kiện và từ chối khoảng giá không hợp lệ.
- Kiểm tra phân trang, sắp xếp chính và phụ ở các danh sách, cùng API trả lỗi có cấu trúc.
- Tải ảnh hợp lệ, từ chối ảnh giả hoặc quá giới hạn và ngăn người khác xóa ảnh.
- Người thuê gửi yêu cầu xem; thời gian quá khứ bị từ chối.
- Chủ nhà khác không thể xác nhận yêu cầu không thuộc tin của mình.
- Hai xác nhận cùng giờ cho các tin của cùng chủ nhà chỉ có một yêu cầu thành công.
- Hủy lịch đã xác nhận trước giờ xem, sau đó cho phép sử dụng lại khung giờ.
- Người thuê chỉ sửa yêu cầu của mình khi đang chờ và chưa đến giờ.
- Lưu trữ tin hủy các yêu cầu đang chờ và tạo thông báo.
- Chỉ người có lịch đã xác nhận và đã đến giờ mới được đánh giá; chỉ tác giả sửa hoặc xóa.
- Kiểm tra CSV không tạo công thức ngoài ý muốn trong phần mềm bảng tính.
- Kiểm tra giới hạn đăng nhập, thời gian chờ và nhiều yêu cầu đồng thời.

Một số kịch bản được bao phủ bởi nhiều assertion trong cùng bài kiểm thử, nên số kịch bản không tương đương số bài kiểm thử. Cần bổ sung kiểm thử trực quan trên 1920x1080, 768x1024 và 375x667, đo hiệu năng, kiểm tra khả năng truy cập và ghi kết quả thật.

### 6.1.1 Thiết kế ca kiểm thử - tài khoản

TC01 - Đăng ký trùng email. Chuẩn bị một email đã được đăng ký, gửi form mới với cùng email. Kết quả mong đợi là không tạo tài khoản thứ hai và giao diện đưa ra lỗi phù hợp. Nên thử cả khác biệt chữ hoa/chữ thường vì service tìm email không phân biệt hoa thường và database có khóa duy nhất.

TC02 - Truy cập chức năng quản trị bằng người thuê. Đăng nhập TENANT và gửi yêu cầu tới chức năng tạo tài khoản trong /admin. Kết quả mong đợi là HTTP 403 và AccountService không được gọi để tạo bản ghi. AdminDashboardTest kiểm tra trường hợp này qua MockMvc.

TC03 - Phiên sau khi thay đổi thông tin bảo mật. Tạo hai phiên cho cùng tài khoản. Đổi mật khẩu, hoặc khóa rồi mở khóa, hoặc đổi vai trò rồi đổi lại bằng quản trị viên. Ở lần truy cập tiếp theo, phiên cũ phải bị vô hiệu hóa. Kiểm thử service đối chiếu securityVersion; HomePageTest kiểm tra bộ lọc phiên khi giá trị đã thay đổi.

TC04 - Giới hạn đăng nhập. Từ một địa chỉ kết nối trong môi trường kiểm thử, gửi mười lần đăng nhập, sau đó gửi lần thứ mười một. Kết quả mong đợi là lần thứ mười một nhận HTTP 429 với Retry-After. Kiểm thử đồng thời trong LoginRateLimiterTest kiểm tra số yêu cầu được phép không vượt ngưỡng. Đây không phải đánh giá chống tấn công phân tán ở môi trường thật.

### 6.1.2 Thiết kế ca kiểm thử - tin và ảnh

TC05 - Dữ liệu tin không hợp lệ. Chủ nhà gửi tiêu đề chỉ có khoảng trắng hoặc giá nhỏ hơn 1. Kết quả mong đợi là form có lỗi và không gọi thao tác tạo tin. ListingFormWebTest gửi trực tiếp HTTP giả lập để chứng minh máy chủ vẫn từ chối, không chỉ dựa vào JavaScript.

TC06 - Bộ lọc tìm kiếm. Tạo tin với khu vực, giá, phòng ngủ, diện tích và tiện nghi đã biết, sau đó kết hợp các điều kiện phù hợp và không phù hợp. Kết quả mong đợi là chỉ tin thỏa tất cả điều kiện và có trạng thái AVAILABLE được trả về. Kiểm tra thêm minRent lớn hơn maxRent và tham số số không đúng kiểu.

TC07 - Tải ảnh không hợp lệ. Dùng một file có tên và Content-Type PNG nhưng nội dung không phải ảnh, rồi thử ảnh hợp lệ và ảnh vượt giới hạn số lượng. Kết quả mong đợi là file giả bị từ chối, ảnh hợp lệ được lưu và giới hạn năm ảnh được thực thi. Thử người không phải chủ tin để kiểm tra HTTP 403.

Kiểm tra đồng thời: khi một tin đã có bốn ảnh, thử hai lượt tải hợp lệ cùng lúc. Chỉ một lượt thành công và số ảnh cuối cùng là năm. ViewingConcurrencyTest đã kiểm tra tình huống này trên H2 và MySQL 8.0.44 trong môi trường cục bộ.

TC08 - Xuất CSV an toàn cho bảng tính. Tạo giá trị có dấu phẩy hoặc ngoặc kép và giá trị bắt đầu bằng ký tự có thể tạo công thức. Kết quả mong đợi là dữ liệu được trích dẫn đúng định dạng CSV và nội dung có nguy cơ được xử lý để không trở thành công thức khi mở bằng bảng tính. ListingExportServiceTest kiểm tra những quy tắc đó ở mức service.

### 6.1.3 Thiết kế ca kiểm thử - lịch và đánh giá

TC09 - Quyền xác nhận lịch. Người thuê gửi yêu cầu cho tin của chủ A. Chủ B cố xác nhận bằng mã yêu cầu đó. Kết quả mong đợi là HTTP 403 và trạng thái vẫn PENDING. Sau đó chủ A có thể phản hồi nếu lịch vẫn hợp lệ.

TC10 - Hai yêu cầu trùng giờ. Hai người thuê tạo hai PENDING cho cùng một tin hoặc hai tin của cùng chủ nhà, cùng hoặc gần thời gian, sau đó gửi hai thao tác xác nhận đồng thời. Kết quả mong đợi là chỉ một yêu cầu chuyển CONFIRMED; yêu cầu còn lại không được xác nhận. ViewingConcurrencyTest chạy hai luồng và kiểm tra số bản ghi CONFIRMED cuối cùng.

TC11 - Hủy để giải phóng khung giờ. Với hai yêu cầu trùng giờ, xác nhận yêu cầu đầu, kiểm tra yêu cầu sau không được xác nhận, người thuê hủy lịch đầu trước giờ hẹn và thử xác nhận lại yêu cầu sau. Kết quả mong đợi là lần thử sau thành công nếu không còn xung đột khác.

TC12 - Sửa lịch đang chờ. Người thuê khác thử sửa yêu cầu và bị từ chối. Người thuê sở hữu thay thời gian sang tương lai và lời nhắn hợp lệ; chủ nhà nhận thông báo. Sau khi chủ nhà xác nhận, thử sửa tiếp phải thất bại. Các bước này được kiểm tra trong HouseRentalIntegrationTest.

TC13 - Xử lý quá hạn. Tạo trong database thử một PENDING đã đến giờ, một PENDING trong tương lai và một CONFIRMED đã qua. Khi xử lý hết hạn, chỉ bản ghi PENDING quá hạn chuyển EXPIRED; gọi lại không tạo thông báo trùng. Kiểm thử ghi nhận thông báo, audit và số lượng trên dashboard.

TC14 - Điều kiện đánh giá. Thử đánh giá trước khi có lịch đã xác nhận và đã đến giờ; kết quả mong đợi là từ chối. Sau khi chuẩn bị lịch hợp lệ trong dữ liệu thử, tạo đánh giá và kiểm tra ràng buộc một đánh giá cho mỗi cặp tác giả-tin. Tác giả khác hoặc chủ tin không được sửa/xóa đánh giá của người thuê. ReviewFlowIntegrationTest kiểm tra tạo, hiển thị hai điểm phụ, sửa, xóa và thoát nội dung HTML với dữ liệu H2 và Spring Security; bài này không thay thế kiểm thử trực quan trên trình duyệt.

TC15 - Cách ly kết quả lịch. Với hai chủ nhà và hai người thuê, tạo yêu cầu gắn với các tin khác nhau, sau đó tìm theo từng tài khoản và các bộ lọc. Kết quả mong đợi là mỗi người thuê chỉ nhận lịch của mình và mỗi chủ nhà chỉ nhận lịch cho tin của mình, kể cả khi tham số tìm kiếm giống nhau.

### 6.1.4 Phân biệt bằng chứng kiểm thử

Kiểm thử H2 và MockMvc chạy tại máy phát triển là bằng chứng cho các tình huống được viết trong mã test, không phải chứng nhận khả năng mở rộng hay an toàn hoàn chỉnh. Kiểm thử MySQL cục bộ có thêm giá trị với kiểu dữ liệu, truy vấn và khóa của MySQL, nhưng không chứng minh hành vi ở một nền tảng hosting khác hoặc ở quy mô tải lớn.

Script scripts/http-smoke.py đã được chạy với ứng dụng thật trên HTTP và H2 tạm. Script tạo dữ liệu, do đó chỉ dùng trên máy cục bộ với database H2 mới. Nó bao phủ các luồng mô tả trong docs/Kiem-thu-HTTP.md, nhưng không chạy JavaScript và không kiểm tra kích thước màn hình. Nhóm cần lưu log mới, ảnh chụp thật và phiên bản commit tương ứng nếu dùng làm minh chứng.

Khi báo cáo lỗi, nhóm có thể sử dụng các trường sau: mã lỗi, ngày phát hiện, vai trò đăng nhập, môi trường và commit, điều kiện ban đầu, các bước tái hiện, kết quả thực tế, kết quả mong đợi, mức độ ảnh hưởng, thay đổi sửa lỗi và kết quả kiểm tra lại. Không điền tên người báo, ngày hoặc kết quả chưa thực hiện.

### 6.2 Lỗi đã phát hiện và giới hạn

Trong quá trình kiểm thử HTTP cục bộ, bộ lọc phiên từng so sánh thêm quyền không thuộc vai trò và làm phiên hợp lệ bị loại. Bộ lọc được điều chỉnh chỉ so sánh các quyền ROLE_ và có kiểm thử hồi quy. Một biểu thức trên dashboard cũng được sửa sau khi kiểm tra trang thực tế. Nhóm cần tiếp tục ghi lại lỗi, bước tái hiện, nguyên nhân và cách kiểm tra bản sửa khi làm việc.

Các điểm còn thiếu so với đề gồm các phần CRUD và năm bộ lọc cho tất cả thực thể chính, đánh giá mức độ thực tế và bao phủ tình huống của dữ liệu mẫu, các ràng buộc cơ sở dữ liệu, tài liệu hoàn chỉnh, lịch sử Git thật, URL công khai và kiểm tra giao diện. Không nên sử dụng số lượng bài kiểm thử như bằng chứng hoàn thành toàn bộ yêu cầu.

### 6.3 Quy trình ghi nhận và kiểm tra hồi quy

Với mỗi lỗi, người phát hiện ghi phiên bản mã, môi trường, vai trò, dữ liệu chuẩn bị, các bước tái hiện, kết quả mong đợi và kết quả thực tế. Sau khi sửa, một thành viên khác có thể chạy lại đúng các bước với dữ liệu tương đương. Nếu lỗi không tái hiện, cần ghi rõ điều kiện chưa đủ hoặc môi trường khác biệt thay vì tự kết luận đã sửa.

Một bài kiểm thử hồi quy có giá trị khi thất bại trước bản sửa và thành công sau bản sửa đối với điều kiện cụ thể. Chẳng hạn, kiểm tra người thuê truy cập chức năng quản trị cần xác nhận mã phản hồi và không có thao tác tạo tài khoản; kiểm tra hai xác nhận đồng thời cần đọc lại số bản ghi xác nhận. Những kiểm tra này không thay thế đánh giá tổng thể về bảo mật hoặc khả năng chịu tải.

Trước khi bàn giao, chạy bộ test Java và JavaScript trên phiên bản sẽ trình bày; chạy kiểm thử MySQL khi nhóm dùng MySQL. Các bước giao diện, HTTPS, triển khai và phục hồi dữ liệu cần bằng chứng riêng vì kết quả test tự động không chứng minh những bước đó. Nếu thêm hoặc sửa code sau khi chụp kết quả, nhóm ghi lại lần chạy mới và cập nhật số liệu trong báo cáo và slide.

Để kiểm tra trực quan có hệ thống, thử cùng một luồng trên màn hình lớn, máy tính bảng và điện thoại: đăng nhập, nhập tìm kiếm, đọc kết quả, gửi biểu mẫu và xem lỗi. Quan sát nội dung bị tràn, điều khiển bị che, khả năng dùng bàn phím và thông báo lỗi. Ghi thiết bị hoặc kích thước trình duyệt, ngày kiểm tra và ảnh chụp thật; chưa có kết quả thì ghi chưa kiểm tra.

## 7. Triển khai và vận hành

Chưa có môi trường triển khai công khai được xác minh. Repository có Dockerfile, Docker Compose và hướng dẫn cấu hình, nhưng Docker chưa được chạy thử trên máy tạo dự án. Cấu hình Compose chỉ mở ứng dụng trên localhost và lưu database trong volume. Đây là cấu hình cho phát triển, không phải bằng chứng triển khai trực tuyến.

GitHub Actions được cấu hình để chạy Maven test và đóng gói khi có push hoặc pull request sau khi đưa repository lên GitHub. Workflow chưa được quan sát chạy trên GitHub và không tự triển khai. Trước khi công bố cần chọn nền tảng, thiết lập HTTPS, cơ sở dữ liệu, biến môi trường, sao lưu, giám sát và thử khôi phục. Nhóm cần ghi lại các bước đã thực hiện và ảnh minh chứng thật.

### 7.1 Kế hoạch triển khai và xác minh sau triển khai

Nhóm chưa có tài khoản dịch vụ hay URL công khai đã xác minh. Phương án trong tài liệu triển khai mô tả máy chủ Linux, Docker Compose, MySQL và reverse proxy có HTTPS; đây là hướng dẫn để nhóm thực hiện, không phải nhật ký triển khai thành công. Chi phí máy chủ, tên miền và điều kiện sử dụng cần được nhóm kiểm tra với nhà cung cấp trước khi đăng ký.

Trước khi chạy trên máy chủ, nhóm tạo cấu hình bí mật riêng, giới hạn cổng database và chuẩn bị tên miền. Sau khi khởi động ứng dụng, kiểm tra dịch vụ và log cục bộ trước, tiếp theo cấu hình DNS, HTTPS và truy cập từ một thiết bị khác. Việc kiểm tra từ máy chủ bằng localhost chỉ xác nhận một phần đường đi; chưa đủ chứng minh người ngoài có thể mở website.

Sau khi công khai, dùng dữ liệu thử an toàn để kiểm tra đăng ký, đăng nhập, phân quyền, tìm tin, tạo lịch, tải ảnh và đăng xuất. Cần kiểm tra cả truy cập trái quyền và việc cookie đăng nhập hoạt động qua HTTPS. Nếu dùng dữ liệu demo với mật khẩu dùng chung, chỉ sử dụng trong môi trường riêng theo hướng dẫn và không bật profile đó trên website công khai.

Vận hành dữ liệu cần một lịch sao lưu, vị trí lưu an toàn và bài thử khôi phục trên môi trường riêng. Trước mỗi cập nhật có thay đổi cấu trúc, nhóm sao lưu và thử quy trình migration; cấu hình Hibernate update hiện tại không phải một hệ thống migration có phiên bản. Ghi người thực hiện, thời điểm, phiên bản và kết quả thực tế để nhóm có thể giải thích khi trình bày.

## 8. Hướng dẫn sử dụng

Chạy mvn test rồi mvn spring-boot:run tại thư mục chứa pom.xml, mở địa chỉ localhost:8080. H2 mặc định mất dữ liệu khi ứng dụng dừng. Profile demo với DEMO_PASSWORD hợp lệ trên database mới tạo 121 tài khoản, 100 tin, 160 lịch, 100 đánh giá, 20 tin yêu thích và 30 thông báo giả lập; các bản ghi là dữ liệu minh họa, không phải thông tin người dùng hoặc tin nhà thật. Tất cả tài khoản demo dùng chung mật khẩu do người chạy đặt, vì vậy chỉ dùng trong môi trường riêng để học và kiểm thử. README mô tả thêm cấu hình MySQL và quản trị viên.

Người thuê: đăng ký với vai trò người thuê, tìm tin theo tiêu chí, lưu tin hoặc gửi yêu cầu xem. Mở lịch xem của tôi để theo dõi, sửa yêu cầu còn chờ hoặc hủy lịch phù hợp. Sau lịch đã xác nhận và đến giờ, mở trang đánh giá của tin để viết nhận xét.

Chủ nhà: đăng nhập với vai trò chủ nhà, tạo tin, chọn tiện nghi và tải ảnh. Mở danh sách tin của tôi để sửa hoặc lưu trữ. Trong mục yêu cầu đã nhận, xem và phản hồi từng yêu cầu. Nếu lịch đã trùng với lịch đã xác nhận, chọn phương án khác sau khi trao đổi với người thuê.

Quản trị viên: đăng nhập bằng tài khoản được khởi tạo an toàn, mở trang quản trị để xem tổng quan, tạo tài khoản, lọc tài khoản, thay đổi vai trò và trạng thái, hoặc xem nhật ký. Cần thêm ảnh chụp màn hình thật của từng luồng sau khi nhóm kiểm tra giao diện.

### 8.1 Chuẩn bị môi trường thử

Mở thư mục chứa pom.xml bằng IDE hoặc terminal. Cần Java 17 trở lên và Maven; Node.js chỉ cần nếu chạy các kiểm thử JavaScript. Chạy mvn test để kiểm tra các bài Java, sau đó chạy mvn spring-boot:run. Khi ứng dụng khởi động thành công, mở http://localhost:8080 trên cùng máy. Địa chỉ localhost chỉ truy cập ứng dụng trên máy đang chạy, không phải đường dẫn công khai để gửi cho giảng viên.

Cấu hình mặc định dùng H2 trong bộ nhớ nên dữ liệu thử mất khi tiến trình dừng. Nếu nhóm cần dữ liệu tồn tại qua nhiều lần chạy, cấu hình MySQL theo README hoặc hướng dẫn triển khai và thử sao lưu trước. Không đưa mật khẩu thật vào mã, báo cáo, slide, ảnh chụp hoặc repository. Khi trình bày với dữ liệu demo, giải thích rõ đó là dữ liệu giả lập; profile demo tạo nhiều tài khoản dùng chung một mật khẩu nên chỉ sử dụng trong môi trường riêng.

### 8.2 Đăng ký và quản lý hồ sơ

Trên trang chủ, chọn Đăng ký. Ở bước một nhập họ tên, email và chọn vai trò; ở bước hai nhập và xác nhận mật khẩu. Khi JavaScript tắt, cả hai nhóm trường hiển thị trên cùng biểu mẫu. Máy chủ vẫn kiểm tra các trường và từ chối mật khẩu xác nhận không khớp. Ứng dụng chưa gửi email xác minh. Nếu thông tin chưa hợp lệ hoặc email đã được dùng, kiểm tra thông báo ở biểu mẫu và chỉnh sửa trước khi gửi lại. Đăng nhập bằng email và mật khẩu vừa tạo; sau khi đăng nhập, trang chủ hiển thị các chức năng tương ứng vai trò.

Trong Hồ sơ, người dùng có thể cập nhật tên và số điện thoại, hoặc dùng chức năng đổi mật khẩu với mật khẩu hiện tại. Sau khi đổi mật khẩu, các phiên cũ bị yêu cầu đăng nhập lại ở lần truy cập tiếp theo. Khi trình diễn, nên dùng hai cửa sổ hoặc hai phiên thử độc lập để quan sát quy tắc này và không dùng mật khẩu cá nhân thật làm dữ liệu mẫu.

### 8.3 Người thuê tìm nhà và gửi yêu cầu

Mở Tìm nhà, nhập một hoặc nhiều điều kiện như khu vực, khoảng giá, số phòng ngủ tối thiểu, diện tích và tiện nghi. Có thể chọn sắp xếp chính theo thời gian hoặc giá, rồi chọn diện tích hoặc số phòng làm tiêu chí phụ khi giá trị chính bằng nhau. Chọn số kết quả trên một trang rồi nhấn Tìm nhà. Trang hiển thị số kết quả phù hợp và khoảng đang xem; khi không có kết quả, hãy thử bỏ bớt điều kiện hoặc kiểm tra lại khoảng giá.

Chọn tên tin trong kết quả tìm kiếm để mở trang chi tiết, xem mô tả, tiện ích và toàn bộ ảnh. Trên một tin, người thuê có thể lưu tin yêu thích để xem lại sau, hoặc chọn Yêu cầu xem nhà. Chọn thời gian trong tương lai và điền lời nhắn nếu cần. Sau khi gửi, mở Lịch xem của tôi để xem trạng thái. Khi yêu cầu đang chờ và chưa đến giờ, người thuê có thể sửa thời gian, lời nhắn hoặc hủy theo quy tắc; người thuê chỉ xem và thao tác trên lịch của chính mình.

Chủ nhà có thể đã xác nhận một lịch khác trong khoảng một giờ cho cùng tin hoặc tin khác của mình. Khi đó một yêu cầu mới hoặc thao tác xác nhận có thể bị từ chối do xung đột; hai người thuê khác nhau vẫn có thể gửi yêu cầu đang chờ cho cùng khung giờ trước khi một yêu cầu được xác nhận. Người dùng cần liên hệ và chọn thời gian khác; ứng dụng hiện không tự đề xuất khung giờ thay thế.

Sau khi lịch đã xác nhận và đã đến giờ xem, người thuê có thể mở phần đánh giá của tin, chọn một đến năm sao, nhập nhận xét và có thể chấm riêng độ sạch sẽ, độ chính xác của thông tin. Nếu chưa đủ điều kiện hoặc đã có đánh giá, giao diện nêu lý do và giữ nội dung đã nhập để xem lại. Người thuê chỉ được sửa hoặc xóa đánh giá do mình viết. Nếu sửa mà nhập sai, trang báo lỗi và giữ lại nội dung để chỉnh sửa; máy chủ vẫn kiểm tra quyền tác giả. Trang đánh giá có thể lọc theo tác giả, từ khóa, điểm và khoảng ngày; có thể chọn sắp xếp phụ khi giá trị chính bằng nhau.

### 8.4 Chủ nhà đăng tin và phản hồi lịch

Đăng nhập bằng tài khoản chủ nhà và mở Quản lý tin hoặc Đăng tin. Nhập tiêu đề, khu vực, địa chỉ, giá thuê, số phòng, diện tích và mô tả; chọn các tiện nghi phù hợp. Kiểm tra lỗi hiển thị cạnh trường nếu dữ liệu bị từ chối. Việc kiểm tra ở trình duyệt giúp phát hiện sớm, nhưng dữ liệu vẫn được kiểm tra ở máy chủ khi gửi.

Sau khi tạo tin, mở danh sách tin của tôi để sửa, quản lý ảnh hoặc lưu trữ tin. Trang ảnh cho phép chọn JPEG hoặc PNG và hiển thị xem trước khi trình duyệt hỗ trợ. Chỉ sau khi bấm tải lên và được máy chủ chấp nhận thì ảnh mới được lưu. Hiện mỗi tin được tối đa năm ảnh; tệp và ảnh sau xử lý có giới hạn 2 MB và số pixel cũng được kiểm tra.

Mở Yêu cầu xem nhà để tìm yêu cầu theo tiêu đề tin, khu vực, người thuê, trạng thái và khoảng ngày; chọn thứ tự chính và phụ khi cần. Chỉ xác nhận khi thời gian phù hợp; nếu lịch không còn hợp lệ hoặc bị xung đột, làm theo thông báo trên trang và chọn phương án khác. Khi cần ngừng hiển thị tin, dùng thao tác lưu trữ: các yêu cầu đang chờ cho tin bị hủy, còn lịch đã xác nhận được giữ theo quy tắc hiện tại.

Chủ nhà có thể xuất danh sách tin của mình dưới dạng CSV để xem trong công cụ bảng tính. Tệp xuất là dữ liệu tại thời điểm tạo và không tự cập nhật khi tin thay đổi. Chỉ chia sẻ tệp khi thông tin phù hợp với người nhận và cần kiểm tra dữ liệu trước khi trình bày.

### 8.5 Quản trị, thông báo và xử lý sự cố

Quản trị viên ban đầu được tạo bằng biến môi trường theo README. Trên trang quản trị, có thể xem thống kê tổng quan, tìm tài khoản theo tên, email, điện thoại, vai trò và trạng thái; tạo tài khoản hoặc thay đổi quyền và trạng thái. Không tự hạ quyền ADMIN hoặc tự vô hiệu hóa tài khoản đang thao tác. Tài khoản tạo cho người khác cần mật khẩu tạm được chuyển qua kênh phù hợp và người nhận nên đổi mật khẩu.

Trang chủ hiển thị số thông báo chưa đọc. Khi tab đang hiển thị và JavaScript hoạt động, số được kiểm tra định kỳ sau 15 giây và khi người dùng quay lại tab. Trong trung tâm thông báo, người nhận có thể đánh dấu đã đọc hoặc chưa đọc. Nếu mạng gián đoạn, số đã hiển thị có thể chưa phản ánh dữ liệu mới; hãy khôi phục kết nối hoặc tải lại trang.

Nếu ứng dụng không mở được, kiểm tra tiến trình Maven còn chạy, cổng 8080 có bị chương trình khác chiếm hay không và thông báo lỗi trong terminal. Nếu MySQL không kết nối, kiểm tra dịch vụ database, URL, tên tài khoản và mật khẩu cấu hình; không gửi ảnh chứa mật khẩu lên Git. Nếu lỗi liên quan dữ liệu, ghi bước tái hiện và dùng cơ sở dữ liệu thử riêng trước khi thay đổi dữ liệu chung.

### 8.6 Kịch bản trình bày cho ba người

Người thứ nhất trình bày đăng ký, đăng nhập, hồ sơ và quyền quản trị; giải thích CSRF, BCrypt và cách phiên cũ bị vô hiệu khi quyền thay đổi. Người thứ hai tạo một tin, chọn tiện nghi, tải ảnh, tìm tin theo bộ lọc và giải thích quan hệ giữa tin với tiện nghi. Người thứ ba gửi yêu cầu xem, phản hồi trạng thái, trình bày một tình huống xung đột và giải thích cách kiểm thử.

Trước buổi trình bày, cả nhóm nên chạy thử trên máy thực tế, chuẩn bị dữ liệu giả không nhạy cảm và ghi lại những gì đã xảy ra. Cần có phương án dùng localhost khi đường truyền không ổn định, nhưng phương án đó không thay thế yêu cầu địa chỉ công khai nếu giảng viên yêu cầu. URL, thông tin demo và kết quả được đưa vào báo cáo sau khi nhóm xác minh, không điền bằng dữ liệu suy đoán.

## 9. Phối hợp ba thành viên

Phân công đề xuất: thành viên 1 kiểm tra tài khoản, bảo mật và quản trị; thành viên 2 kiểm tra tin nhà, ảnh, tiện nghi, tìm kiếm và dữ liệu; thành viên 3 kiểm tra lịch xem, thông báo, đánh giá và tích hợp kiểm thử. Cả ba cùng kiểm tra giao diện, tài liệu và demo. Hướng dẫn chi tiết hiện có trong docs/Phan-cong-kiem-thu-3-nguoi.docx.

Phần này chưa phải thống kê đóng góp thực tế. Nhóm cần ghi tên, công việc đã hoàn thành, link pull request, số liệu Git, thời gian họp và cách giải quyết khó khăn theo sự thật. Mỗi thành viên viết phản ánh cá nhân bằng trải nghiệm của mình. Không tạo commit hoặc số liệu giả để đáp ứng số lượng trong đề.

## 10. Kết luận và hướng phát triển

Phiên bản hiện tại đã kết nối quy trình tìm nhà và yêu cầu xem, thể hiện quan hệ dữ liệu, phân quyền, kiểm tra xung đột và một số tính năng nâng cao. Các bài kiểm thử cung cấp bằng chứng cho từng tình huống đã kiểm tra, nhưng không thay thế việc kiểm tra tất cả tiêu chí và không chứng minh ứng dụng đã sẵn sàng triển khai công khai.

Ưu tiên tiếp theo là đối chiếu từng tiêu chí CRUD, bộ lọc và dữ liệu mẫu với đề; hoàn thiện các ràng buộc database và kiểm thử UI; chuẩn bị báo cáo, bằng chứng cộng tác và triển khai thực tế. Sau đó có thể mở rộng thông báo email, lưu ảnh trong dịch vụ đối tượng và quy trình migration có phiên bản.

## Tài liệu tham chiếu nội bộ

- final_project_description_v3.pdf - đề và tiêu chí chấm do người dùng cung cấp.
- README.md - cách chạy, cấu hình và giới hạn hiện tại.
- docs/So-do-va-thiet-ke.md - sơ đồ, phụ thuộc hàm và chỉ mục.
- docs/API.md và docs/openapi.yaml - hợp đồng API hiện có.
- docs/DEPLOYMENT.md và docs/CONTRIBUTING.md - hướng dẫn vận hành và làm việc nhóm.
- src/test/java - mã kiểm thử và các tình huống kiểm tra.
