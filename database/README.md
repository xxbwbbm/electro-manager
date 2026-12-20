# Cơ sở dữ liệu

Ứng dụng dùng **Oracle Database** (đã thử với XE 21c). Thông tin kết nối khai báo trong `config/application.properties`.

## Cấu trúc thư mục

```
database/
├── schema.sql        # (cần bổ sung) script tạo bảng, ràng buộc, sequence
├── seed.sql          # (cần bổ sung) dữ liệu mẫu: chi nhánh, tài khoản admin, sản phẩm...
└── triggers/         # trigger PL/SQL đang dùng
    ├── trg_ctpn_capnhat_kho_tructiep.sql   # cập nhật TON_KHO theo chi tiết phiếu nhập
    ├── trg_hd_tu_kich_hoat_bh.sql          # tự kích hoạt bảo hành khi hoá đơn hoàn tất
    └── trg_km_trang_thai.sql               # tự cập nhật trạng thái khuyến mãi
```

> Trước đây `.gitignore` chặn mọi file `*.sql`, nên script tạo schema chưa từng có trên repo. Nhóm hãy export schema hiện tại (SQL Developer → *Tools → Database Export*) rồi lưu thành `schema.sql` và `seed.sql`.

## Chạy script

Dùng SQL*Plus hoặc SQL Developer (mỗi khối PL/SQL kết thúc bằng dòng `/`), hoặc dùng công cụ có sẵn trong dự án:

```bash
mvn -q compile exec:java -Dexec.mainClass=Tools.SqlScriptRunner \
    -Dexec.args="database/triggers/trg_ctpn_capnhat_kho_tructiep.sql database/triggers/trg_km_trang_thai.sql"
```

Kiểm tra xem schema đã đủ bảng chưa:

```bash
mvn -q compile exec:java -Dexec.mainClass=Tools.DbHealthCheck
```

## Các bảng ứng dụng sử dụng

| Nhóm | Bảng |
|---|---|
| Tài khoản & phân quyền | `TAI_KHOAN`, `ACCOUNT_TOKEN`, `ROLE_GROUP`, `VAI_TRO`, `CHUC_NANG`, `ACCOUNT_ASSIGN_ROLE`, `ACCOUNT_ASSIGN_ROLEGROUP`, `ROLE_GROUP_ASSIGN_ROLE` |
| Đối tác & tổ chức | `KHACH_HANG`, `NHAN_VIEN`, `CHI_NHANH`, `NHA_CUNG_CAP` |
| Sản phẩm & kho | `LOAI_SAN_PHAM`, `SAN_PHAM`, `BIEN_THE_SAN_PHAM`, `KHO_SERIAL`, `TON_KHO`, `PHIEU_NHAP`, `CHI_TIET_PHIEU_NHAP` |
| Bán hàng | `HOA_DON`, `CHI_TIET_HOA_DON`, `BAO_HANH` |
| Dịch vụ & sửa chữa | `DICH_VU`, `PHIEU_DICH_VU`, `CHI_TIET_SU_DUNG_DICH_VU`, `PHIEU_SUA_CHUA`, `CHI_TIET_SU_DUNG_LINH_KIEN` |
| Khuyến mãi | `LOAI_KHUYEN_MAI`, `KHUYEN_MAI`, `VI_KHUYENMAI` |
| Nhân sự | `CA_LAM_VIEC`, `LICH_LAM_VIEC`, `CHAM_CONG`, `NGAY_NGHI_CUA_HANG` |

Giá trị trạng thái quan trọng:

- `TAI_KHOAN.TRANG_THAI`: `Hoạt động` / `Bị khóa` (tài khoản bị khoá không đăng nhập được).
- `ACCOUNT_TOKEN.TRANG_THAI`: `Y` (còn hiệu lực) / `N` (đã thu hồi).
