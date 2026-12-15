package vaccinationmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.PhieuNhapXuatKho;

@Repository
public interface PhieuNhapXuatKhoRepository extends JpaRepository<PhieuNhapXuatKho, Long> {
}
