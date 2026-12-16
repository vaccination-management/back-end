package vaccinationmanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.TaiKhoan;
import vaccinationmanagement.entity.enumeration.TrangThaiTaiKhoan;

import java.util.Optional;

@Repository
public interface TaiKhoanRepository extends JpaRepository<TaiKhoan, Long> {

    String SEARCH_FILTER = """
            where (:tenVaiTro is null or v.tenVaiTro = :tenVaiTro)
              and (:trangThai is null or t.trangThai = :trangThai)
              and (:keyword is null
                   or lower(t.tenDangNhap) like :keyword
                   or lower(t.email) like :keyword
                   or exists (select 1 from NguoiDung n where n.taiKhoan = t
                              and (lower(n.hoTen) like :keyword or n.soDienThoai like :keyword))
                   or exists (select 1 from NhanVien nv where nv.taiKhoan = t
                              and lower(nv.hoTen) like :keyword))
            """;

    @EntityGraph(attributePaths = "vaiTro")
    Optional<TaiKhoan> findByTenDangNhap(String tenDangNhap);

    @EntityGraph(attributePaths = "vaiTro")
    Optional<TaiKhoan> findByEmail(String email);

    @EntityGraph(attributePaths = "vaiTro")
    Optional<TaiKhoan> findWithVaiTroByMaTaiKhoan(Long maTaiKhoan);

    boolean existsByTenDangNhap(String tenDangNhap);

    boolean existsByEmail(String email);

    boolean existsByVaiTro_MaVaiTro(Long maVaiTro);

    @Query(value = "select t from TaiKhoan t join fetch t.vaiTro v " + SEARCH_FILTER,
            countQuery = "select count(t) from TaiKhoan t join t.vaiTro v " + SEARCH_FILTER)
    Page<TaiKhoan> searchAccounts(@Param("keyword") String keyword,
                                  @Param("tenVaiTro") String tenVaiTro,
                                  @Param("trangThai") TrangThaiTaiKhoan trangThai,
                                  Pageable pageable);
}
