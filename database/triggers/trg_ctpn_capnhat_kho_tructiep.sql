-- =====================================================================
-- Trigger : TRG_CTPN_CAPNHAT_KHO_TRUCTIEP
-- Mô tả  : Tự động cộng/trừ TON_KHO khi thêm/sửa/xoá CHI_TIET_PHIEU_NHAP của phiếu nhập đã hoàn tất (TRANG_THAI = 1).
-- Chạy   : SQL*Plus / SQL Developer (kết thúc bằng dấu '/')
-- =====================================================================
CREATE OR REPLACE TRIGGER TRG_CTPN_CAPNHAT_KHO_TRUCTIEP
AFTER INSERT OR UPDATE OR DELETE ON CHI_TIET_PHIEU_NHAP
FOR EACH ROW
DECLARE
    v_trang_thai NUMBER;
    v_ma_cn NUMBER;
BEGIN
    IF INSERTING THEN
        SELECT TRANG_THAI, MA_CN INTO v_trang_thai, v_ma_cn FROM PHIEU_NHAP WHERE MA_PN = :NEW.MA_PN;
        IF v_trang_thai = 1 THEN
            MERGE INTO TON_KHO tk
            USING DUAL ON (tk.MA_BIENTHE = :NEW.MA_BIENTHE AND tk.MA_CN = v_ma_cn)
            WHEN MATCHED THEN
                UPDATE SET SO_LUONG_TON = SO_LUONG_TON + :NEW.SO_LUONG
            WHEN NOT MATCHED THEN
                INSERT (MA_BIENTHE, MA_CN, SO_LUONG_TON) VALUES (:NEW.MA_BIENTHE, v_ma_cn, :NEW.SO_LUONG);
        END IF;
    ELSIF UPDATING THEN
        SELECT TRANG_THAI, MA_CN INTO v_trang_thai, v_ma_cn FROM PHIEU_NHAP WHERE MA_PN = :NEW.MA_PN;
        IF v_trang_thai = 1 THEN
            -- Cong new va tru old trong 1 UPDATE de tranh vi pham constraint
            MERGE INTO TON_KHO tk
            USING DUAL ON (tk.MA_BIENTHE = :OLD.MA_BIENTHE AND tk.MA_CN = v_ma_cn)
            WHEN MATCHED THEN
                UPDATE SET SO_LUONG_TON = GREATEST(SO_LUONG_TON - :OLD.SO_LUONG + :NEW.SO_LUONG, 0)
            WHEN NOT MATCHED THEN
                INSERT (MA_BIENTHE, MA_CN, SO_LUONG_TON) VALUES (:NEW.MA_BIENTHE, v_ma_cn, :NEW.SO_LUONG);
        END IF;
    END IF;
    IF DELETING THEN
        SELECT TRANG_THAI, MA_CN INTO v_trang_thai, v_ma_cn FROM PHIEU_NHAP WHERE MA_PN = :OLD.MA_PN;
        IF v_trang_thai = 1 THEN
            MERGE INTO TON_KHO tk
            USING DUAL ON (tk.MA_BIENTHE = :OLD.MA_BIENTHE AND tk.MA_CN = v_ma_cn)
            WHEN MATCHED THEN UPDATE SET SO_LUONG_TON = GREATEST(SO_LUONG_TON - :OLD.SO_LUONG, 0);
        END IF;
    END IF;
END;
/
