package vaccinationmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.ThongTinDichBenh;

@Repository
public interface ThongTinDichBenhRepository extends JpaRepository<ThongTinDichBenh, Long> {
}
