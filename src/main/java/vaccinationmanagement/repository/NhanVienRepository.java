package vaccinationmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.NhanVien;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface NhanVienRepository extends JpaRepository<NhanVien, Long> {

    Optional<NhanVien> findByTaiKhoan_MaTaiKhoan(Long maTaiKhoan);

    List<NhanVien> findByTaiKhoan_MaTaiKhoanIn(Collection<Long> maTaiKhoans);

    boolean existsByCmnd(String cmnd);
}
