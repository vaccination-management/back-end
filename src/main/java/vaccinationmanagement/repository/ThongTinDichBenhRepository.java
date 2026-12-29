package vaccinationmanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.ThongTinDichBenh;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface ThongTinDichBenhRepository extends JpaRepository<ThongTinDichBenh, Long> {

    String SEARCH_FILTER = """
            where d.thoiGianXoa is null
              and (:keyword is null
                   or lower(d.loaiBenhDich) like :keyword
                   or lower(d.diaChi) like :keyword
                   or lower(d.duongLayNhiem) like :keyword)
              and (:diaChi is null or lower(d.diaChi) like :diaChi)
              and (:loaiBenhDich is null or lower(d.loaiBenhDich) like :loaiBenhDich)
              and (:maVacXinPhong is null or v.maVacXin = :maVacXinPhong)
              and (cast(:tuNgay as LocalDate) is null or d.thoiDiemKhaoSat >= :tuNgay)
              and (cast(:denNgay as LocalDate) is null or d.thoiDiemKhaoSat <= :denNgay)
            """;

    @Query("""
            select d from ThongTinDichBenh d left join fetch d.vacXinPhong
            where d.maDichBenh = :maDichBenh and d.thoiGianXoa is null
            """)
    Optional<ThongTinDichBenh> findActiveEpidemicById(@Param("maDichBenh") Long maDichBenh);

    @Query(value = "select d from ThongTinDichBenh d left join fetch d.vacXinPhong v " + SEARCH_FILTER,
            countQuery = "select count(d) from ThongTinDichBenh d left join d.vacXinPhong v " + SEARCH_FILTER)
    Page<ThongTinDichBenh> searchEpidemics(@Param("keyword") String keyword,
                                           @Param("diaChi") String diaChi,
                                           @Param("loaiBenhDich") String loaiBenhDich,
                                           @Param("maVacXinPhong") Long maVacXinPhong,
                                           @Param("tuNgay") LocalDate tuNgay,
                                           @Param("denNgay") LocalDate denNgay,
                                           Pageable pageable);
}
