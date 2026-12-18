package vaccinationmanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.NhaCungCap;

import java.util.Optional;

@Repository
public interface NhaCungCapRepository extends JpaRepository<NhaCungCap, Long> {

    String SEARCH_FILTER = """
            where n.thoiGianXoa is null
              and (:keyword is null
                   or lower(n.tenNhaCungCap) like :keyword
                   or n.soDienThoai like :keyword
                   or lower(n.email) like :keyword
                   or lower(n.diaChi) like :keyword)
            """;

    @Query("select n from NhaCungCap n where n.maNhaCungCap = :maNhaCungCap and n.thoiGianXoa is null")
    Optional<NhaCungCap> findActiveSupplierById(@Param("maNhaCungCap") Long maNhaCungCap);

    @Query("""
            select count(n) > 0 from NhaCungCap n
            where lower(n.tenNhaCungCap) = lower(:tenNhaCungCap) and n.thoiGianXoa is null
            """)
    boolean existsActiveSupplierWithName(@Param("tenNhaCungCap") String tenNhaCungCap);

    @Query("""
            select count(n) > 0 from NhaCungCap n
            where lower(n.tenNhaCungCap) = lower(:tenNhaCungCap)
              and n.maNhaCungCap <> :maNhaCungCap and n.thoiGianXoa is null
            """)
    boolean existsOtherActiveSupplierWithName(@Param("tenNhaCungCap") String tenNhaCungCap,
                                              @Param("maNhaCungCap") Long maNhaCungCap);

    @Query(value = "select n from NhaCungCap n " + SEARCH_FILTER,
            countQuery = "select count(n) from NhaCungCap n " + SEARCH_FILTER)
    Page<NhaCungCap> searchSuppliers(@Param("keyword") String keyword, Pageable pageable);
}
