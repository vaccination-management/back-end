package vaccinationmanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.GiaoDichNhaCungCap;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface GiaoDichNhaCungCapRepository extends JpaRepository<GiaoDichNhaCungCap, Long> {

    String SEARCH_FILTER = """
            where g.thoiGianXoa is null
              and (:keyword is null or lower(g.maHoaDon) like :keyword)
              and (:maNhaCungCap is null or n.maNhaCungCap = :maNhaCungCap)
              and (:maVacXin is null or v.maVacXin = :maVacXin)
              and (cast(:tuThoiDiem as LocalDateTime) is null or g.ngayGiaoDich >= :tuThoiDiem)
              and (cast(:truocThoiDiem as LocalDateTime) is null or g.ngayGiaoDich < :truocThoiDiem)
            """;

    @Query("""
            select g from GiaoDichNhaCungCap g
            join fetch g.nhaCungCap join fetch g.vacXin left join fetch g.nhanVien
            where g.maGiaoDich = :maGiaoDich and g.thoiGianXoa is null
            """)
    Optional<GiaoDichNhaCungCap> findActiveSupplierTransactionById(@Param("maGiaoDich") Long maGiaoDich);

    @Query("""
            select count(g) > 0 from GiaoDichNhaCungCap g
            where lower(g.maHoaDon) = lower(:maHoaDon) and g.thoiGianXoa is null
            """)
    boolean existsActiveTransactionWithInvoice(@Param("maHoaDon") String maHoaDon);

    @Query("""
            select count(g) > 0 from GiaoDichNhaCungCap g
            where lower(g.maHoaDon) = lower(:maHoaDon)
              and g.maGiaoDich <> :maGiaoDich and g.thoiGianXoa is null
            """)
    boolean existsOtherActiveTransactionWithInvoice(@Param("maHoaDon") String maHoaDon,
                                                    @Param("maGiaoDich") Long maGiaoDich);

    @Query(value = """
            select g from GiaoDichNhaCungCap g
            join fetch g.nhaCungCap n join fetch g.vacXin v left join fetch g.nhanVien
            """ + SEARCH_FILTER,
            countQuery = "select count(g) from GiaoDichNhaCungCap g join g.nhaCungCap n join g.vacXin v "
                    + SEARCH_FILTER)
    Page<GiaoDichNhaCungCap> searchSupplierTransactions(@Param("keyword") String keyword,
                                                        @Param("maNhaCungCap") Long maNhaCungCap,
                                                        @Param("maVacXin") Long maVacXin,
                                                        @Param("tuThoiDiem") LocalDateTime tuThoiDiem,
                                                        @Param("truocThoiDiem") LocalDateTime truocThoiDiem,
                                                        Pageable pageable);

    interface DailyCost {
        Integer getNam();

        Integer getThang();

        Integer getNgay();

        BigDecimal getTongTien();
    }

    @Query("""
            select year(g.ngayGiaoDich) as nam, month(g.ngayGiaoDich) as thang, day(g.ngayGiaoDich) as ngay,
                   coalesce(sum(g.gia), 0) as tongTien
            from GiaoDichNhaCungCap g
            where g.thoiGianXoa is null and g.ngayGiaoDich >= :tuThoiDiem and g.ngayGiaoDich < :truocThoiDiem
            group by year(g.ngayGiaoDich), month(g.ngayGiaoDich), day(g.ngayGiaoDich)
            """)
    List<DailyCost> sumSupplierCostByDay(@Param("tuThoiDiem") LocalDateTime tuThoiDiem,
                                         @Param("truocThoiDiem") LocalDateTime truocThoiDiem);
}
