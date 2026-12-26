package vaccinationmanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.NhanVien;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface NhanVienRepository extends JpaRepository<NhanVien, Long> {

    String SEARCH_FILTER = """
            where nv.thoiGianXoa is null
              and (:tenVaiTro is null or v.tenVaiTro = :tenVaiTro)
              and (:trangThai is null or t.trangThai = :trangThai)
              and (:keyword is null
                   or lower(nv.hoTen) like :keyword
                   or nv.cmnd like :keyword
                   or lower(t.tenDangNhap) like :keyword
                   or lower(t.email) like :keyword)
            """;

    Optional<NhanVien> findByTaiKhoan_MaTaiKhoan(Long maTaiKhoan);

    List<NhanVien> findByTaiKhoan_MaTaiKhoanIn(Collection<Long> maTaiKhoans);

    boolean existsByCmnd(String cmnd);

    boolean existsByCmndAndMaNhanVienNot(String cmnd, Long maNhanVien);

    @Query("""
            select nv from NhanVien nv join fetch nv.taiKhoan t join fetch t.vaiTro
            where nv.maNhanVien = :maNhanVien and nv.thoiGianXoa is null
            """)
    Optional<NhanVien> findActiveEmployeeById(@Param("maNhanVien") Long maNhanVien);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select nv from NhanVien nv where nv.maNhanVien = :maNhanVien and nv.thoiGianXoa is null")
    Optional<NhanVien> findActiveEmployeeByIdForUpdate(@Param("maNhanVien") Long maNhanVien);

    @Query(value = "select nv from NhanVien nv join fetch nv.taiKhoan t join fetch t.vaiTro v " + SEARCH_FILTER,
            countQuery = "select count(nv) from NhanVien nv join nv.taiKhoan t join t.vaiTro v " + SEARCH_FILTER)
    Page<NhanVien> searchEmployees(@Param("keyword") String keyword,
                                   @Param("tenVaiTro") String tenVaiTro,
                                   @Param("trangThai") TrangThaiTaiKhoan trangThai,
                                   Pageable pageable);

    @Query("select count(nv) from NhanVien nv where nv.thoiGianXoa is null")
    long countActiveEmployees();

    @Query("""
            select nv from NhanVien nv join nv.taiKhoan t join t.vaiTro v
            where nv.thoiGianXoa is null and t.thoiGianXoa is null
              and v.tenVaiTro = :tenVaiTro and t.trangThai = :trangThai
            order by nv.hoTen
            """)
    List<NhanVien> findActiveEmployeesByRole(@Param("tenVaiTro") String tenVaiTro,
                                             @Param("trangThai") TrangThaiTaiKhoan trangThai);
}
