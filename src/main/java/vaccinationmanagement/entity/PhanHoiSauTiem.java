package vaccinationmanagement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "phan_hoi_sau_tiem")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhanHoiSauTiem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_phan_hoi")
    private Long maPhanHoi;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ma_nguoi_dung", nullable = false)
    private NguoiDung nguoiDung;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_vac_xin")
    private VacXin vacXin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_chi_tiet")
    private LichSuTiemKeDon lichSuTiem;

    @Column(name = "thoi_gian_tiem")
    private LocalDateTime thoiGianTiem;

    @Column(name = "dia_diem_tiem", length = 255)
    private String diaDiemTiem;

    @Column(name = "nhan_vien_phu_trach", length = 100)
    private String nhanVienPhuTrach;

    @Column(name = "ket_qua_trieu_chung", length = 1000)
    private String ketQuaTrieuChung;

    @Column(name = "ngay_gui")
    private LocalDateTime ngayGui;
}
