package vaccinationmanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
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
            where :keyword is null
               or lower(n.hoTen) like :keyword
               or n.soDienThoai like :keyword
               or lower(t.email) like :keyword
               or lower(t.tenDangNhap) like :keyword
            """;

    Optional<NguoiDung> findByTaiKhoan_MaTaiKhoan(Long maTaiKhoan);

    @EntityGraph(attributePaths = "taiKhoan")
    Optional<NguoiDung> findWithTaiKhoanByTaiKhoan_MaTaiKhoan(Long maTaiKhoan);

    @EntityGraph(attributePaths = "taiKhoan")
    Optional<NguoiDung> findWithTaiKhoanByMaNguoiDung(Long maNguoiDung);

    List<NguoiDung> findByTaiKhoan_MaTaiKhoanIn(Collection<Long> maTaiKhoans);

    boolean existsBySoDienThoai(String soDienThoai);

    boolean existsBySoDienThoaiAndMaNguoiDungNot(String soDienThoai, Long maNguoiDung);

    @Query(value = "select n from NguoiDung n left join fetch n.taiKhoan t " + SEARCH_FILTER,
            countQuery = "select count(n) from NguoiDung n left join n.taiKhoan t " + SEARCH_FILTER)
    Page<NguoiDung> searchCustomers(@Param("keyword") String keyword, Pageable pageable);

    @Query("""
            select count(n) from NguoiDung n
            where n.maNguoiDung = :maNguoiDung
              and (exists (select 1 from DangKyTiem x where x.nguoiDung = n)
                   or exists (select 1 from HoSoBenhAn x where x.nguoiDung = n)
                   or exists (select 1 from GiaoDichKhachHang x where x.nguoiDung = n)
                   or exists (select 1 from NhacLichTiem x where x.nguoiDung = n)
                   or exists (select 1 from PhanHoiSauTiem x where x.nguoiDung = n)
                   or exists (select 1 from PhanHoiCapCao x where x.nguoiDung = n)
                   or exists (select 1 from ThacMacTuVan x where x.nguoiDung = n))
            """)
    long countCustomersWithRelatedRecords(@Param("maNguoiDung") Long maNguoiDung);

    default boolean hasRelatedRecords(Long maNguoiDung) {
        return countCustomersWithRelatedRecords(maNguoiDung) > 0;
    }
}
