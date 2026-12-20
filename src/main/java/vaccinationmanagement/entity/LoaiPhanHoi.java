package vaccinationmanagement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "loai_phan_hoi")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoaiPhanHoi extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_loai_phan_hoi")
    private Long maLoaiPhanHoi;

    @Column(name = "ten_phan_hoi", nullable = false, length = 100)
    private String tenPhanHoi;

    @Column(name = "thoi_gian_xoa")
    private LocalDateTime thoiGianXoa;

    public boolean daXoa() {
        return thoiGianXoa != null;
    }
}
