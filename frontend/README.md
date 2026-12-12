# Frontend React

Giao diện React + Vite cho House Rental Finder. Hướng dẫn chuẩn bị MySQL và chạy backend nằm ở [README chính](../README.md).

Sau khi backend chạy tại `http://localhost:8080`, mở PowerShell trong `frontend`:

```powershell
npm ci
npm run dev
```

Mở địa chỉ Vite in ra, thường là `http://localhost:5173`. Dùng `npm run build` để kiểm tra bản build; `dist/` là thư mục sinh ra và không đưa lên Git.

`src/pages/` chia màn hình theo khu vực: `Public.jsx` cho tìm nhà và đăng nhập, `Landlord.jsx` cho tin của chủ nhà, `Tenant.jsx` cho lịch và yêu thích, `Admin.jsx` cho quản trị, `Account.jsx` cho hồ sơ và thông báo. `src/main.jsx` điều hướng; `src/shared.jsx` chứa các thành phần dùng chung; `src/api.js` thực hiện yêu cầu HTTP và CSRF; `src/style.css` chứa giao diện. `vite.config.js` chuyển yêu cầu `/api`, `/login`, `/logout` và ảnh tới backend. Khi triển khai, `nginx.conf` thực hiện việc này trong Docker; cấu hình triển khai cần được kiểm tra trên môi trường thật.
