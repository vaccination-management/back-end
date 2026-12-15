package vaccinationmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.GiaoDichKhachHang;

@Repository
public interface GiaoDichKhachHangRepository extends JpaRepository<GiaoDichKhachHang, Long> {
}
