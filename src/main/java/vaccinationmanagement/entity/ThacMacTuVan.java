package vaccinationmanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDateTime;

@Entity
@Table(name = "thac_mac_tu_van")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ThacMacTuVan extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_cau_hoi")
    private Long maCauHoi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_nguoi_dung")
    private NguoiDung nguoiDung;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_nhan_vien")
    private NhanVien nhanVien;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "noi_dung_cau_hoi", length = 2000)
    private String noiDungCauHoi;

    @Column(name = "noi_dung_tra_loi", length = 2000)
    private String noiDungTraLoi;

    @Column(name = "ngay_tao")
    private LocalDateTime ngayTao;

    @Column(name = "thoi_gian_tra_loi")
    private LocalDateTime thoiGianTraLoi;

    @ColumnDefault("'false'")
    @Column(name = "la_cau_hoi_thuong_gap", nullable = false)
    private boolean laCauHoiThuongGap;

    @Column(name = "thoi_gian_xoa")
    private LocalDateTime thoiGianXoa;

    public boolean daXoa() {
        return thoiGianXoa != null;
    }
}
