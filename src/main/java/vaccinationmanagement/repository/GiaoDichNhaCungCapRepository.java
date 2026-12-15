package vaccinationmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.GiaoDichNhaCungCap;

@Repository
public interface GiaoDichNhaCungCapRepository extends JpaRepository<GiaoDichNhaCungCap, Long> {
}
