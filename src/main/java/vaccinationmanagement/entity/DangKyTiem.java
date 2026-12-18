package vaccinationmanagement.entity;

import jakarta.persistence.*;
import lombok.*;

import vaccinationmanagement.entity.enumeration.TrangThaiDangKy;

import java.time.LocalDateTime;

@Entity
@Table(name = "dang_ky_tiem")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DangKyTiem extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_dang_ky")
    private Long maDangKy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ma_nguoi_dung", nullable = false)
    private NguoiDung nguoiDung;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_lich_tiem")
    private LichTiemChung lichTiem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ma_vac_xin", nullable = false)
    private VacXin vacXin;

    @Column(name = "ngay_dang_ky")
    private LocalDateTime ngayDangKy;

    @Column(name = "so_luong")
    private Integer soLuong;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", length = 20)
    private TrangThaiDangKy trangThai;
}
