package vaccinationmanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vaccinationmanagement.entity.PhieuNhapXuatKho;
import vaccinationmanagement.entity.enumeration.LoaiPhieu;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PhieuNhapXuatKhoRepository extends JpaRepository<PhieuNhapXuatKho, Long> {

    String SEARCH_FILTER = """
            where (:loaiPhieu is null or p.loaiPhieu = :loaiPhieu)
              and (:maVacXin is null or v.maVacXin = :maVacXin)
              and (:maLoKho is null or l.maLoKho = :maLoKho)
              and (cast(:tuThoiDiem as LocalDateTime) is null or p.ngayThucHien >= :tuThoiDiem)
              and (cast(:truocThoiDiem as LocalDateTime) is null or p.ngayThucHien < :truocThoiDiem)
            """;

    @Query("""
            select p from PhieuNhapXuatKho p
            join fetch p.loKho l join fetch l.vacXin left join fetch p.nhanVien
            where p.maPhieuKho = :maPhieuKho
            """)
    Optional<PhieuNhapXuatKho> findStockReceiptById(@Param("maPhieuKho") Long maPhieuKho);

    @Query("""
            select p from PhieuNhapXuatKho p
            join fetch p.loKho l join fetch l.vacXin left join fetch p.nhanVien
            where p.maYeuCau = :maYeuCau
            """)
    Optional<PhieuNhapXuatKho> findStockReceiptByRequestKey(@Param("maYeuCau") String maYeuCau);

    @Query(value = """
            select p from PhieuNhapXuatKho p
            join fetch p.loKho l join fetch l.vacXin v left join fetch p.nhanVien
            """ + SEARCH_FILTER,
            countQuery = "select count(p) from PhieuNhapXuatKho p join p.loKho l join l.vacXin v " + SEARCH_FILTER)
    Page<PhieuNhapXuatKho> searchStockReceipts(@Param("loaiPhieu") LoaiPhieu loaiPhieu,
                                               @Param("maVacXin") Long maVacXin,
                                               @Param("maLoKho") Long maLoKho,
                                               @Param("tuThoiDiem") LocalDateTime tuThoiDiem,
                                               @Param("truocThoiDiem") LocalDateTime truocThoiDiem,
                                               Pageable pageable);

    interface VaccineStockMovement {
        Long getMaVacXin();

        Long getSoLuongNhap();

        Long getSoLuongXuat();
    }

    @Query("""
            select k.vacXin.maVacXin as maVacXin,
                   coalesce(sum(case when p.loaiPhieu = vaccinationmanagement.entity.enumeration.LoaiPhieu.NHAP
                                     then p.soLuong else 0 end), 0) as soLuongNhap,
                   coalesce(sum(case when p.loaiPhieu = vaccinationmanagement.entity.enumeration.LoaiPhieu.XUAT
                                     then p.soLuong else 0 end), 0) as soLuongXuat
            from PhieuNhapXuatKho p join p.loKho k
            where p.ngayThucHien >= :tuThoiDiem and p.ngayThucHien < :truocThoiDiem
            group by k.vacXin.maVacXin
            """)
    List<VaccineStockMovement> sumStockMovementsByVaccine(@Param("tuThoiDiem") LocalDateTime tuThoiDiem,
                                                          @Param("truocThoiDiem") LocalDateTime truocThoiDiem);
}
