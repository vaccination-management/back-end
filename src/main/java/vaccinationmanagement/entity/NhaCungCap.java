package vaccinationmanagement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "nha_cung_cap")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NhaCungCap extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_nha_cung_cap")
    private Long maNhaCungCap;

    @Column(name = "ten_nha_cung_cap", nullable = false, length = 200)
    private String tenNhaCungCap;

    @Column(name = "so_dien_thoai", length = 15)
    private String soDienThoai;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "dia_chi", length = 255)
    private String diaChi;

    @Column(name = "thoi_gian_xoa")
    private LocalDateTime thoiGianXoa;

    public boolean daXoa() {
        return thoiGianXoa != null;
    }
}
