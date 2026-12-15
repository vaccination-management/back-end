package vaccinationmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.LichTiemChung;

@Repository
public interface LichTiemChungRepository extends JpaRepository<LichTiemChung, Long> {
}
