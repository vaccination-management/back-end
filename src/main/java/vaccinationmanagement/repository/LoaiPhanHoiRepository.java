package vaccinationmanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.LoaiPhanHoi;

import java.util.Optional;

@Repository
public interface LoaiPhanHoiRepository extends JpaRepository<LoaiPhanHoi, Long> {

    String SEARCH_FILTER = """
            where l.thoiGianXoa is null and (:keyword is null or lower(l.tenPhanHoi) like :keyword)
            """;

    @Query("select l from LoaiPhanHoi l where l.maLoaiPhanHoi = :maLoaiPhanHoi and l.thoiGianXoa is null")
    Optional<LoaiPhanHoi> findActiveFeedbackTypeById(@Param("maLoaiPhanHoi") Long maLoaiPhanHoi);

    @Query("""
            select count(l) > 0 from LoaiPhanHoi l
            where lower(l.tenPhanHoi) = lower(:tenPhanHoi) and l.thoiGianXoa is null
            """)
    boolean existsActiveFeedbackTypeWithName(@Param("tenPhanHoi") String tenPhanHoi);

    @Query("""
            select count(l) > 0 from LoaiPhanHoi l
            where lower(l.tenPhanHoi) = lower(:tenPhanHoi)
              and l.maLoaiPhanHoi <> :maLoaiPhanHoi and l.thoiGianXoa is null
            """)
    boolean existsOtherActiveFeedbackTypeWithName(@Param("tenPhanHoi") String tenPhanHoi,
                                                  @Param("maLoaiPhanHoi") Long maLoaiPhanHoi);

    @Query(value = "select l from LoaiPhanHoi l " + SEARCH_FILTER,
            countQuery = "select count(l) from LoaiPhanHoi l " + SEARCH_FILTER)
    Page<LoaiPhanHoi> searchFeedbackTypes(@Param("keyword") String keyword, Pageable pageable);
}
