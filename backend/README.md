# Backend Spring Boot

Backend cung cấp API, xử lý nghiệp vụ, phân quyền và kết nối MySQL. Xem [hướng dẫn chạy project](../docs/huong-dan/01-CHAY-DU-AN.md) trước khi bắt đầu.

Trong thư mục `backend`, chạy `mvn test` để kiểm tra Java. Bộ kiểm thử sử dụng H2 riêng; kiểm tra thêm MySQL thật trước khi triển khai.

`src/main/java/com/university/houserental/` gồm `controller`, `service`, `repository`, `entity`, `dto`, `config` và `exception`. `src/main/resources/` chứa cấu hình và giao diện Thymeleaf cũ; `src/test/` chứa kiểm thử. `pom.xml` khai báo thư viện Maven.
