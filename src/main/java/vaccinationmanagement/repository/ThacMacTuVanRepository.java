package vaccinationmanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.ThacMacTuVan;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface ThacMacTuVanRepository extends JpaRepository<ThacMacTuVan, Long> {

    String SEARCH_FILTER = """
            where c.thoiGianXoa is null
              and (:keyword is null
                   or lower(c.noiDungCauHoi) like :keyword
                   or lower(c.noiDungTraLoi) like :keyword
                   or lower(c.email) like :keyword
                   or lower(n.hoTen) like :keyword)
              and (:maNguoiDung is null or n.maNguoiDung = :maNguoiDung)
              and (:daTraLoi is null
                   or (:daTraLoi = true and c.noiDungTraLoi is not null)
                   or (:daTraLoi = false and c.noiDungTraLoi is null))
              and (:laCauHoiThuongGap is null or c.laCauHoiThuongGap = :laCauHoiThuongGap)
              and (cast(:tuThoiDiem as LocalDateTime) is null or c.ngayTao >= :tuThoiDiem)
              and (cast(:truocThoiDiem as LocalDateTime) is null or c.ngayTao < :truocThoiDiem)
            """;

    String FAQ_FILTER = """
            where c.thoiGianXoa is null and c.laCauHoiThuongGap = true and c.noiDungTraLoi is not null
              and (:keyword is null or lower(c.noiDungCauHoi) like :keyword or lower(c.noiDungTraLoi) like :keyword)
            """;

    @Query("""
            select c from ThacMacTuVan c
            left join fetch c.nguoiDung n left join fetch n.taiKhoan left join fetch c.nhanVien
            where c.maCauHoi = :maCauHoi and c.thoiGianXoa is null
            """)
    Optional<ThacMacTuVan> findActiveConsultationById(@Param("maCauHoi") Long maCauHoi);

    @Query(value = """
            select c from ThacMacTuVan c
            left join fetch c.nguoiDung n left join fetch c.nhanVien
            """ + SEARCH_FILTER,
            countQuery = "select count(c) from ThacMacTuVan c left join c.nguoiDung n " + SEARCH_FILTER)
    Page<ThacMacTuVan> searchConsultations(@Param("keyword") String keyword,
                                           @Param("maNguoiDung") Long maNguoiDung,
                                           @Param("daTraLoi") Boolean daTraLoi,
                                           @Param("laCauHoiThuongGap") Boolean laCauHoiThuongGap,
                                           @Param("tuThoiDiem") LocalDateTime tuThoiDiem,
                                           @Param("truocThoiDiem") LocalDateTime truocThoiDiem,
                                           Pageable pageable);

    @Query(value = "select c from ThacMacTuVan c " + FAQ_FILTER,
            countQuery = "select count(c) from ThacMacTuVan c " + FAQ_FILTER)
    Page<ThacMacTuVan> searchFrequentlyAskedQuestions(@Param("keyword") String keyword, Pageable pageable);

    @Query("select count(c) from ThacMacTuVan c where c.thoiGianXoa is null and c.noiDungTraLoi is null")
    long countUnansweredConsultations();
}
