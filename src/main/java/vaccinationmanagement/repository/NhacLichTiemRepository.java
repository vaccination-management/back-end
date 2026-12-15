package vaccinationmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.NhacLichTiem;

@Repository
public interface NhacLichTiemRepository extends JpaRepository<NhacLichTiem, Long> {
}
