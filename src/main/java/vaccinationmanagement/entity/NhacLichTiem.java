package vaccinationmanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

import vaccinationmanagement.entity.enumeration.TrangThaiGui;

import java.time.LocalDateTime;

@Entity
@Table(name = "nhac_lich_tiem")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NhacLichTiem extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_nhac_lich")
    private Long maNhacLich;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ma_nguoi_dung", nullable = false)
    private NguoiDung nguoiDung;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_nhan_vien")
    private NhanVien nhanVien;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "thoi_gian_gui")
    private LocalDateTime thoiGianGui;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai_gui", length = 20)
    private TrangThaiGui trangThaiGui;

    @ColumnDefault("'false'")
    @Column(name = "tu_dong", nullable = false)
    private boolean tuDong;

    @Column(name = "ghi_chu", length = 1000)
    private String ghiChu;

    @Column(name = "thoi_gian_da_gui")
    private LocalDateTime thoiGianDaGui;

    @Column(name = "loi_gui", length = 500)
    private String loiGui;

    @Column(name = "thoi_gian_xoa")
    private LocalDateTime thoiGianXoa;

    public boolean daXoa() {
        return thoiGianXoa != null;
    }
}
