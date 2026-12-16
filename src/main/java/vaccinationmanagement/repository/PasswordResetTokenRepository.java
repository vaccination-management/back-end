package vaccinationmanagement.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.PasswordResetToken;

import java.util.Optional;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    @EntityGraph(attributePaths = {"taiKhoan", "taiKhoan.vaiTro"})
    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update PasswordResetToken t set t.daSuDung = true
            where t.taiKhoan.maTaiKhoan = :maTaiKhoan and t.daSuDung = false
            """)
    int invalidateAllByMaTaiKhoan(@Param("maTaiKhoan") Long maTaiKhoan);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from PasswordResetToken t where t.taiKhoan.maTaiKhoan = :maTaiKhoan")
    int deleteAllByMaTaiKhoan(@Param("maTaiKhoan") Long maTaiKhoan);
}
