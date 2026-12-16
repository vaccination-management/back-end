package vaccinationmanagement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "kho_vac_xin")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KhoVacXin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_lo_kho")
    private Long maLoKho;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ma_vac_xin", nullable = false)
    private VacXin vacXin;

    @Column(name = "so_lo", nullable = false, length = 50)
    private String soLo;

    @Column(name = "ngay_nhan")
    private LocalDate ngayNhan;

    @Column(name = "han_su_dung")
    private LocalDate hanSuDung;

    @Column(name = "so_luong_ton")
    private Integer soLuongTon;

    @Column(name = "tinh_trang", length = 50)
    private String tinhTrang;
}
