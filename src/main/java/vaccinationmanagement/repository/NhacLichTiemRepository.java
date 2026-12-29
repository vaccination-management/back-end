package vaccinationmanagement.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.NhacLichTiem;
import vaccinationmanagement.entity.enumeration.TrangThaiGui;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface NhacLichTiemRepository extends JpaRepository<NhacLichTiem, Long> {

    String SEARCH_FILTER = """
            where r.thoiGianXoa is null
              and (:trangThaiGui is null or r.trangThaiGui = :trangThaiGui)
              and (:tuDong is null or r.tuDong = :tuDong)
              and (:maNguoiDung is null or n.maNguoiDung = :maNguoiDung)
              and (cast(:tuThoiDiem as LocalDateTime) is null or r.thoiGianGui >= :tuThoiDiem)
              and (cast(:truocThoiDiem as LocalDateTime) is null or r.thoiGianGui < :truocThoiDiem)
              and (:keyword is null
                   or lower(n.hoTen) like :keyword
                   or n.soDienThoai like :keyword
                   or lower(r.email) like :keyword)
            """;

    @Query("""
            select r from NhacLichTiem r join fetch r.nguoiDung left join fetch r.nhanVien
            where r.maNhacLich = :maNhacLich and r.thoiGianXoa is null
            """)
    Optional<NhacLichTiem> findActiveReminderById(@Param("maNhacLich") Long maNhacLich);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from NhacLichTiem r where r.maNhacLich = :maNhacLich and r.thoiGianXoa is null")
    Optional<NhacLichTiem> findActiveReminderByIdForUpdate(@Param("maNhacLich") Long maNhacLich);

    @Query(value = """
            select r from NhacLichTiem r join fetch r.nguoiDung n left join fetch r.nhanVien
            """ + SEARCH_FILTER,
            countQuery = "select count(r) from NhacLichTiem r join r.nguoiDung n " + SEARCH_FILTER)
    Page<NhacLichTiem> searchReminders(@Param("keyword") String keyword,
                                       @Param("trangThaiGui") TrangThaiGui trangThaiGui,
                                       @Param("tuDong") Boolean tuDong,
                                       @Param("maNguoiDung") Long maNguoiDung,
                                       @Param("tuThoiDiem") LocalDateTime tuThoiDiem,
                                       @Param("truocThoiDiem") LocalDateTime truocThoiDiem,
                                       Pageable pageable);

    @Query("""
            select count(r) > 0 from NhacLichTiem r
            where r.nguoiDung.maNguoiDung = :maNguoiDung and r.thoiGianXoa is null and r.thoiGianGui >= :tuThoiDiem
            """)
    boolean existsReminderForCustomerSince(@Param("maNguoiDung") Long maNguoiDung,
                                           @Param("tuThoiDiem") LocalDateTime tuThoiDiem);

    @Query("""
            select r.maNhacLich from NhacLichTiem r join r.nguoiDung n
            where r.thoiGianXoa is null and n.thoiGianXoa is null
              and r.trangThaiGui = :trangThaiGui and r.thoiGianGui <= :thoiDiem
            order by r.thoiGianGui
            """)
    List<Long> findDueReminderIds(@Param("trangThaiGui") TrangThaiGui trangThaiGui,
                                  @Param("thoiDiem") LocalDateTime thoiDiem);

    @Query("select count(r) from NhacLichTiem r where r.thoiGianXoa is null and r.trangThaiGui = :trangThaiGui")
    long countRemindersByStatus(@Param("trangThaiGui") TrangThaiGui trangThaiGui);
}
