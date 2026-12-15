package vaccinationmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.ThacMacTuVan;

@Repository
public interface ThacMacTuVanRepository extends JpaRepository<ThacMacTuVan, Long> {
}
