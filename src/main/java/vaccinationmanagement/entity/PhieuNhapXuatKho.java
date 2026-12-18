package vaccinationmanagement.entity;

import jakarta.persistence.*;
import lombok.*;

import vaccinationmanagement.entity.enumeration.LoaiPhieu;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "phieu_nhap_xuat_kho")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhieuNhapXuatKho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_phieu_kho")
    private Long maPhieuKho;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ma_lo_kho", nullable = false)
    private KhoVacXin loKho;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_nhan_vien")
    private NhanVien nhanVien;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai_phieu", nullable = false, length = 10)
    private LoaiPhieu loaiPhieu;

    @Column(name = "ngay_thuc_hien")
    private LocalDateTime ngayThucHien;

    @Column(name = "so_luong", nullable = false)
    private Integer soLuong;

    @Column(name = "don_gia_nhap", precision = 18, scale = 2)
    private BigDecimal donGiaNhap;

    @Column(name = "ma_yeu_cau", unique = true, length = 64)
    private String maYeuCau;

    @Column(name = "ma_bam_yeu_cau", length = 64)
    private String maBamYeuCau;
}
