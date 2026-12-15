package vaccinationmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.VacXin;

@Repository
public interface VacXinRepository extends JpaRepository<VacXin, Long> {
}
