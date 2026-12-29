package vaccinationmanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.GiaoDichKhachHang;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface GiaoDichKhachHangRepository extends JpaRepository<GiaoDichKhachHang, Long> {

    String SEARCH_FILTER = """
            where g.thoiGianXoa is null
              and (:keyword is null
                   or lower(g.maHoaDon) like :keyword
                   or lower(n.hoTen) like :keyword
                   or n.soDienThoai like :keyword)
              and (:maNguoiDung is null or n.maNguoiDung = :maNguoiDung)
              and (:maVacXin is null or v.maVacXin = :maVacXin)
              and (cast(:tuThoiDiem as LocalDateTime) is null or g.ngayGiaoDich >= :tuThoiDiem)
              and (cast(:truocThoiDiem as LocalDateTime) is null or g.ngayGiaoDich < :truocThoiDiem)
            """;

    @Query("""
            select g from GiaoDichKhachHang g
            join fetch g.nguoiDung join fetch g.vacXin left join fetch g.nhanVien
            where g.maGiaoDich = :maGiaoDich and g.thoiGianXoa is null
            """)
    Optional<GiaoDichKhachHang> findActiveCustomerTransactionById(@Param("maGiaoDich") Long maGiaoDich);

    @Query("""
            select count(g) > 0 from GiaoDichKhachHang g
            where lower(g.maHoaDon) = lower(:maHoaDon) and g.thoiGianXoa is null
            """)
    boolean existsActiveTransactionWithInvoice(@Param("maHoaDon") String maHoaDon);

    @Query("""
            select count(g) > 0 from GiaoDichKhachHang g
            where lower(g.maHoaDon) = lower(:maHoaDon)
              and g.maGiaoDich <> :maGiaoDich and g.thoiGianXoa is null
            """)
    boolean existsOtherActiveTransactionWithInvoice(@Param("maHoaDon") String maHoaDon,
                                                    @Param("maGiaoDich") Long maGiaoDich);

    @Query(value = """
            select g from GiaoDichKhachHang g
            join fetch g.nguoiDung n join fetch g.vacXin v left join fetch g.nhanVien
            """ + SEARCH_FILTER,
            countQuery = "select count(g) from GiaoDichKhachHang g join g.nguoiDung n join g.vacXin v "
                    + SEARCH_FILTER)
    Page<GiaoDichKhachHang> searchCustomerTransactions(@Param("keyword") String keyword,
                                                       @Param("maNguoiDung") Long maNguoiDung,
                                                       @Param("maVacXin") Long maVacXin,
                                                       @Param("tuThoiDiem") LocalDateTime tuThoiDiem,
                                                       @Param("truocThoiDiem") LocalDateTime truocThoiDiem,
                                                       Pageable pageable);

    interface DailyRevenue {
        Integer getNam();

        Integer getThang();

        Integer getNgay();

        BigDecimal getTongTien();

        Long getSoGiaoDich();
    }

    interface VaccineRevenue {
        Long getMaVacXin();

        String getTenVacXin();

        Long getSoLuong();

        BigDecimal getTongTien();
    }

    @Query("""
            select coalesce(sum(g.gia), 0) from GiaoDichKhachHang g
            where g.thoiGianXoa is null and g.ngayGiaoDich >= :tuThoiDiem and g.ngayGiaoDich < :truocThoiDiem
            """)
    BigDecimal sumCustomerRevenueBetween(@Param("tuThoiDiem") LocalDateTime tuThoiDiem,
                                         @Param("truocThoiDiem") LocalDateTime truocThoiDiem);

    @Query("""
            select year(g.ngayGiaoDich) as nam, month(g.ngayGiaoDich) as thang, day(g.ngayGiaoDich) as ngay,
                   coalesce(sum(g.gia), 0) as tongTien, count(g) as soGiaoDich
            from GiaoDichKhachHang g
            where g.thoiGianXoa is null and g.ngayGiaoDich >= :tuThoiDiem and g.ngayGiaoDich < :truocThoiDiem
            group by year(g.ngayGiaoDich), month(g.ngayGiaoDich), day(g.ngayGiaoDich)
            """)
    List<DailyRevenue> sumCustomerRevenueByDay(@Param("tuThoiDiem") LocalDateTime tuThoiDiem,
                                               @Param("truocThoiDiem") LocalDateTime truocThoiDiem);

    @Query("""
            select v.maVacXin as maVacXin, v.tenVacXin as tenVacXin,
                   coalesce(sum(g.soLuong), 0) as soLuong, coalesce(sum(g.gia), 0) as tongTien
            from GiaoDichKhachHang g join g.vacXin v
            where g.thoiGianXoa is null and g.ngayGiaoDich >= :tuThoiDiem and g.ngayGiaoDich < :truocThoiDiem
            group by v.maVacXin, v.tenVacXin
            order by coalesce(sum(g.gia), 0) desc
            """)
    List<VaccineRevenue> sumCustomerRevenueByVaccine(@Param("tuThoiDiem") LocalDateTime tuThoiDiem,
                                                     @Param("truocThoiDiem") LocalDateTime truocThoiDiem);
}
