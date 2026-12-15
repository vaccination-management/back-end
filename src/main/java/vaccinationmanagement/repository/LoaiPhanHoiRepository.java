package vaccinationmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.LoaiPhanHoi;

@Repository
public interface LoaiPhanHoiRepository extends JpaRepository<LoaiPhanHoi, Long> {
}
