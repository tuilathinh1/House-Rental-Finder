# Sơ đồ và thiết kế hiện tại

Các sơ đồ dưới đây mô tả phiên bản mã nguồn hiện tại. GitHub hỗ trợ hiển thị khối Mermaid trong Markdown; nhóm có thể sửa trực tiếp nội dung sơ đồ khi thay đổi hệ thống. Tên thành viên, nơi triển khai và số liệu thực tế cần được nhóm bổ sung sau.

Để chèn vào báo cáo hoặc slide, dùng [sơ đồ kiến trúc](diagrams/Kien-truc-he-thong.png), [luồng lịch xem](diagrams/Luong-lich-xem.png) và [sơ đồ quan hệ](../database/ERD-quan-he-hien-tai.png). Các khối Mermaid bên dưới là nguồn văn bản có thể chỉnh sửa; khi thay đổi mã, cần cập nhật cả nguồn và ảnh tương ứng.

## Kiến trúc ứng dụng

```mermaid
flowchart LR
    U["Người dùng<br/>Khách · Người thuê · Chủ nhà · Quản trị"]
    B["Trình duyệt<br/>HTML · CSS · JavaScript"]
    S["Spring Security<br/>Phiên đăng nhập · phân quyền · CSRF"]
    C["Controllers và view<br/>Web MVC · Thymeleaf · API JSON"]
    V["Services<br/>Quy tắc nghiệp vụ · giao dịch"]
    R["Repositories<br/>Spring Data JPA"]
    D[("Cơ sở dữ liệu<br/>H2 chạy thử · MySQL profile")]
    U --> B --> S --> C --> V --> R --> D
    D --> R --> V --> C --> B
```

Thymeleaf được xử lý ở máy chủ, trình duyệt nhận HTML. API JSON công khai gồm tìm kiếm `GET /api/v1/listings`, xem chi tiết `GET /api/v1/listings/{id}` và danh sách `GET /api/v1/amenities`; chủ nhà cũng có thể tạo, sửa và lưu trữ tin qua API đã xác thực. H2 mặc định chạy trong bộ nhớ và không giữ dữ liệu sau khi tắt. Profile MySQL dành cho cơ sở dữ liệu lưu trữ lâu dài.

## Sơ đồ thực thể và quan hệ

Ký hiệu `||--o{` nghĩa là một bản ghi phía trái có thể liên quan đến không hoặc nhiều bản ghi phía phải. `PK` là khóa chính, `FK` là khóa ngoại, `UK` là thành phần của khóa duy nhất. Các tên cột phản ánh [schema.sql](../database/schema.sql).

```mermaid
erDiagram
    accounts ||--o{ listings : "chủ đăng"
    accounts ||--o{ viewing_requests : "người thuê gửi"
    listings ||--o{ viewing_requests : "nhận yêu cầu"
    accounts ||--o{ favorites : "lưu"
    listings ||--o{ favorites : "được lưu"
    accounts ||--o{ reviews : "viết"
    listings ||--o{ reviews : "được đánh giá"
    accounts ||--o{ notifications : "nhận"
    listings ||--o{ listing_photos : "có ảnh"
    listings ||--o{ listing_amenities : "có"
    amenities ||--o{ listing_amenities : "áp dụng cho"

    accounts {
        bigint id PK
        varchar email UK
        boolean enabled
        varchar name
        varchar password_hash
        varchar phone
        varchar role
        bigint security_version
    }
    listings {
        bigint id PK
        bigint owner_id FK
        varchar title
        varchar district
        varchar address
        decimal monthly_rent
        int bedrooms
        int area
        varchar status
        varchar description
        datetime created_at
    }
    viewing_requests {
        bigint id PK
        bigint listing_id FK
        bigint tenant_id FK
        datetime requested_at
        datetime created_at
        varchar status
        varchar message
    }
    amenities {
        bigint id PK
        varchar name UK
    }
    listing_amenities {
        bigint listing_id PK,FK
        bigint amenity_id PK,FK
    }
    listing_photos {
        bigint id PK
        bigint listing_id FK
        varchar content_type
        datetime created_at
        mediumblob data
    }
    favorites {
        bigint id PK
        bigint account_id FK,UK
        bigint listing_id FK,UK
        datetime created_at
    }
    reviews {
        bigint id PK
        bigint author_id FK,UK
        bigint listing_id FK,UK
        int rating
        int cleanliness
        int accuracy
        varchar comment
        datetime created_at
    }
    notifications {
        bigint id PK
        bigint recipient_id FK
        datetime created_at
        varchar message
        boolean read_flag
    }
    audit_events {
        bigint id PK
        varchar action
        varchar actor
        datetime created_at
        bigint resource_id
        varchar resource_type
    }
```

`audit_events` được thể hiện riêng vì `actor` là email lưu tại thời điểm thực hiện và cặp `resource_type`, `resource_id` chỉ đối tượng theo kiểu tổng quát. Schema hiện tại không khai báo khóa ngoại cho các cột này. `favorites` có khóa duy nhất trên cặp `(account_id, listing_id)` và cũng là quan hệ nhiều-nhiều giữa tài khoản và tin có thêm thời điểm lưu. `listing_amenities` có khóa chính ghép, nối tin và tiện nghi theo quan hệ nhiều-nhiều. Với `reviews`, cặp `(author_id, listing_id)` là duy nhất, không phải từng cột riêng lẻ.

## Luồng xác nhận lịch xem

```mermaid
sequenceDiagram
    actor T as Người thuê
    participant C as ViewingController
    participant S as ViewingService
    participant DB as Cơ sở dữ liệu
    actor O as Chủ nhà
    T->>C: Gửi thời gian xem
    C->>S: request(listingId, email, time, message)
    S->>DB: Khóa chủ nhà, khóa tin và kiểm tra lịch đã xác nhận
    S->>DB: Lưu yêu cầu PENDING và thông báo
    O->>C: Xác nhận yêu cầu
    C->>S: respond(id, email, CONFIRMED)
    S->>DB: Khóa chủ nhà, tin rồi yêu cầu
    S->>DB: Kiểm tra lại lịch trùng bằng locking read
    alt Không trùng và còn hợp lệ
        S->>DB: Đổi thành CONFIRMED, ghi audit và thông báo
    else Có lịch xác nhận cách dưới một giờ
        S-->>C: Từ chối xác nhận, trả lỗi
    end
```

Khóa tài khoản chủ nhà giúp tuần tự hóa các quyết định lịch trên mọi tin của cùng người. Khoảng cách tối thiểu một giờ được kiểm tra theo chủ nhà. Lưu trữ mềm tin sẽ hủy các yêu cầu đang chờ, còn lịch đã xác nhận được giữ lại để theo dõi. Các kiểm thử hiện có không chứng minh hệ thống không thể gặp deadlock trong mọi tình huống.

## Phụ thuộc hàm và giới hạn phân tích chuẩn hóa

Theo khóa và ràng buộc hiện có, một số phụ thuộc hàm chính là:

| Quan hệ | Phụ thuộc |
| --- | --- |
| accounts | `id → email, name, password_hash, phone, role, enabled, security_version`; `email → id` |
| listings | `id → owner_id, title, district, address, monthly_rent, bedrooms, area, status, description, created_at` |
| viewing_requests | `id → listing_id, tenant_id, requested_at, created_at, status, message` |
| amenities | `id → name`; `name → id` |
| listing_amenities | `(listing_id, amenity_id)` là khóa ghép; không có thuộc tính không khóa |
| favorites | `id → account_id, listing_id, created_at`; `(account_id, listing_id) → id` |
| reviews | `id → author_id, listing_id, rating, cleanliness, accuracy, comment, created_at`; `(author_id, listing_id) → id` |
| listing_photos | `id → listing_id, content_type, created_at, data` |
| notifications | `id → recipient_id, created_at, message, read_flag` |
| audit_events | `id → actor, action, resource_type, resource_id, created_at` |

Mỗi bảng dùng khóa đơn trừ bảng nối, nên không có phụ thuộc một phần của thuộc tính không khóa vào một phần khóa ghép. Các thông tin tiện nghi và tài khoản được tách thành bảng riêng thay vì lặp lại toàn bộ trong tin. Cần nhóm rà soát các phụ thuộc nghiệp vụ có thể có trong dữ liệu thực tế trước khi khẳng định 3NF đầy đủ: ví dụ địa chỉ đang lưu dưới dạng chuỗi và `district` được lưu riêng, còn `audit_events.actor` là thông tin lịch sử cố ý lưu dạng văn bản.

## Chỉ mục và tính toàn vẹn

Schema MySQL có khóa chính, khóa ngoại và khóa duy nhất theo sơ đồ. Các cột khóa ngoại được MySQL đánh chỉ mục trực tiếp hoặc được bao phủ bởi tiền tố của khóa ghép. Ngoài ra có chỉ mục `(recipient_id, created_at)` cho thông báo, `(status, requested_at)` hỗ trợ tìm lịch quá hạn và chỉ mục riêng cho `audit_events.actor`, `audit_events.created_at`. Việc tìm kiếm văn bản dùng `LIKE` có ký tự `%` ở đầu nên các chỉ mục B-tree thông thường không bảo đảm tăng tốc tìm chứa chuỗi; cần đo với `EXPLAIN` trên dữ liệu thật trước khi đề xuất chỉ mục bổ sung.

Trong schema hiện tại, khóa ngoại không khai báo `ON DELETE CASCADE`. Ứng dụng ưu tiên lưu trữ mềm đối với tin, giữ lịch sử liên quan và chủ động hủy yêu cầu đang chờ. Schema mới có `CHECK` cho vai trò tài khoản, giá/số phòng/diện tích/trạng thái tin, trạng thái lịch và điểm đánh giá; các quy tắc liên quan nhiều bảng vẫn cần kiểm tra tại service. Database đã tạo trước đó cần được kiểm tra và áp dụng migration riêng theo README.
