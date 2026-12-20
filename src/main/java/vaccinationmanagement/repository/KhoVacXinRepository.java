package vaccinationmanagement.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.KhoVacXin;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface KhoVacXinRepository extends JpaRepository<KhoVacXin, Long> {

    String SEARCH_FILTER = """
            where k.thoiGianXoa is null
              and (:maVacXin is null or v.maVacXin = :maVacXin)
              and (:keyword is null
                   or lower(v.tenVacXin) like :keyword
                   or lower(v.loaiVacXin) like :keyword
                   or lower(v.nuocSanXuat) like :keyword
                   or lower(v.doTuoiTiemChung) like :keyword
                   or lower(k.soLo) like :keyword)
              and (:tinhTrang is null
                   or (:tinhTrang = 'HET_HAN' and k.hanSuDung < :homNay)
                   or (:tinhTrang = 'HET_HANG' and k.soLuongTon = 0
                       and (k.hanSuDung is null or k.hanSuDung >= :homNay))
                   or (:tinhTrang = 'CON_HANG' and k.soLuongTon > 0
                       and (k.hanSuDung is null or k.hanSuDung >= :homNay)))
            """;

    interface VaccineStock {
        Long getMaVacXin();

        Long getSoLuongTon();
    }

    @Query("""
            select k.vacXin.maVacXin as maVacXin, coalesce(sum(k.soLuongTon), 0) as soLuongTon
            from KhoVacXin k
            where k.vacXin.maVacXin in :maVacXins
              and k.thoiGianXoa is null
              and (k.hanSuDung is null or k.hanSuDung >= :homNay)
            group by k.vacXin.maVacXin
            """)
    List<VaccineStock> sumUsableStockByVaccine(@Param("maVacXins") Collection<Long> maVacXins,
                                               @Param("homNay") LocalDate homNay);

    @Query("""
            select k from KhoVacXin k join fetch k.vacXin
            where k.maLoKho = :maLoKho and k.thoiGianXoa is null
            """)
    Optional<KhoVacXin> findActiveLotById(@Param("maLoKho") Long maLoKho);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select k from KhoVacXin k where k.maLoKho = :maLoKho and k.thoiGianXoa is null")
    Optional<KhoVacXin> findActiveLotByIdForUpdate(@Param("maLoKho") Long maLoKho);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select k from KhoVacXin k
            where k.vacXin.maVacXin = :maVacXin and k.soLo = :soLo and k.thoiGianXoa is null
            """)
    Optional<KhoVacXin> findActiveLotForUpdate(@Param("maVacXin") Long maVacXin, @Param("soLo") String soLo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select k from KhoVacXin k
            where k.vacXin.maVacXin = :maVacXin and k.thoiGianXoa is null
              and k.soLuongTon >= :soLuong and k.hanSuDung >= :homNay
            order by k.hanSuDung asc, k.maLoKho asc
            """)
    List<KhoVacXin> findUsableLotsForUpdate(@Param("maVacXin") Long maVacXin, @Param("soLuong") int soLuong,
                                            @Param("homNay") LocalDate homNay, Pageable pageable);

    @Query("""
            select k from KhoVacXin k join fetch k.vacXin
            where k.vacXin.maVacXin = :maVacXin and k.thoiGianXoa is null
              and k.soLuongTon >= :soLuong and k.hanSuDung >= :homNay
            order by k.hanSuDung asc, k.maLoKho asc
            """)
    List<KhoVacXin> findUsableLots(@Param("maVacXin") Long maVacXin, @Param("soLuong") int soLuong,
                                   @Param("homNay") LocalDate homNay);

    @Query("""
            select count(k) > 0 from KhoVacXin k
            where k.vacXin.maVacXin = :maVacXin and k.soLo = :soLo
              and k.maLoKho <> :maLoKho and k.thoiGianXoa is null
            """)
    boolean existsOtherActiveLot(@Param("maVacXin") Long maVacXin, @Param("soLo") String soLo,
                                 @Param("maLoKho") Long maLoKho);

    @Query(value = "select k from KhoVacXin k join fetch k.vacXin v " + SEARCH_FILTER,
            countQuery = "select count(k) from KhoVacXin k join k.vacXin v " + SEARCH_FILTER)
    Page<KhoVacXin> searchInventoryLots(@Param("keyword") String keyword,
                                        @Param("maVacXin") Long maVacXin,
                                        @Param("tinhTrang") String tinhTrang,
                                        @Param("homNay") LocalDate homNay,
                                        Pageable pageable);

    @Query(value = """
            select k from KhoVacXin k join fetch k.vacXin
            where k.thoiGianXoa is null
              and k.soLuongTon > 0 and k.soLuongTon <= :nguong
              and (k.hanSuDung is null or k.hanSuDung >= :homNay)
            """,
            countQuery = """
            select count(k) from KhoVacXin k
            where k.thoiGianXoa is null
              and k.soLuongTon > 0 and k.soLuongTon <= :nguong
              and (k.hanSuDung is null or k.hanSuDung >= :homNay)
            """)
    Page<KhoVacXin> findLowStockLots(@Param("nguong") int nguong, @Param("homNay") LocalDate homNay,
                                     Pageable pageable);

    @Query(value = """
            select k from KhoVacXin k join fetch k.vacXin
            where k.thoiGianXoa is null
              and k.soLuongTon > 0
              and k.hanSuDung between :homNay and :denNgay
            """,
            countQuery = """
            select count(k) from KhoVacXin k
            where k.thoiGianXoa is null
              and k.soLuongTon > 0
              and k.hanSuDung between :homNay and :denNgay
            """)
    Page<KhoVacXin> findExpiringLots(@Param("homNay") LocalDate homNay, @Param("denNgay") LocalDate denNgay,
                                     Pageable pageable);

    interface VaccineStockSummary {
        Long getMaVacXin();

        String getTenVacXin();

        String getDonViTinh();

        Long getTonKhaDung();

        Long getTonHetHan();

        Long getSoLoKhaDung();

        LocalDate getHanSuDungGanNhat();
    }

    @Query("""
            select v.maVacXin as maVacXin, v.tenVacXin as tenVacXin, v.donViTinh as donViTinh,
                   coalesce(sum(case when k.hanSuDung is null or k.hanSuDung >= :homNay then k.soLuongTon else 0 end), 0)
                       as tonKhaDung,
                   coalesce(sum(case when k.hanSuDung < :homNay then k.soLuongTon else 0 end), 0) as tonHetHan,
                   coalesce(sum(case when k.soLuongTon > 0 and (k.hanSuDung is null or k.hanSuDung >= :homNay)
                                     then 1 else 0 end), 0) as soLoKhaDung,
                   min(case when k.soLuongTon > 0 and k.hanSuDung >= :homNay then k.hanSuDung end)
                       as hanSuDungGanNhat
            from VacXin v left join KhoVacXin k on k.vacXin = v and k.thoiGianXoa is null
            where v.thoiGianXoa is null
            group by v.maVacXin, v.tenVacXin, v.donViTinh
            order by v.tenVacXin
            """)
    List<VaccineStockSummary> summarizeStockByVaccine(@Param("homNay") LocalDate homNay);
}
