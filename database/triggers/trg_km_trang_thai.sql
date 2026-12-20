-- =====================================================================
-- Trigger : TRG_KM_TRANG_THAI
-- Mô tả  : Tự động cập nhật trạng thái KHUYEN_MAI ("Hết hạn" / "Hết lượt").
-- Chạy   : SQL*Plus / SQL Developer (kết thúc bằng dấu '/')
-- =====================================================================
CREATE OR REPLACE TRIGGER TRG_KM_TRANG_THAI
BEFORE UPDATE ON KHUYEN_MAI
FOR EACH ROW
BEGIN
    IF :NEW.NGAY_KET_THUC < SYSTIMESTAMP THEN
        :NEW.TRANG_THAI := 'Hết hạn';
    ELSIF :NEW.SO_LUONG_CL <= 0 THEN
        :NEW.TRANG_THAI := 'Hết lượt';
    END IF;
END;
/
