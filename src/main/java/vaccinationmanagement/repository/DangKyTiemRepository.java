package vaccinationmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.DangKyTiem;

@Repository
public interface DangKyTiemRepository extends JpaRepository<DangKyTiem, Long> {
}
