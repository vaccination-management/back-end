package vaccinationmanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.DangKyTiem;
import vaccinationmanagement.entity.enumeration.TrangThaiDangKy;

import java.util.Collection;
import java.util.List;

@Repository
public interface DangKyTiemRepository extends JpaRepository<DangKyTiem, Long> {

    interface ScheduleBooking {
        Long getMaLichTiem();

        Long getSoLuong();
    }

    @Query("""
            select d.lichTiem.maLichTiem as maLichTiem, coalesce(sum(d.soLuong), 0) as soLuong
            from DangKyTiem d
            where d.lichTiem.maLichTiem in :maLichTiems and d.trangThai <> :trangThaiHuy
            group by d.lichTiem.maLichTiem
            """)
    List<ScheduleBooking> sumBookedSlotsBySchedule(@Param("maLichTiems") Collection<Long> maLichTiems,
                                                   @Param("trangThaiHuy") TrangThaiDangKy trangThaiHuy);

    @Query(value = """
            select d from DangKyTiem d join fetch d.nguoiDung n left join fetch n.taiKhoan
            where d.lichTiem.maLichTiem = :maLichTiem and (:trangThai is null or d.trangThai = :trangThai)
            """,
            countQuery = """
            select count(d) from DangKyTiem d
            where d.lichTiem.maLichTiem = :maLichTiem and (:trangThai is null or d.trangThai = :trangThai)
            """)
    Page<DangKyTiem> searchRegistrationsBySchedule(@Param("maLichTiem") Long maLichTiem,
                                                   @Param("trangThai") TrangThaiDangKy trangThai,
                                                   Pageable pageable);
}
