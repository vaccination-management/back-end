package vaccinationmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.HoSoBenhAn;

import java.util.Optional;

@Repository
public interface HoSoBenhAnRepository extends JpaRepository<HoSoBenhAn, Long> {

    Optional<HoSoBenhAn> findFirstByNguoiDung_MaNguoiDungOrderByMaHoSoDesc(Long maNguoiDung);
}
