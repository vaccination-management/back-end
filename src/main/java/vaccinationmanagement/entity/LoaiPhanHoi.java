package vaccinationmanagement.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "loai_phan_hoi")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoaiPhanHoi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_loai_phan_hoi")
    private Long maLoaiPhanHoi;

    @Column(name = "ten_phan_hoi", nullable = false, length = 100)
    private String tenPhanHoi;
}
