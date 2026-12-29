package vaccinationmanagement.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.DangKyTiem;
import vaccinationmanagement.entity.enumeration.TrangThaiDangKy;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface DangKyTiemRepository extends JpaRepository<DangKyTiem, Long> {

    String SEARCH_FILTER = """
            where (:trangThai is null or d.trangThai = :trangThai)
              and (:maVacXin is null or v.maVacXin = :maVacXin)
              and (:maLichTiem is null or l.maLichTiem = :maLichTiem)
              and (:maNguoiDung is null or n.maNguoiDung = :maNguoiDung)
              and (:keyword is null or lower(n.hoTen) like :keyword or n.soDienThoai like :keyword)
              and (cast(:tuThoiDiem as LocalDateTime) is null or d.ngayDangKy >= :tuThoiDiem)
              and (cast(:truocThoiDiem as LocalDateTime) is null or d.ngayDangKy < :truocThoiDiem)
            """;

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

    @Query("""
            select d from DangKyTiem d
            join fetch d.nguoiDung n left join fetch n.taiKhoan join fetch d.vacXin left join fetch d.lichTiem
            where d.maDangKy = :maDangKy
            """)
    Optional<DangKyTiem> findRegistrationById(@Param("maDangKy") Long maDangKy);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from DangKyTiem d where d.maDangKy = :maDangKy")
    Optional<DangKyTiem> findRegistrationByIdForUpdate(@Param("maDangKy") Long maDangKy);

    @Query("""
            select d from DangKyTiem d
            join fetch d.nguoiDung n left join fetch n.taiKhoan join fetch d.vacXin
            where d.lichTiem.maLichTiem = :maLichTiem and d.trangThai in :trangThais
            """)
    List<DangKyTiem> findRegistrationsByScheduleAndStatuses(@Param("maLichTiem") Long maLichTiem,
                                                            @Param("trangThais") Collection<TrangThaiDangKy> trangThais);

    @Query("""
            select d.maDangKy from DangKyTiem d
            where d.trangThai in :trangThais and d.lichTiem.thoiGianTiem < :truocThoiDiem
            order by d.maDangKy
            """)
    List<Long> findOverdueRegistrationIds(@Param("trangThais") Collection<TrangThaiDangKy> trangThais,
                                          @Param("truocThoiDiem") LocalDateTime truocThoiDiem);

    @Query("""
            select count(d) > 0 from DangKyTiem d
            where d.nguoiDung.maNguoiDung = :maNguoiDung and d.lichTiem.maLichTiem = :maLichTiem
              and d.trangThai in :trangThais
            """)
    boolean existsRegistrationForSchedule(@Param("maNguoiDung") Long maNguoiDung,
                                          @Param("maLichTiem") Long maLichTiem,
                                          @Param("trangThais") Collection<TrangThaiDangKy> trangThais);

    @Query("""
            select count(d) > 0 from DangKyTiem d
            where d.nguoiDung.maNguoiDung = :maNguoiDung and d.vacXin.maVacXin = :maVacXin
              and d.lichTiem is null and d.trangThai in :trangThais
            """)
    boolean existsRegistrationForVaccineWithoutSchedule(@Param("maNguoiDung") Long maNguoiDung,
                                                        @Param("maVacXin") Long maVacXin,
                                                        @Param("trangThais") Collection<TrangThaiDangKy> trangThais);

    @Query(value = """
            select d from DangKyTiem d
            join fetch d.nguoiDung n join fetch d.vacXin v left join fetch d.lichTiem l
            """ + SEARCH_FILTER,
            countQuery = """
            select count(d) from DangKyTiem d join d.nguoiDung n join d.vacXin v left join d.lichTiem l
            """ + SEARCH_FILTER)
    Page<DangKyTiem> searchRegistrations(@Param("keyword") String keyword,
                                         @Param("trangThai") TrangThaiDangKy trangThai,
                                         @Param("maVacXin") Long maVacXin,
                                         @Param("maLichTiem") Long maLichTiem,
                                         @Param("maNguoiDung") Long maNguoiDung,
                                         @Param("tuThoiDiem") LocalDateTime tuThoiDiem,
                                         @Param("truocThoiDiem") LocalDateTime truocThoiDiem,
                                         Pageable pageable);

    interface RegistrationStatusCount {
        TrangThaiDangKy getTrangThai();

        Long getSoLuong();
    }

    @Query("select count(d) from DangKyTiem d where d.trangThai = :trangThai")
    long countRegistrationsByStatus(@Param("trangThai") TrangThaiDangKy trangThai);

    @Query("""
            select d.trangThai as trangThai, count(d) as soLuong from DangKyTiem d
            where d.ngayDangKy >= :tuThoiDiem and d.ngayDangKy < :truocThoiDiem
            group by d.trangThai
            """)
    List<RegistrationStatusCount> countRegistrationsByStatusBetween(@Param("tuThoiDiem") LocalDateTime tuThoiDiem,
                                                                    @Param("truocThoiDiem") LocalDateTime truocThoiDiem);
}
