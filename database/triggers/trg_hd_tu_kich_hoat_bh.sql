-- =====================================================================
-- Trigger : TRG_HD_TU_KICH_HOAT_BH
-- Mô tả  : Tự động kích hoạt BAO_HANH cho từng serial khi HOA_DON chuyển sang "Hoàn thành"/"Đã thanh toán".
-- Chạy   : SQL*Plus / SQL Developer (kết thúc bằng dấu '/')
-- =====================================================================
CREATE OR REPLACE TRIGGER TRG_HD_TU_KICH_HOAT_BH
AFTER UPDATE OF TRANG_THAI ON HOA_DON
FOR EACH ROW
WHEN (
    (NEW.TRANG_THAI = N'Hoàn thành' OR NEW.TRANG_THAI = N'Đã thanh toán')
    AND OLD.TRANG_THAI NOT IN (N'Hoàn thành', N'Đã thanh toán')
)
DECLARE
    v_count NUMBER;
BEGIN
    FOR rec IN (
        SELECT CTHD.SERIAL_NUMBER, SP.THOI_GIAN_BH
        FROM CHI_TIET_HOA_DON CTHD
        JOIN SAN_PHAM SP ON CTHD.MA_SP = SP.MA_SP
        WHERE CTHD.MA_HD = :NEW.MA_HD
          AND CTHD.SERIAL_NUMBER IS NOT NULL
          AND SP.THOI_GIAN_BH > 0
    ) LOOP
        SELECT COUNT(*) INTO v_count FROM BAO_HANH WHERE SERIAL_NUMBER = rec.SERIAL_NUMBER;
        IF v_count = 0 THEN
            INSERT INTO BAO_HANH (SERIAL_NUMBER, MA_HD, NGAY_BAT_DAU, NGAY_KET_THUC, TRANG_THAI, GHI_CHU)
            VALUES (
                rec.SERIAL_NUMBER, 
                :NEW.MA_HD, 
                SYSDATE, 
                ADD_MONTHS(SYSDATE, rec.THOI_GIAN_BH), 
                N'Hiệu lực', 
                N'Kích hoạt tự động khi hóa đơn ' || :NEW.MA_HD || N' chuyển sang ' || :NEW.TRANG_THAI
            );
        END IF;
    END LOOP;
EXCEPTION
    WHEN OTHERS THEN
        SP_GHI_LOG_LOI('TRG_HD_TU_KICH_HOAT_BH', SQLCODE, SQLERRM);
END;
/
