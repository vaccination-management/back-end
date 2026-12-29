package vaccinationmanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.LichTiemChung;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LichTiemChungRepository extends JpaRepository<LichTiemChung, Long> {

    String SEARCH_FILTER = """
            where l.thoiGianXoa is null
              and (:maVacXin is null or v.maVacXin = :maVacXin)
              and (:keyword is null
                   or lower(v.tenVacXin) like :keyword
                   or lower(v.phongTriBenh) like :keyword
                   or lower(l.diaDiem) like :keyword)
              and (:diaDiem is null or lower(l.diaDiem) like :diaDiem)
              and (cast(:tuThoiDiem as LocalDateTime) is null or l.thoiGianTiem >= :tuThoiDiem)
              and (cast(:truocThoiDiem as LocalDateTime) is null or l.thoiGianTiem < :truocThoiDiem)
            """;

    @Query("""
            select count(l) > 0 from LichTiemChung l
            where l.vacXin.maVacXin = :maVacXin and l.thoiGianTiem >= :tuThoiDiem and l.thoiGianXoa is null
            """)
    boolean existsUpcomingScheduleForVaccine(@Param("maVacXin") Long maVacXin,
                                             @Param("tuThoiDiem") LocalDateTime tuThoiDiem);

    @Query("""
            select l.maLichTiem from LichTiemChung l
            where l.vacXin.maVacXin = :maVacXin and l.thoiGianTiem = :thoiGianTiem
              and lower(l.diaDiem) = lower(:diaDiem) and l.thoiGianXoa is null
              and (:boQuaMaLichTiem is null or l.maLichTiem <> :boQuaMaLichTiem)
            """)
    List<Long> findDuplicateScheduleIds(@Param("maVacXin") Long maVacXin,
                                        @Param("thoiGianTiem") LocalDateTime thoiGianTiem,
                                        @Param("diaDiem") String diaDiem,
                                        @Param("boQuaMaLichTiem") Long boQuaMaLichTiem);

    @Query("""
            select l.maLichTiem from LichTiemChung l
            where l.nhanVien.maNhanVien = :maNhanVien and l.thoiGianTiem = :thoiGianTiem
              and lower(l.diaDiem) <> lower(:diaDiem) and l.thoiGianXoa is null
              and (:boQuaMaLichTiem is null or l.maLichTiem <> :boQuaMaLichTiem)
            """)
    List<Long> findStaffConflictScheduleIds(@Param("maNhanVien") Long maNhanVien,
                                            @Param("thoiGianTiem") LocalDateTime thoiGianTiem,
                                            @Param("diaDiem") String diaDiem,
                                            @Param("boQuaMaLichTiem") Long boQuaMaLichTiem);

    @Query("""
            select l from LichTiemChung l join fetch l.vacXin left join fetch l.nhanVien
            where l.maLichTiem = :maLichTiem and l.thoiGianXoa is null
            """)
    Optional<LichTiemChung> findActiveScheduleById(@Param("maLichTiem") Long maLichTiem);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from LichTiemChung l where l.maLichTiem = :maLichTiem and l.thoiGianXoa is null")
    Optional<LichTiemChung> findActiveScheduleByIdForUpdate(@Param("maLichTiem") Long maLichTiem);

    @Query(value = "select l from LichTiemChung l join fetch l.vacXin v left join fetch l.nhanVien " + SEARCH_FILTER,
            countQuery = "select count(l) from LichTiemChung l join l.vacXin v " + SEARCH_FILTER)
    Page<LichTiemChung> searchSchedules(@Param("keyword") String keyword,
                                        @Param("maVacXin") Long maVacXin,
                                        @Param("diaDiem") String diaDiem,
                                        @Param("tuThoiDiem") LocalDateTime tuThoiDiem,
                                        @Param("truocThoiDiem") LocalDateTime truocThoiDiem,
                                        Pageable pageable);

    @Query("""
            select count(l) from LichTiemChung l
            where l.thoiGianXoa is null and l.thoiGianTiem >= :tuThoiDiem and l.thoiGianTiem < :truocThoiDiem
            """)
    long countActiveSchedulesBetween(@Param("tuThoiDiem") LocalDateTime tuThoiDiem,
                                     @Param("truocThoiDiem") LocalDateTime truocThoiDiem);
}
