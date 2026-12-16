package vaccinationmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.NguoiDung;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface NguoiDungRepository extends JpaRepository<NguoiDung, Long> {

    Optional<NguoiDung> findByTaiKhoan_MaTaiKhoan(Long maTaiKhoan);

    List<NguoiDung> findByTaiKhoan_MaTaiKhoanIn(Collection<Long> maTaiKhoans);

    boolean existsBySoDienThoai(String soDienThoai);
}
