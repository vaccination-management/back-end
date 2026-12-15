package vaccinationmanagement.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import vaccinationmanagement.entity.VaiTro;
import vaccinationmanagement.repository.VaiTroRepository;
import vaccinationmanagement.security.RoleNames;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class RoleDataInitializer implements ApplicationRunner {

    private static final Map<String, String> DEFAULT_ROLES = Map.of(
            RoleNames.ADMIN, "Quản trị hệ thống",
            RoleNames.NHAN_VIEN, "Nhân viên y tế / nhân viên kho",
            RoleNames.NGUOI_DUNG, "Khách hàng đăng ký tiêm chủng");

    private final VaiTroRepository vaiTroRepository;

    @Override
    public void run(ApplicationArguments args) {
        DEFAULT_ROLES.forEach((tenVaiTro, moTa) -> {
            if (vaiTroRepository.findByTenVaiTro(tenVaiTro).isEmpty()) {
                vaiTroRepository.save(VaiTro.builder().tenVaiTro(tenVaiTro).moTa(moTa).build());
                log.info("Created missing role {}", tenVaiTro);
            }
        });
    }
}
