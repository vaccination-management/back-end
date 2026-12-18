package vaccinationmanagement.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import vaccinationmanagement.config.JwtProperties;
import vaccinationmanagement.entity.TaiKhoan;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JwtService {

    public static final String CLAIM_ACCOUNT_ID = "uid";
    public static final String CLAIM_ROLES = "roles";

    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;

    public String generateAccessToken(TaiKhoan taiKhoan) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .id(UUID.randomUUID().toString())
                .subject(taiKhoan.getTenDangNhap())
                .issuedAt(now)
                .expiresAt(now.plus(jwtProperties.accessTokenExpiration()))
                .claim(CLAIM_ACCOUNT_ID, taiKhoan.getMaTaiKhoan())
                .claim(CLAIM_ROLES, List.of(taiKhoan.getVaiTro().getTenVaiTro()))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public long getAccessTokenExpiresInSeconds() {
        return jwtProperties.accessTokenExpiration().toSeconds();
    }

    public static Long getAccountId(Jwt jwt) {
        Number accountId = jwt.getClaim(CLAIM_ACCOUNT_ID);
        return accountId.longValue();
    }

    public static boolean hasRole(Jwt jwt, String role) {
        List<String> roles = jwt.getClaimAsStringList(CLAIM_ROLES);
        return roles != null && roles.contains(role);
    }
}
