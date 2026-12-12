# API tìm tin nhà

## API cho React

React dùng cùng phiên đăng nhập với Spring Security. Lấy `GET /api/v1/csrf` trước mỗi thao tác ghi, gửi token trong header mà API trả về; token thay đổi sau đăng nhập và đăng xuất. `POST /login` nhận form `username` và `password`, với header `X-Requested-With: XMLHttpRequest` để nhận HTTP 204 hoặc 401 thay vì chuyển trang. `POST /logout` dùng cùng header và CSRF. `GET /api/v1/session` trả thông tin tài khoản hiện tại, không bao gồm mật khẩu.

| Phương thức và đường dẫn | Chức năng |
|---|---|
| `POST /api/v1/register` | Đăng ký người thuê hoặc chủ nhà. |
| `GET /api/v1/listing-cards` | Tìm tin hiển thị, lọc và phân trang; có ID ảnh đại diện. |
| `GET /api/v1/listings/{id}/photos` | Lấy ID ảnh của tin công khai. |
| `PUT /api/v1/profile`, `PUT /api/v1/profile/password` | Cập nhật hồ sơ hoặc đổi mật khẩu. |
| `GET /api/v1/my-listings`, `GET /api/v1/my-listings/{id}` | Chủ nhà xem tin và dữ liệu sửa tin của mình. |
| `GET/POST /api/v1/my-listings/{id}/photos`, `DELETE /api/v1/my-listings/{id}/photos/{photo}` | Chủ nhà quản lý ảnh của mình. |
| `GET /api/v1/favorites`, `POST/DELETE /api/v1/favorites/{id}` | Người thuê quản lý tin yêu thích. |
| `GET /api/v1/viewings/mine` hoặc `/received`, `POST /api/v1/viewings` | Xem hoặc tạo lịch theo vai trò; có phân trang. |
| `PUT /api/v1/viewings/{id}/edit`, `POST /api/v1/viewings/{id}/cancel` hoặc `/respond` | Sửa, hủy hoặc phản hồi lịch theo quyền. |
| `GET/POST /api/v1/listings/{id}/reviews`, `PUT/DELETE /api/v1/listings/{id}/reviews/{reviewId}` | Xem và quản lý đánh giá; backend kiểm tra tác giả và điều kiện. |
| `GET /api/v1/notifications`, `POST /api/v1/notifications/{id}/read` hoặc `/unread` | Thông báo của tài khoản hiện tại. |
| `GET /api/v1/admin/listings`, `POST /api/v1/admin/listings/{id}/approve` hoặc `/reject` | Admin xem và xử lý tin chờ duyệt. |
| `GET/POST /api/v1/admin/accounts`, `PUT /api/v1/admin/accounts/{id}` | Admin xem, tạo tài khoản và cập nhật vai trò hoặc trạng thái. |
| `GET /api/v1/admin/dashboard`, `GET /api/v1/admin/audit` | Admin xem số liệu và nhật ký. |

Các endpoint cần đăng nhập và quyền tương ứng; tên người dùng được lấy từ session, không nhận từ tham số client. Ảnh tin chưa công khai chỉ được xem qua `/private-photos/{id}` bởi chủ tin hoặc admin. Các endpoint mới cần được cập nhật vào OpenAPI và tiếp tục kiểm thử các trường hợp biên.

API JSON công khai có `GET /api/v1/listings` tìm tin, `GET /api/v1/listings/{id}` xem chi tiết và `GET /api/v1/amenities` lấy danh sách tiện nghi. Chủ nhà đã đăng nhập có thể tạo, sửa và lưu trữ tin qua API. Frontend React dùng thêm các endpoint trong mục “API cho React” bên dưới. Tệp [openapi.yaml](openapi.yaml) hiện mô tả API ban đầu và cần được mở rộng theo các endpoint mới trước khi nộp.

Sau khi khởi động ứng dụng, thử từ PowerShell:

```powershell
Invoke-RestMethod 'http://localhost:8080/api/v1/listings?minRent=2000000&maxRent=5000000&minBedrooms=1&minArea=20&order=priceAsc&page=0&size=10'
```

Các điều kiện có thể kết hợp: `keyword`, `district`, `minRent`, `maxRent`, `minBedrooms`, `minArea` và `amenityId`. Giá tính bằng đồng Việt Nam mỗi tháng, diện tích tính bằng m². Lấy `id` và `name` của tiện nghi từ `GET /api/v1/amenities`, sau đó dùng ID làm `amenityId` trong tìm kiếm.

Chi tiết `GET /api/v1/listings/{id}` trả thông tin tin, danh sách tiện nghi, tên và số điện thoại liên hệ của chủ nhà nếu có. Tin không tồn tại hoặc không hiển thị trả HTTP 404. Cả ba endpoint đọc đều không yêu cầu đăng nhập.

`page` bắt đầu từ 0 và tối đa 100000. `size` nhận 10, 20, 50 hoặc 100. `order` nhận `newest` (mặc định), `priceAsc`, `priceDesc`. Khi giá trị của tiêu chí chính bằng nhau, `secondary` có thể là `none` (mặc định), `areaAsc`, `areaDesc`, `bedroomsAsc` hoặc `bedroomsDesc`; ví dụ `order=priceAsc&secondary=areaDesc` ưu tiên giá thấp trước và diện tích lớn hơn khi cùng giá. Từ khóa tối đa 160 ký tự và khu vực tối đa 120 ký tự; khoảng trắng đầu và cuối được bỏ khi tìm. Thứ tự có thêm ID để phân trang ổn định khi các giá trị bằng nhau. Chỉ các tin đang hiển thị được trả về.

Kết quả bao gồm `content`, `pageNumber`, `pageSize`, `totalElements`, `totalPages`, `first`, `last`. Nếu tham số sai, API trả HTTP 400 và JSON có `status`, `message`, `timestamp`, `fieldErrors`. Ví dụ `maxRent=abc` tạo lỗi kiểu dữ liệu trong `fieldErrors.maxRent`.

Việc phân trang phản ánh dữ liệu tại thời điểm truy vấn. Nếu tin được thêm hoặc ẩn giữa các lần tải trang, kết quả các trang có thể thay đổi.

## Chủ nhà quản lý tin qua API

Các thao tác ghi dùng phiên đăng nhập Spring Security hiện có, vai trò LANDLORD và CSRF token. Trước tiên đăng nhập trên website với tài khoản chủ nhà. Cùng phiên đó, gửi `GET /api/v1/csrf` để nhận JSON `headerName` và `token` không được lưu cache; đặt token vào header có tên được trả về. Nếu đăng xuất hoặc phiên thay đổi, lấy token mới. Không đưa cookie hay token thật vào Git.

Trong môi trường thử, sau khi đăng nhập ở cùng trình duyệt, ví dụ dưới đây có thể chạy trong console của chính trang localhost:

```javascript
const csrf = await fetch('/api/v1/csrf').then(r => r.json());
const response = await fetch('/api/v1/listings', {
  method: 'POST',
  headers: {'Content-Type': 'application/json', [csrf.headerName]: csrf.token},
  body: JSON.stringify({title:'Căn hộ gần trường', district:'Thủ Đức', address:'Đường A',
    monthlyRent:4000000, bedrooms:1, area:25, description:'Phòng sáng', amenityIds:[]})
});
console.log(response.status, await response.json());
```

`POST /api/v1/listings` tạo tin và trả 201 cùng `Location` và JSON chứa `id`. `PUT /api/v1/listings/{id}` thay toàn bộ các trường bằng cùng cấu trúc JSON, trả 204. `DELETE /api/v1/listings/{id}` lưu trữ mềm và trả 204; các yêu cầu đang chờ được xử lý theo quy tắc của ứng dụng. Lấy danh sách ID tiện nghi trước bằng `GET /api/v1/amenities`. Người dùng chỉ được sửa hoặc lưu trữ tin do mình sở hữu.

JSON sai hoặc dữ liệu không hợp lệ trả 400; chủ nhà khác hoặc vai trò không được phép trả 403; tin không tồn tại trả 404; sửa tin đã lưu trữ trả 409. Khi yêu cầu chưa đăng nhập có token hợp lệ, API trả 401. Thiếu hoặc sai CSRF token trả 403, kể cả khi chưa đăng nhập, do kiểm tra CSRF diễn ra trước xác thực. Phiên bị vô hiệu sau khi tài khoản đổi quyền hoặc mật khẩu có thể được chuyển tới trang đăng nhập; cần đăng nhập lại. Các thông báo bảo mật 401/403 của bộ lọc hiện bằng tiếng Anh; các lỗi nghiệp vụ có thể bằng tiếng Việt.
