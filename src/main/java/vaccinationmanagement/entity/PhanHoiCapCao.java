package vaccinationmanagement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "phan_hoi_cap_cao")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhanHoiCapCao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_phan_hoi_cap_cao")
    private Long maPhanHoiCapCao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ma_nguoi_dung", nullable = false)
    private NguoiDung nguoiDung;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ma_loai_phan_hoi", nullable = false)
    private LoaiPhanHoi loaiPhanHoi;

    @Column(name = "noi_dung", length = 2000)
    private String noiDung;

    @Column(name = "ngay_gui")
    private LocalDateTime ngayGui;
}
