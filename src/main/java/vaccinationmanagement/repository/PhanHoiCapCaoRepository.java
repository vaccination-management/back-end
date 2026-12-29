package vaccinationmanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.PhanHoiCapCao;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface PhanHoiCapCaoRepository extends JpaRepository<PhanHoiCapCao, Long> {

    String SEARCH_FILTER = """
            where (:keyword is null
                   or lower(n.hoTen) like :keyword
                   or n.soDienThoai like :keyword
                   or lower(p.noiDung) like :keyword)
              and (:maNguoiDung is null or n.maNguoiDung = :maNguoiDung)
              and (:maLoaiPhanHoi is null or l.maLoaiPhanHoi = :maLoaiPhanHoi)
              and (cast(:tuThoiDiem as LocalDateTime) is null or p.ngayGui >= :tuThoiDiem)
              and (cast(:truocThoiDiem as LocalDateTime) is null or p.ngayGui < :truocThoiDiem)
            """;

    @Query("""
            select p from PhanHoiCapCao p join fetch p.nguoiDung n left join fetch n.taiKhoan join fetch p.loaiPhanHoi
            where p.maPhanHoiCapCao = :maPhanHoiCapCao
            """)
    Optional<PhanHoiCapCao> findFeedbackById(@Param("maPhanHoiCapCao") Long maPhanHoiCapCao);

    @Query(value = """
            select p from PhanHoiCapCao p
            join fetch p.nguoiDung n left join fetch n.taiKhoan join fetch p.loaiPhanHoi l
            """ + SEARCH_FILTER,
            countQuery = "select count(p) from PhanHoiCapCao p join p.nguoiDung n join p.loaiPhanHoi l "
                    + SEARCH_FILTER)
    Page<PhanHoiCapCao> searchFeedbacks(@Param("keyword") String keyword,
                                        @Param("maNguoiDung") Long maNguoiDung,
                                        @Param("maLoaiPhanHoi") Long maLoaiPhanHoi,
                                        @Param("tuThoiDiem") LocalDateTime tuThoiDiem,
                                        @Param("truocThoiDiem") LocalDateTime truocThoiDiem,
                                        Pageable pageable);
}
