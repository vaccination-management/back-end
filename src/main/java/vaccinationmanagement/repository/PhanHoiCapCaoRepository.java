package vaccinationmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.PhanHoiCapCao;

@Repository
public interface PhanHoiCapCaoRepository extends JpaRepository<PhanHoiCapCao, Long> {
}
