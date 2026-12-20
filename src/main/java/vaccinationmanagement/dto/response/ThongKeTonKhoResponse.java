package vaccinationmanagement.dto.response;

import vaccinationmanagement.entity.enumeration.TinhTrangVacXin;

import java.time.LocalDate;
import java.util.List;

public record ThongKeTonKhoResponse(
        LocalDate tuNgay,
        LocalDate denNgay,
        long tongTonKhaDung,
        long tongTonHetHan,
        long tongNhap,
        long tongXuat,
        long soVacXinHetHang,
        int nguongSapHet,
        long soLoSapHetHang,
        int soNgaySapHetHan,
        long soLoSapHetHan,
        List<TonKhoVacXin> vacXin
) {

    public record TonKhoVacXin(
            Long maVacXin,
            String tenVacXin,
            String donViTinh,
            long tonKhaDung,
            long tonHetHan,
            long soLoKhaDung,
            LocalDate hanSuDungGanNhat,
            TinhTrangVacXin tinhTrang,
            long soLuongNhap,
            long soLuongXuat
    ) {
    }
}
