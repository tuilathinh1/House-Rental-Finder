# API tìm tin nhà

API JSON công khai có `GET /api/v1/listings` tìm tin, `GET /api/v1/listings/{id}` xem chi tiết và `GET /api/v1/amenities` lấy danh sách tiện nghi. Chủ nhà đã đăng nhập có thể tạo, sửa và lưu trữ tin qua API. Tài khoản và lịch xem vẫn thao tác qua giao diện web. Tệp [openapi.yaml](openapi.yaml) mô tả hợp đồng để nhập vào công cụ đọc OpenAPI.

Sau khi khởi động ứng dụng, thử từ PowerShell:

```powershell
Invoke-RestMethod 'http://localhost:8080/api/v1/listings?minRent=2000000&maxRent=5000000&minBedrooms=1&minArea=20&order=priceAsc&page=0&size=10'
```

Các điều kiện có thể kết hợp: `keyword`, `district`, `minRent`, `maxRent`, `minBedrooms`, `minArea` và `amenityId`. Giá tính bằng đồng Việt Nam mỗi tháng, diện tích tính bằng m². Lấy `id` và `name` của tiện nghi từ `GET /api/v1/amenities`, sau đó dùng ID làm `amenityId` trong tìm kiếm.

Chi tiết `GET /api/v1/listings/{id}` trả thông tin tin cùng danh sách tên tiện nghi. Tin không tồn tại hoặc đã lưu trữ trả HTTP 404 với cấu trúc lỗi JSON; endpoint không trả thông tin tài khoản chủ nhà. Cả ba endpoint đọc đều không yêu cầu đăng nhập.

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
