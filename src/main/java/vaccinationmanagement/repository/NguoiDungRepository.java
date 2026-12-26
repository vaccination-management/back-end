package vaccinationmanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.NguoiDung;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface NguoiDungRepository extends JpaRepository<NguoiDung, Long> {

    String SEARCH_FILTER = """
            where n.thoiGianXoa is null
              and (:keyword is null
                   or lower(n.hoTen) like :keyword
                   or n.soDienThoai like :keyword
                   or lower(t.email) like :keyword
                   or lower(t.tenDangNhap) like :keyword)
            """;

    Optional<NguoiDung> findByTaiKhoan_MaTaiKhoan(Long maTaiKhoan);

    List<NguoiDung> findByTaiKhoan_MaTaiKhoanIn(Collection<Long> maTaiKhoans);

    @Query("""
            select n from NguoiDung n left join fetch n.taiKhoan
            where n.maNguoiDung = :maNguoiDung and n.thoiGianXoa is null
            """)
    Optional<NguoiDung> findActiveCustomerById(@Param("maNguoiDung") Long maNguoiDung);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select n from NguoiDung n where n.maNguoiDung = :maNguoiDung")
    Optional<NguoiDung> findCustomerByIdForUpdate(@Param("maNguoiDung") Long maNguoiDung);

    @Query("""
            select n from NguoiDung n join fetch n.taiKhoan t
            where t.maTaiKhoan = :maTaiKhoan and n.thoiGianXoa is null
            """)
    Optional<NguoiDung> findActiveCustomerByAccountId(@Param("maTaiKhoan") Long maTaiKhoan);

    @Query("""
            select count(n) > 0 from NguoiDung n
            where n.soDienThoai = :soDienThoai and n.thoiGianXoa is null
            """)
    boolean existsActiveCustomerWithPhone(@Param("soDienThoai") String soDienThoai);

    @Query("""
            select count(n) > 0 from NguoiDung n
            where n.soDienThoai = :soDienThoai and n.maNguoiDung <> :maNguoiDung and n.thoiGianXoa is null
            """)
    boolean existsOtherActiveCustomerWithPhone(@Param("soDienThoai") String soDienThoai,
                                               @Param("maNguoiDung") Long maNguoiDung);

    @Query(value = "select n from NguoiDung n left join fetch n.taiKhoan t " + SEARCH_FILTER,
            countQuery = "select count(n) from NguoiDung n left join n.taiKhoan t " + SEARCH_FILTER)
    Page<NguoiDung> searchCustomers(@Param("keyword") String keyword, Pageable pageable);

    @Query("select n from NguoiDung n left join fetch n.taiKhoan where n.thoiGianXoa is null order by n.hoTen")
    List<NguoiDung> findActiveCustomers();

    @Query("select count(n) from NguoiDung n where n.thoiGianXoa is null")
    long countActiveCustomers();
}
