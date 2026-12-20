package vaccinationmanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.LichSuTiemKeDon;
import vaccinationmanagement.entity.enumeration.LoaiBanGhi;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LichSuTiemKeDonRepository extends JpaRepository<LichSuTiemKeDon, Long> {

    String SEARCH_FILTER = """
            where l.hoSo.maHoSo = :maHoSo and l.thoiGianXoa is null
              and (:loaiBanGhi is null or l.loaiBanGhi = :loaiBanGhi)
              and (:maVacXin is null or v.maVacXin = :maVacXin)
            """;

    @Query("""
            select l from LichSuTiemKeDon l
            join fetch l.hoSo left join fetch l.vacXin left join fetch l.loKho left join fetch l.nhanVien
            where l.maChiTiet = :maChiTiet and l.thoiGianXoa is null
            """)
    Optional<LichSuTiemKeDon> findActiveVaccinationHistoryById(@Param("maChiTiet") Long maChiTiet);

    @Query(value = """
            select l from LichSuTiemKeDon l
            left join fetch l.vacXin v left join fetch l.loKho left join fetch l.nhanVien
            """ + SEARCH_FILTER,
            countQuery = "select count(l) from LichSuTiemKeDon l left join l.vacXin v " + SEARCH_FILTER)
    Page<LichSuTiemKeDon> searchVaccinationHistories(@Param("maHoSo") Long maHoSo,
                                                     @Param("loaiBanGhi") LoaiBanGhi loaiBanGhi,
                                                     @Param("maVacXin") Long maVacXin,
                                                     Pageable pageable);

    @Query("""
            select l from LichSuTiemKeDon l join fetch l.vacXin
            where l.hoSo.maHoSo = :maHoSo and l.thoiGianXoa is null
            """)
    List<LichSuTiemKeDon> findActiveVaccinationHistoriesByMedicalRecord(@Param("maHoSo") Long maHoSo);

    @Query("""
            select distinct h.maHoSo from LichSuTiemKeDon l join l.hoSo h join h.nguoiDung n
            where l.thoiGianXoa is null and n.thoiGianXoa is null and l.thoiGianNhacTuDong is null
              and l.thoiGianTiemTiepTheo >= :tuThoiDiem and l.thoiGianTiemTiepTheo <= :denThoiDiem
            """)
    List<Long> findMedicalRecordIdsWithUnremindedDosePlans(@Param("tuThoiDiem") LocalDateTime tuThoiDiem,
                                                           @Param("denThoiDiem") LocalDateTime denThoiDiem);

    interface DailyShotCount {
        Integer getNam();

        Integer getThang();

        Integer getNgay();

        Long getSoLuong();
    }

    interface VaccineShotCount {
        Long getMaVacXin();

        String getTenVacXin();

        Long getSoLuong();
    }

    String SHOT_FILTER = """
            where l.thoiGianXoa is null and l.loaiBanGhi = vaccinationmanagement.entity.enumeration.LoaiBanGhi.TIEM
              and l.thoiGianTiem >= :tuThoiDiem and l.thoiGianTiem < :truocThoiDiem
            """;

    @Query("select count(l) from LichSuTiemKeDon l " + SHOT_FILTER)
    long countShotsBetween(@Param("tuThoiDiem") LocalDateTime tuThoiDiem,
                           @Param("truocThoiDiem") LocalDateTime truocThoiDiem);

    @Query("select count(distinct l.hoSo.nguoiDung.maNguoiDung) from LichSuTiemKeDon l " + SHOT_FILTER)
    long countVaccinatedCustomersBetween(@Param("tuThoiDiem") LocalDateTime tuThoiDiem,
                                         @Param("truocThoiDiem") LocalDateTime truocThoiDiem);

    @Query("""
            select year(l.thoiGianTiem) as nam, month(l.thoiGianTiem) as thang, day(l.thoiGianTiem) as ngay,
                   count(l) as soLuong
            from LichSuTiemKeDon l
            """ + SHOT_FILTER + """
            group by year(l.thoiGianTiem), month(l.thoiGianTiem), day(l.thoiGianTiem)
            """)
    List<DailyShotCount> countShotsByDay(@Param("tuThoiDiem") LocalDateTime tuThoiDiem,
                                         @Param("truocThoiDiem") LocalDateTime truocThoiDiem);

    @Query("""
            select v.maVacXin as maVacXin, v.tenVacXin as tenVacXin, count(l) as soLuong
            from LichSuTiemKeDon l join l.vacXin v
            """ + SHOT_FILTER + """
            group by v.maVacXin, v.tenVacXin
            order by count(l) desc
            """)
    List<VaccineShotCount> countShotsByVaccine(@Param("tuThoiDiem") LocalDateTime tuThoiDiem,
                                               @Param("truocThoiDiem") LocalDateTime truocThoiDiem);
}
