package vaccinationmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.KhoVacXin;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Repository
public interface KhoVacXinRepository extends JpaRepository<KhoVacXin, Long> {

    interface VaccineStock {
        Long getMaVacXin();

        Long getSoLuongTon();
    }

    @Query("""
            select k.vacXin.maVacXin as maVacXin, coalesce(sum(k.soLuongTon), 0) as soLuongTon
            from KhoVacXin k
            where k.vacXin.maVacXin in :maVacXins
              and (k.hanSuDung is null or k.hanSuDung >= :homNay)
            group by k.vacXin.maVacXin
            """)
    List<VaccineStock> sumUsableStockByVaccine(@Param("maVacXins") Collection<Long> maVacXins,
                                               @Param("homNay") LocalDate homNay);
}
