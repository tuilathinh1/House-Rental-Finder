# Kết quả kiểm tra project — 12/12/2026

Đây là kết quả tại thời điểm kiểm tra, không thay thế việc kiểm thử lại sau khi sửa code.

## Đã kiểm tra

- Backend: `mvn test` đạt 106/106 kiểm thử; các kiểm thử này dùng H2, không phải MySQL.
- Các script JavaScript của giao diện Thymeleaf cũ: 20/20 kiểm thử đạt.
- React: `npm run build` thành công; `npm audit` không báo lỗ hổng tại thời điểm kiểm tra. Chưa có bộ kiểm thử tự động riêng cho các màn hình React.
- Chạy thử React và Spring Boot với H2 demo: trang React và API phản hồi thành công. API công khai trả 100 tin demo; đã kiểm tra danh sách ảnh của một tin.
- Đăng nhập qua HTTP bằng tài khoản demo người thuê, chủ nhà và quản trị viên: thành công. Người thuê nhận HTTP 403 khi gọi API quản trị.
- Thử lọc dữ liệu demo qua API theo Thành phố Hồ Chí Minh và Phường Gò Vấp: lần lượt có 100 và 20 kết quả. Dịch vụ danh sách tỉnh và gợi ý địa điểm phản hồi khi kiểm tra.
- Cấu trúc frontend/backend, đường dẫn hướng dẫn, lệnh Maven và cấu hình CI đã được rà soát sau khi chuyển thư mục.

## Còn cần thực hiện

1. **MySQL thật:** kiểm tra kết nối bằng tài khoản của nhóm, tạo database riêng và thử các luồng trên dữ liệu MySQL. Không chạy các script thay đổi schema trên database có dữ liệu khi chưa sao lưu và kiểm tra. Chưa xác nhận schema thực tế trùng hoàn toàn `database/schema.sql`.
2. **Địa chỉ:** chức năng đã được chuyển sang lưu tỉnh và phường riêng. Kết quả kiểm tra ở đầu tài liệu này trước thay đổi; cần kiểm thử lại trên MySQL thật và cập nhật tin cũ theo [hướng dẫn chạy](01-CHAY-DU-AN.md).
3. **Kiểm thử giao diện React:** tự thao tác đầy đủ trên trình duyệt và thiết bị có kích thước khác nhau: đăng ký, tìm kiếm, đăng tin, tải ảnh, duyệt tin, yêu thích, lịch xem, đánh giá và phân quyền. Các kiểm thử backend không chứng minh mọi thao tác giao diện đều đúng.
4. **Docker và triển khai:** Docker chưa được thử vì không có Docker trên máy kiểm tra; chưa xác minh URL công khai và HTTPS. Xem [hướng dẫn triển khai](04-TRIEN-KHAI.md).
5. **Tài liệu nộp bài:** cập nhật báo cáo Word, slide, ảnh sơ đồ và OpenAPI theo code React/MySQL và kết quả thực tế; đối chiếu từng yêu cầu trong đề. Không mặc định coi project đã đáp ứng toàn bộ yêu cầu.

Ghi chú: kiểm tra API địa điểm chỉ xác nhận dịch vụ phản hồi tại thời điểm đó; không đảm bảo luôn sẵn sàng hoặc có đầy đủ tên đường.
