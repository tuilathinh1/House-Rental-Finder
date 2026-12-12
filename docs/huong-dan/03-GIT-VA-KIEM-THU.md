# Làm việc chung và kiểm thử

## Cập nhật từ GitHub

Mở PowerShell tại thư mục gốc project:

```powershell
git status
git pull
```

Nếu `git status` cho biết bạn đã sửa file, hãy lưu và commit công việc hoặc trao đổi với bạn cùng nhóm trước khi pull. Không dùng `git reset --hard` để xử lý lỗi pull nếu chưa hiểu vì có thể mất thay đổi.

## Làm một chức năng

```powershell
git switch -c feature/ten-chuc-nang
```

Sửa code, kiểm thử rồi chạy:

```powershell
git status
git add .
git commit -m "feat: mo ta chuc nang"
git push -u origin feature/ten-chuc-nang
```

Tạo Pull Request trên GitHub để bạn cùng nhóm xem trước khi gộp vào `main`. Mỗi người dùng tài khoản GitHub riêng; không đưa mật khẩu thật, `.env`, `node_modules` hoặc `target` lên Git.

## Kiểm thử trước khi chia sẻ

Từ thư mục gốc, chạy kiểm thử Java và JavaScript cũ:

```powershell
cd backend
mvn test
node --test src/test/js/*.test.cjs
```

Trong PowerShell khác, từ thư mục gốc project, kiểm tra build React:

```powershell
cd frontend
npm ci
npm run build
```

Kiểm tra thủ công trên React: đăng nhập từng vai trò, tìm nhà, tạo và duyệt tin, xem ảnh, lưu yêu thích, đặt lịch và đăng xuất. Bộ test Java mặc định dùng H2, vì vậy cần kiểm thử thêm với MySQL thật. Ghi kết quả thực tế vào báo cáo.

Script `scripts/http-smoke.py` là bài kiểm tra cũ cho giao diện Thymeleaf; chưa được xác nhận tương thích với luồng duyệt tin hiện tại. Không chạy nó trên database đang dùng.
