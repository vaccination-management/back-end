package vaccinationmanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.HoSoBenhAn;

import java.util.Optional;

@Repository
public interface HoSoBenhAnRepository extends JpaRepository<HoSoBenhAn, Long> {

    String SEARCH_FILTER = """
            where n.thoiGianXoa is null
              and (:maNguoiDung is null or n.maNguoiDung = :maNguoiDung)
              and (:keyword is null
                   or lower(n.hoTen) like :keyword
                   or n.soDienThoai like :keyword
                   or lower(t.email) like :keyword)
            """;

    @EntityGraph(attributePaths = {"nguoiDung", "nhanVien"})
    Optional<HoSoBenhAn> findFirstByNguoiDung_MaNguoiDungOrderByMaHoSoDesc(Long maNguoiDung);

    boolean existsByNguoiDung_MaNguoiDung(Long maNguoiDung);

    @Query("""
            select h from HoSoBenhAn h
            join fetch h.nguoiDung n left join fetch n.taiKhoan left join fetch h.nhanVien
            where h.maHoSo = :maHoSo
            """)
    Optional<HoSoBenhAn> findMedicalRecordById(@Param("maHoSo") Long maHoSo);

    @Query(value = """
            select h from HoSoBenhAn h
            join fetch h.nguoiDung n left join fetch n.taiKhoan t left join fetch h.nhanVien
            """ + SEARCH_FILTER,
            countQuery = "select count(h) from HoSoBenhAn h join h.nguoiDung n left join n.taiKhoan t "
                    + SEARCH_FILTER)
    Page<HoSoBenhAn> searchMedicalRecords(@Param("keyword") String keyword,
                                          @Param("maNguoiDung") Long maNguoiDung,
                                          Pageable pageable);
}
