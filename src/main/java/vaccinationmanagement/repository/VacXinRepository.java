package vaccinationmanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.VacXin;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface VacXinRepository extends JpaRepository<VacXin, Long> {

    String SEARCH_FILTER = """
            where v.thoiGianXoa is null
              and (:keyword is null
                   or lower(v.tenVacXin) like :keyword
                   or lower(v.loaiVacXin) like :keyword
                   or lower(v.phongTriBenh) like :keyword)
              and (:loaiVacXin is null or lower(v.loaiVacXin) like :loaiVacXin)
              and (:phongTriBenh is null or lower(v.phongTriBenh) like :phongTriBenh)
              and (:nuocSanXuat is null or lower(v.nuocSanXuat) like :nuocSanXuat)
              and (:doTuoi is null or lower(v.doTuoiTiemChung) like :doTuoi)
              and (:conHang is null
                   or :conHang = (case when exists (select 1 from KhoVacXin k
                                                    where k.vacXin = v and k.soLuongTon > 0 and k.thoiGianXoa is null
                                                      and (k.hanSuDung is null or k.hanSuDung >= :homNay))
                                       then true else false end))
            """;

    @Query("select v from VacXin v where v.maVacXin = :maVacXin and v.thoiGianXoa is null")
    Optional<VacXin> findActiveVaccineById(@Param("maVacXin") Long maVacXin);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from VacXin v where v.maVacXin = :maVacXin and v.thoiGianXoa is null")
    Optional<VacXin> findActiveVaccineByIdForUpdate(@Param("maVacXin") Long maVacXin);

    @Query("select count(v) > 0 from VacXin v where v.soGiayPhep = :soGiayPhep and v.thoiGianXoa is null")
    boolean existsActiveVaccineWithLicense(@Param("soGiayPhep") String soGiayPhep);

    @Query("""
            select count(v) > 0 from VacXin v
            where v.soGiayPhep = :soGiayPhep and v.maVacXin <> :maVacXin and v.thoiGianXoa is null
            """)
    boolean existsOtherActiveVaccineWithLicense(@Param("soGiayPhep") String soGiayPhep,
                                                @Param("maVacXin") Long maVacXin);

    @Query(value = "select v from VacXin v " + SEARCH_FILTER,
            countQuery = "select count(v) from VacXin v " + SEARCH_FILTER)
    Page<VacXin> searchVaccines(@Param("keyword") String keyword,
                                @Param("loaiVacXin") String loaiVacXin,
                                @Param("phongTriBenh") String phongTriBenh,
                                @Param("nuocSanXuat") String nuocSanXuat,
                                @Param("doTuoi") String doTuoi,
                                @Param("conHang") Boolean conHang,
                                @Param("homNay") LocalDate homNay,
                                Pageable pageable);

    @Query("select v.maVacXin from VacXin v where v.thoiGianXoa is null")
    List<Long> findActiveVaccineIds();
}
