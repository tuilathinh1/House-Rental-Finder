# Sơ đồ và thiết kế hiện tại

Các sơ đồ Mermaid mô tả cấu trúc hiện tại ở mức tổng quan. GitHub hỗ trợ hiển thị và chỉnh sửa Mermaid; nhóm cần đối chiếu schema và mã trước khi nộp. Tên thành viên, nơi triển khai và số liệu thực tế cần được nhóm bổ sung sau.

Sơ đồ chi tiết có thể chỉnh sửa bằng [diagrams.net](diagrams/ERD-chi-tiet.drawio), kèm ba hình: [tin và tiện nghi](diagrams/ERD-01-tin-va-tien-nghi.png), [yêu thích và đánh giá](diagrams/ERD-02-yeu-thich-va-danh-gia.png), [lịch và thông báo](diagrams/ERD-03-lich-va-thong-bao.png). Các hình cũ được giữ để tham khảo.

## Kiến trúc ứng dụng

[Hình kiến trúc React, Spring Boot và MySQL](diagrams/Kien-truc-React-Spring-MySQL.png) được dùng trong báo cáo Word.

```mermaid
flowchart LR
    U["Người dùng<br/>Khách · Người thuê · Chủ nhà · Quản trị"]
    B["Trình duyệt<br/>React · HTML · CSS"]
    S["Spring Security<br/>Phiên đăng nhập · phân quyền · CSRF"]
    C["Controllers<br/>API JSON · Web MVC cũ"]
    V["Services<br/>Quy tắc nghiệp vụ · giao dịch"]
    R["Repositories<br/>Spring Data JPA"]
    D[("Cơ sở dữ liệu<br/>MySQL · H2 kiểm thử")]
    U --> B --> S --> C --> V --> R --> D
    D --> R --> V --> C --> B
```

React gọi API JSON của Spring Boot; khi phát triển, Vite chuyển các yêu cầu API đến backend cùng phiên đăng nhập. MySQL là cấu hình mặc định; H2 được dùng riêng cho kiểm thử hoặc chạy thử. Giao diện Thymeleaf cũ vẫn được giữ để đối chiếu. Xem [API](API.md) và [hướng dẫn chạy](huong-dan/01-CHAY-DU-AN.md).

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
        varchar province
        varchar ward
        varchar address
        decimal monthly_rent
        int bedrooms
        int area
        varchar category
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
| listings | `id → owner_id, title, district, province, ward, address, monthly_rent, bedrooms, area, category, status, description, created_at` |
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
