package vaccinationmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.HoSoBenhAn;

@Repository
public interface HoSoBenhAnRepository extends JpaRepository<HoSoBenhAn, Long> {
}
