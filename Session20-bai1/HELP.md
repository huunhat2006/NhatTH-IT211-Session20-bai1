P1. Phân tích logic
1. Employee Entity

Lưu thông tin nhân sự:

id
username
password
enabled
roles

Một nhân viên có thể sở hữu nhiều quyền nên sử dụng quan hệ ManyToMany với Role.

2. Role Entity

Lưu quyền hệ thống:

ROLE_ADMIN
ROLE_MANAGER
ROLE_EMPLOYEE

Các quyền này sẽ được nhúng vào Access Token.

Khi sinh JWT phải sử dụng Stream API:

employee.getRoles()
.stream()
.map(Role::getRoleName)
.toList();
3. Token Entity

Dùng để quản lý vòng đời JWT.

Các trường:

id
token
tokenType
revoked
expired
employee

Vai trò:

kiểm soát Refresh Token
thu hồi Access Token
audit log
4. Login

Khi đăng nhập thành công:

Hệ thống sinh:

Access Token
Refresh Token

Sau đó lưu vào bảng Token:

revoked = false
expired = false

và trả về cho client.

5. JWT Filter

Mỗi request:

Authorization: Bearer xxx

Filter sẽ:

lấy token
kiểm tra chữ ký
kiểm tra thời gian hết hạn
kiểm tra trong database

Điều kiện hợp lệ:

revoked = false
expired = false

Nếu sai:

401 Unauthorized
6. Refresh Token

Khi Access Token hết hạn:

Client gửi Refresh Token.

Hệ thống kiểm tra:

token tồn tại
chưa revoked
chưa expired

Nếu hợp lệ:

Sinh Access Token moi
7. Logout

Không xóa dữ liệu.

Tìm toàn bộ token của nhân viên:

tokens.stream()

Sau đó cập nhật:

token.setRevoked(true);
token.setExpired(true);

Lưu lại database.

Lần gọi API tiếp theo:

401 Unauthorized
8. Vai trò của cờ revoked

Nếu Access Token bị lộ:

JWT vẫn còn thời gian sống.

Nhờ cờ:

revoked = true

hệ thống vẫn chặn được token ngay lập tức mà không cần đợi JWT hết hạn.