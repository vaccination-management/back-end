package vaccinationmanagement.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.TaiKhoan;

import java.util.Optional;

@Repository
public interface TaiKhoanRepository extends JpaRepository<TaiKhoan, Long> {

    @EntityGraph(attributePaths = "vaiTro")
    Optional<TaiKhoan> findByTenDangNhap(String tenDangNhap);

    @EntityGraph(attributePaths = "vaiTro")
    Optional<TaiKhoan> findByEmail(String email);

    @EntityGraph(attributePaths = "vaiTro")
    Optional<TaiKhoan> findWithVaiTroByMaTaiKhoan(Long maTaiKhoan);

    boolean existsByTenDangNhap(String tenDangNhap);

    boolean existsByEmail(String email);
}
