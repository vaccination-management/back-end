package vaccinationmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.VaiTro;

import java.util.List;
import java.util.Optional;

@Repository
public interface VaiTroRepository extends JpaRepository<VaiTro, Long> {

    Optional<VaiTro> findByTenVaiTro(String tenVaiTro);

    @Query("select v from VaiTro v where v.thoiGianXoa is null order by v.maVaiTro")
    List<VaiTro> findAllActiveRoles();

    @Query("select v from VaiTro v where v.maVaiTro = :maVaiTro and v.thoiGianXoa is null")
    Optional<VaiTro> findActiveRoleById(@Param("maVaiTro") Long maVaiTro);
}
