package vaccinationmanagement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "vac_xin")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VacXin extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_vac_xin")
    private Long maVacXin;

    @Column(name = "ten_vac_xin", nullable = false, length = 200)
    private String tenVacXin;

    @Column(name = "loai_vac_xin", length = 100)
    private String loaiVacXin;

    @Column(name = "phong_tri_benh", length = 255)
    private String phongTriBenh;

    @Column(name = "so_giay_phep", length = 50)
    private String soGiayPhep;

    @Column(name = "nuoc_san_xuat", length = 100)
    private String nuocSanXuat;

    @Column(name = "ham_luong", length = 100)
    private String hamLuong;

    @Column(name = "dieu_kien_bao_quan", length = 255)
    private String dieuKienBaoQuan;

    @Column(name = "do_tuoi_tiem_chung", length = 100)
    private String doTuoiTiemChung;

    @Column(name = "gia_ban", precision = 18, scale = 2)
    private BigDecimal giaBan;

    @Column(name = "don_vi_tinh", length = 20)
    private String donViTinh;

    @Column(name = "thoi_gian_xoa")
    private LocalDateTime thoiGianXoa;

    public boolean daXoa() {
        return thoiGianXoa != null;
    }
}
