package vaccinationmanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import vaccinationmanagement.entity.enumeration.LoaiBanGhi;

import java.time.LocalDateTime;

@Entity
@Table(name = "lich_su_tiem_ke_don")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LichSuTiemKeDon extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_chi_tiet")
    private Long maChiTiet;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ma_ho_so", nullable = false)
    private HoSoBenhAn hoSo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_nhan_vien")
    private NhanVien nhanVien;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_vac_xin")
    private VacXin vacXin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_lo_kho")
    private KhoVacXin loKho;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai_ban_ghi", length = 50)
    private LoaiBanGhi loaiBanGhi;

    @Column(name = "thoi_gian_tiem")
    private LocalDateTime thoiGianTiem;

    @Column(name = "dia_diem", length = 255)
    private String diaDiem;

    @Column(name = "lieu_luong", length = 100)
    private String lieuLuong;

    @Column(name = "phan_ung_sau_tiem", length = 1000)
    private String phanUngSauTiem;

    @Column(name = "thoi_gian_tiem_tiep_theo")
    private LocalDateTime thoiGianTiemTiepTheo;

    @Column(name = "thoi_gian_nhac_tu_dong")
    private LocalDateTime thoiGianNhacTuDong;

    @Column(name = "thoi_gian_xoa")
    private LocalDateTime thoiGianXoa;

    public boolean daXoa() {
        return thoiGianXoa != null;
    }
}
