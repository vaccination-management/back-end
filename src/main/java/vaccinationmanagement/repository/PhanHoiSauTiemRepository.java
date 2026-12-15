package vaccinationmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.PhanHoiSauTiem;

@Repository
public interface PhanHoiSauTiemRepository extends JpaRepository<PhanHoiSauTiem, Long> {
}
