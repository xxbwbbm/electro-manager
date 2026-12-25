# Quy ước đóng góp

## Nhánh (branch)

| Nhánh | Mục đích |
|---|---|
| `main` | Bản ổn định để nộp hoặc demo. Chỉ merge vào từ `develop` |
| `develop` | Nhánh tích hợp chung của nhóm |
| `feature/<tên-ngắn>` | Chức năng mới, ví dụ `feature/admin-voucher-panel` |
| `fix/<tên-ngắn>` | Sửa lỗi |
| `refactor/<tên-ngắn>` | Tái cấu trúc, không đổi hành vi |

Luồng làm việc: tạo nhánh từ `develop`, mở Pull Request vào `develop`, nhờ ít nhất 1 người review rồi mới merge.

## Commit message

Theo [Conventional Commits](https://www.conventionalcommits.org/), viết bằng tiếng Anh, thể mệnh lệnh:

```
<type>(<phạm vi>): <mô tả ngắn>

feat(customer): add warranty lookup by serial
fix(auth): reject locked accounts on login
refactor(dao): close JDBC resources with try-with-resources
docs: update setup guide
```

Các `type` thường dùng: `feat`, `fix`, `refactor`, `style`, `docs`, `build`, `chore`, `test`.

Không dùng các message chung chung như `update`, `update develop`, `ud`.

## Code

- Encoding UTF-8, thụt lề 4 dấu cách (đã cấu hình sẵn trong `.editorconfig`).
- **Không hard-code** mật khẩu, URL CSDL hay tài khoản email. Mọi cấu hình đi qua `ConfigHelper`.
- SQL luôn dùng `PreparedStatement` với tham số `?`, không nối chuỗi đầu vào của người dùng.
- Mở kết nối bằng try-with-resources. Thao tác ghi nhiều bảng phải đặt trong transaction và rollback khi lỗi.
- Màu sắc và font lấy từ `Common.AppTheme`. Không tự đặt `new Color(...)` hay tên font mới, và không tự vẽ nút (`paintComponent`): `View.Common.UiKit` đã tự định dạng nút, bảng và khung theo design system.
- Không commit `target/`, `*.class`, cấu hình IDE cá nhân hoặc `config/application.properties`.

## File `.form` (NetBeans GUI Builder)

- Phần code nằm giữa `//GEN-BEGIN` và `//GEN-END` được NetBeans **tự sinh lại**. Sửa giao diện qua trình thiết kế, đừng sửa tay phần này.
- Muốn tuỳ biến thêm thì viết trong constructor, **sau** lời gọi `initComponents()`. Các màn hình xác thực dùng cách này với `View.Common.AuthLayout`.
- Luôn commit `.java` và `.form` cùng nhau.

## Thay đổi CSDL

Mọi thay đổi schema, trigger hay procedure đều phải được lưu thành file `.sql` trong thư mục `database/` và commit cùng code sử dụng nó. Xem [database/README.md](database/README.md).
