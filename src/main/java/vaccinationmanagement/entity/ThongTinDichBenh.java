package vaccinationmanagement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "thong_tin_dich_benh")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ThongTinDichBenh extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_dich_benh")
    private Long maDichBenh;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_vac_xin_phong")
    private VacXin vacXinPhong;

    @Column(name = "thoi_diem_khao_sat")
    private LocalDate thoiDiemKhaoSat;

    @Column(name = "dia_chi", length = 255)
    private String diaChi;

    @Column(name = "loai_benh_dich", length = 200)
    private String loaiBenhDich;

    @Column(name = "so_nguoi_bi_nhiem")
    private Integer soNguoiBiNhiem;

    @Column(name = "duong_lay_nhiem", length = 255)
    private String duongLayNhiem;

    @Column(name = "tac_hai_suc_khoe", length = 1000)
    private String tacHaiSucKhoe;

    @Column(name = "ghi_chu", length = 1000)
    private String ghiChu;

    @Column(name = "thoi_gian_xoa")
    private LocalDateTime thoiGianXoa;

    public boolean daXoa() {
        return thoiGianXoa != null;
    }
}
