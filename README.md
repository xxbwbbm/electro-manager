# Electro Manager

**Hệ thống quản lý cửa hàng thiết bị điện tử & linh kiện**: ứng dụng desktop Java Swing kết nối Oracle Database. Ứng dụng phục vụ hai nhóm người dùng:

- **Nhân viên / quản trị**: bán hàng tại quầy, quản lý sản phẩm theo biến thể và serial, nhập kho, tồn kho theo chi nhánh, khuyến mãi, bảo hành, dịch vụ sửa chữa, nhân viên, chấm công và xem dashboard doanh thu.
- **Khách hàng**: xem sản phẩm, đặt hàng qua giỏ hàng, đổi và dùng voucher, xem lịch sử mua hàng và tra cứu bảo hành.

> Đồ án môn học, ngành Hệ thống thông tin, Trường Đại học Công nghệ Thông tin (UIT), ĐHQG-HCM.

| Đăng nhập | Đăng ký |
|---|---|
| ![Đăng nhập](docs/screenshots/sign-in.png) | ![Đăng ký](docs/screenshots/register.png) |

![Trang chủ khách hàng](docs/screenshots/customer-home.png)

---

## Mục lục

1. [Công nghệ](#công-nghệ)
2. [Chạy nhanh](#chạy-nhanh)
3. [Cấu hình](#cấu-hình)
4. [Cấu trúc dự án](#cấu-trúc-dự-án)
5. [Kiến trúc & luồng xử lý](#kiến-trúc--luồng-xử-lý)
6. [Chức năng](#chức-năng)
7. [Giao diện (design system)](#giao-diện-design-system)
8. [Công cụ cho lập trình viên](#công-cụ-cho-lập-trình-viên)
9. [Quy ước làm việc nhóm](#quy-ước-làm-việc-nhóm)

---

## Công nghệ

| Thành phần | Công nghệ |
|---|---|
| Ngôn ngữ | Java 21 |
| Giao diện | Swing + [FlatLaf](https://www.formdev.com/flatlaf/) 3.4 + font Roboto (đóng gói kèm) |
| Biểu đồ | JFreeChart 1.5 |
| CSDL | Oracle Database (JDBC `ojdbc8`), trigger PL/SQL |
| Bảo mật | BCrypt (jBCrypt) để băm mật khẩu, phiên đăng nhập bằng token |
| Email OTP | JavaMail qua Gmail SMTP |
| Build | Apache Maven (đóng gói fat-jar bằng `maven-shade-plugin`) |
| IDE | NetBeans (các màn hình `.form`), IntelliJ hoặc VS Code đều dùng được |

## Chạy nhanh

**Yêu cầu:** JDK 21+, Maven 3.8+, và một Oracle Database (XE 21c trở lên) đã có schema của dự án.

```bash
# 1. Lấy mã nguồn
git clone https://github.com/xxbwbbm/electronic-products-and-components-management-system.git
cd electronic-products-and-components-management-system

# 2. Tạo file cấu hình từ file mẫu rồi điền thông tin DB và SMTP
cp config/application.properties.example config/application.properties

# 3. Kiểm tra kết nối CSDL (liệt kê bảng nào còn thiếu)
mvn -q compile exec:java -Dexec.mainClass=Tools.DbHealthCheck

# 4. Chạy ứng dụng
mvn -q compile exec:java
```

Đóng gói thành một file `.jar` chạy độc lập:

```bash
mvn clean package
java -jar target/electronics-store-management-1.0.0-all.jar
```

Khi chạy bằng `.jar`, đặt thư mục `config/` (chứa `application.properties`) cùng cấp với nơi chạy lệnh.

**Trong NetBeans:** *File → Open Project* rồi chọn thư mục gốc (có `pom.xml`), sau đó bấm *Run*. Main class là `App.Launcher`.

## Cấu hình

Toàn bộ cấu hình nằm trong `config/application.properties`. File này **đã được gitignore**, tuyệt đối không commit. Xem đầy đủ các khoá trong [`config/application.properties.example`](config/application.properties.example).

| Khoá | Ý nghĩa |
|---|---|
| `db.url`, `db.username`, `db.password` | Kết nối Oracle, ví dụ `jdbc:oracle:thin:@//localhost:1521/XEPDB1` |
| `mail.smtp.user`, `mail.smtp.password` | Gmail và [App Password](https://myaccount.google.com/apppasswords) dùng để gửi OTP |
| `otp.ttl.minutes`, `otp.max.attempts` | Thời hạn của OTP (mặc định 5 phút) và số lần được nhập sai (mặc định 5) |
| `store.online.branchId`, `store.online.employeeId` | Chi nhánh và nhân viên được gán cho đơn hàng online |
| `permission.empty.fullAccess` | Quyền của nhân viên chưa được gán vai trò: `true` là toàn quyền, `false` là không có quyền |

Thứ tự ưu tiên khi đọc cấu hình, nguồn sau ghi đè nguồn trước:

1. `classpath:application.properties`
2. `./application.properties`
3. `./config/application.properties`, hoặc đường dẫn truyền qua `-Dapp.config=...`
4. Biến môi trường, đặt tên bằng cách viết hoa và đổi dấu chấm thành gạch dưới: `DB_URL`, `DB_PASSWORD`, `MAIL_SMTP_PASSWORD`...

## Cấu trúc dự án

```
.
├── pom.xml
├── config/
│   └── application.properties.example   # file cấu hình mẫu
├── database/
│   ├── README.md                         # danh sách bảng, cách chạy script
│   └── triggers/                         # trigger PL/SQL (*.sql)
├── docs/
│   └── screenshots/
└── src/main/
    ├── java/
    │   ├── App/            # Launcher: điểm khởi động duy nhất
    │   ├── Common/         # AppTheme, ConfigHelper, EmailService, OtpVerifier, HashUtil, TokenManager...
    │   ├── ConnectDB/      # tạo kết nối JDBC
    │   ├── Model/          # POJO: SanPham, BienTheSanPham, KhachHang, CartManager...
    │   ├── Controller/     # nghiệp vụ & DAO (truy vấn SQL)
    │   │   ├── SignIn/ CreateAccount/ ForgottedPassword/   # xác thực
    │   │   ├── Admin/      # hoá đơn, nhập kho, tồn kho, khuyến mãi, bảo hành, chấm công, phân quyền...
    │   │   └── Customers/  # đặt hàng, voucher, lịch sử mua, bảo hành
    │   ├── View/           # giao diện Swing (.java + .form của NetBeans)
    │   │   ├── Common/     # AuthLayout: khung dùng chung cho các màn hình xác thực
    │   │   ├── SignIn/ CreateAccount/ ForgottedPassword/
    │   │   ├── Admin/      # cửa sổ quản trị và các panel chức năng
    │   │   └── Customers/  # cửa sổ khách hàng và các panel chức năng
    │   └── Tools/          # công cụ dòng lệnh: DbHealthCheck, SqlScriptRunner, ConcurrencyDemo
    └── resources/
        ├── themes/FlatLightLaf.properties   # cấu hình giao diện toàn cục
        ├── Default/  (Icon, Product, Theme)
        └── Login/
```

## Kiến trúc & luồng xử lý

Ứng dụng theo mô hình **MVC phân lớp**: `View` (Swing) gọi `Controller` (nghiệp vụ & DAO), `Controller` gọi `ConnectDB` để làm việc với Oracle. `Model` là các đối tượng dữ liệu được truyền qua lại giữa các lớp.

```
App.Launcher
   │  AppTheme.setup()            → nạp giao diện, font
   │  AuthProcess.validateToken() → token còn hạn?
   ├── ADMIN    → View.Admin.Main      (menu lọc theo PermissionService)
   └── CUSTOMER / khách vãng lai → View.Customers.Main
                     │ chức năng cần đăng nhập
                     ▼
               View.SignIn.SignInView ──► LoginProcess (BCrypt, kiểm tra tài khoản bị khoá)
                     │                        └─► AuthProcess.generateAndSaveToken()
                     ├── Đăng ký:   CreateUserView → OTP email → GetRequestAccount → CreateAccountView
                     └── Quên MK:   ForgottedPasswordView → OTP email → GetRequestAccount → ResetPasswordView
```

**Phiên đăng nhập.** Khi đăng nhập thành công, ứng dụng sinh một token UUID, lưu vào bảng `ACCOUNT_TOKEN` (hạn 7 ngày) và lưu một bản cục bộ bằng Java Preferences. Lần mở ứng dụng sau sẽ tự đăng nhập nếu token còn hạn. Đăng xuất hoặc đổi mật khẩu sẽ thu hồi token.

**Phân quyền.** `PermissionService` tổng hợp quyền Xem/Thêm/Sửa/Xoá của tài khoản theo hai nguồn: nhóm quyền (`ROLE_GROUP`) và quyền gán trực tiếp (`ACCOUNT_ASSIGN_ROLE`). Cơ chế là **fail-closed**: nếu không có token hoặc gặp lỗi CSDL thì không cấp quyền nào.

**Giao dịch & đồng thời.** Các thao tác ghi nhiều bảng (đặt hàng, lập hoá đơn, nhập kho) chạy trong transaction có rollback. Những chỗ có tranh chấp (tồn kho, voucher, cập nhật đơn) dùng `SELECT ... FOR UPDATE` hoặc `MERGE`. Có thể xem minh hoạ bằng `Tools.ConcurrencyDemo`.

**Trigger CSDL** (thư mục `database/triggers`): tự cộng/trừ tồn kho theo chi tiết phiếu nhập, tự kích hoạt bảo hành khi hoá đơn hoàn tất, tự cập nhật trạng thái khuyến mãi.

## Chức năng

**Quản trị / nhân viên**

| Menu | Mô tả |
|---|---|
| Tổng quan | Dashboard doanh thu và lợi nhuận theo năm/tháng, sản phẩm bán chạy, thống kê đơn hàng |
| Mua hàng | Lập hoá đơn tại quầy: tìm khách theo SĐT, chọn serial, áp voucher, chọn dịch vụ |
| Quản lý SP | Danh mục, sản phẩm, biến thể, serial, tồn kho theo chi nhánh |
| Dịch vụ | Quản lý dịch vụ và phiếu sửa chữa |
| Đơn hàng | Theo dõi và cập nhật trạng thái đơn |
| Khách hàng / Nhân viên | Hồ sơ, tài khoản, khoá/mở khoá, gán nhóm quyền |
| Tồn kho CN | Tồn kho theo chi nhánh |
| Khuyến mãi | Chương trình khuyến mãi và voucher |
| Nhập kho | Phiếu nhập từ nhà cung cấp |
| Chấm công | Lịch làm việc, ca, chấm công, ngày nghỉ |
| Bảo hành | Tra cứu và xử lý bảo hành theo serial |

**Khách hàng:** trang chủ (banner, gợi ý, bán chạy), danh mục, chi tiết sản phẩm, giỏ hàng và thanh toán, lịch sử mua hàng, khuyến mãi và ví voucher, tra cứu bảo hành, hồ sơ cá nhân.

## Giao diện (design system)

Toàn bộ token giao diện nằm ở [`Common/AppTheme.java`](src/main/java/Common/AppTheme.java) và [`themes/FlatLightLaf.properties`](src/main/resources/themes/FlatLightLaf.properties).

- **Ý tưởng:** lấy cảm hứng từ bo mạch in (PCB) của chính mặt hàng mà cửa hàng bán. Khung điều hướng dùng nền "board" màu chàm đậm. Đường mạch màu đồng là điểm nhấn duy nhất, chỉ xuất hiện ở màn hình đăng nhập. Vùng làm việc dùng tông slate trung tính để dữ liệu nổi bật.
- **Màu:** `#4F46E5` (chính), `#1E1B4B` (board), `#0F172A` (chữ), `#64748B` (chữ phụ), `#E2E8F0` (đường kẻ), `#C08A4F` (đồng). Màu đỏ `#DC2626` chỉ dùng cho thao tác xoá.
- **Chữ:** Roboto cho toàn bộ ứng dụng, thang cỡ 12 / 14 / 16 / 22 / 30.
- **Nút:** chỉ có 3 vai trò: chính, phụ, nguy hiểm (`AppTheme.primary/secondary/danger`, `UIUtils.styleButton`).

Khi tạo màn hình mới:

```java
JButton save = new JButton("Lưu");
AppTheme.primary(save);
title.setFont(AppTheme.font(Font.BOLD, AppTheme.SIZE_TITLE));
panel.setBackground(AppTheme.SURFACE);
```

## Công cụ cho lập trình viên

| Lệnh | Tác dụng |
|---|---|
| `mvn -q compile exec:java -Dexec.mainClass=Tools.DbHealthCheck` | Kiểm tra kết nối và danh sách bảng |
| `mvn -q compile exec:java -Dexec.mainClass=Tools.SqlScriptRunner -Dexec.args="database/triggers/trg_km_trang_thai.sql"` | Chạy file SQL/PLSQL lên CSDL |
| `mvn -q compile exec:java -Dexec.mainClass=Tools.ConcurrencyDemo` | Demo kiểm soát truy xuất đồng thời (tạo rồi tự dọn dữ liệu test) |

## Quy ước làm việc nhóm

Xem [CONTRIBUTING.md](CONTRIBUTING.md): cách đặt tên nhánh, format commit message, và lưu ý khi sửa các file `.form`.

## Thành viên

| Họ tên | MSSV |
|---|---|
| Huỳnh Châu Anh Khoa | 24520814 |
| _(bổ sung)_ | |
