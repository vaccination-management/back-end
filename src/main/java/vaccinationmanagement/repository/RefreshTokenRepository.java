package vaccinationmanagement.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.RefreshToken;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    @EntityGraph(attributePaths = {"taiKhoan", "taiKhoan.vaiTro"})
    Optional<RefreshToken> findByTokenHash(String tokenHash);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update RefreshToken r set r.daThuHoi = true
            where r.taiKhoan.maTaiKhoan = :maTaiKhoan and r.daThuHoi = false
            """)
    int revokeAllByMaTaiKhoan(@Param("maTaiKhoan") Long maTaiKhoan);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from RefreshToken r where r.taiKhoan.maTaiKhoan = :maTaiKhoan")
    int deleteAllByMaTaiKhoan(@Param("maTaiKhoan") Long maTaiKhoan);
}
