package vaccinationmanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.PhanHoiSauTiem;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface PhanHoiSauTiemRepository extends JpaRepository<PhanHoiSauTiem, Long> {

    String SEARCH_FILTER = """
            where (:keyword is null
                   or lower(n.hoTen) like :keyword
                   or n.soDienThoai like :keyword
                   or lower(p.ketQuaTrieuChung) like :keyword)
              and (:maNguoiDung is null or n.maNguoiDung = :maNguoiDung)
              and (:maVacXin is null or v.maVacXin = :maVacXin)
              and (:maLoKho is null or k.maLoKho = :maLoKho)
              and (cast(:tuThoiDiem as LocalDateTime) is null or p.ngayGui >= :tuThoiDiem)
              and (cast(:truocThoiDiem as LocalDateTime) is null or p.ngayGui < :truocThoiDiem)
            """;

    @Query("""
            select p from PhanHoiSauTiem p
            join fetch p.nguoiDung left join fetch p.vacXin
            left join fetch p.lichSuTiem l left join fetch l.loKho
            where p.maPhanHoi = :maPhanHoi
            """)
    Optional<PhanHoiSauTiem> findPostVaccinationFeedbackById(@Param("maPhanHoi") Long maPhanHoi);

    @Query(value = """
            select p from PhanHoiSauTiem p
            join fetch p.nguoiDung n left join fetch p.vacXin v
            left join fetch p.lichSuTiem l left join fetch l.loKho k
            """ + SEARCH_FILTER,
            countQuery = """
                    select count(p) from PhanHoiSauTiem p
                    join p.nguoiDung n left join p.vacXin v left join p.lichSuTiem l left join l.loKho k
                    """ + SEARCH_FILTER)
    Page<PhanHoiSauTiem> searchPostVaccinationFeedbacks(@Param("keyword") String keyword,
                                                        @Param("maNguoiDung") Long maNguoiDung,
                                                        @Param("maVacXin") Long maVacXin,
                                                        @Param("maLoKho") Long maLoKho,
                                                        @Param("tuThoiDiem") LocalDateTime tuThoiDiem,
                                                        @Param("truocThoiDiem") LocalDateTime truocThoiDiem,
                                                        Pageable pageable);

    @Query("select count(p) from PhanHoiSauTiem p where p.ngayGui >= :tuThoiDiem and p.ngayGui < :truocThoiDiem")
    long countPostVaccinationFeedbacksBetween(@Param("tuThoiDiem") LocalDateTime tuThoiDiem,
                                              @Param("truocThoiDiem") LocalDateTime truocThoiDiem);
}
