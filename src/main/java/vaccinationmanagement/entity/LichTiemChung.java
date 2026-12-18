package vaccinationmanagement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "lich_tiem_chung")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LichTiemChung extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_lich_tiem")
    private Long maLichTiem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ma_vac_xin", nullable = false)
    private VacXin vacXin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_nhan_vien")
    private NhanVien nhanVien;

    @Column(name = "thoi_gian_tiem")
    private LocalDateTime thoiGianTiem;

    @Column(name = "dia_diem", length = 255)
    private String diaDiem;

    @Column(name = "so_luong_du_kien")
    private Integer soLuongDuKien;

    @Column(name = "do_tuoi_khuyen_nghi", length = 100)
    private String doTuoiKhuyenNghi;

    @Column(name = "ghi_chu", length = 500)
    private String ghiChu;

    @Column(name = "thoi_gian_xoa")
    private LocalDateTime thoiGianXoa;

    public boolean daXoa() {
        return thoiGianXoa != null;
    }
}
