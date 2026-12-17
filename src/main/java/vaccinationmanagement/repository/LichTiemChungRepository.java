package vaccinationmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.LichTiemChung;

import java.time.LocalDateTime;

@Repository
public interface LichTiemChungRepository extends JpaRepository<LichTiemChung, Long> {

    @Query("""
            select count(l) > 0 from LichTiemChung l
            where l.vacXin.maVacXin = :maVacXin and l.thoiGianTiem >= :tuThoiDiem
            """)
    boolean existsUpcomingScheduleForVaccine(@Param("maVacXin") Long maVacXin,
                                             @Param("tuThoiDiem") LocalDateTime tuThoiDiem);
}
