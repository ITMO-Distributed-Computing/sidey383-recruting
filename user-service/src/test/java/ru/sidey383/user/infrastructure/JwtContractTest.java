package ru.sidey383.user.infrastructure;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import static org.assertj.core.api.Assertions.*;

class JwtContractTest {
    @Test void tokenMatchesIngressHeaderContract(){
        var issuer=new JwtUtil();
        byte[] bytes="test-key-material-with-at-least-32-bytes".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        ReflectionTestUtils.setField(issuer,"secret",java.util.Base64.getEncoder().encodeToString(bytes));
        ReflectionTestUtils.setField(issuer,"expiration",60000L);
        ReflectionTestUtils.setField(issuer,"issuer","recruiting");
        ReflectionTestUtils.setField(issuer,"audience","recruiting-api");
        var token=issuer.generateToken(7L,"EMPLOYER");
        var signed=Jwts.parser().verifyWith(Keys.hmacShaKeyFor(bytes)).build().parseSignedClaims(token);
        assertThat(signed.getHeader().getAlgorithm()).isEqualTo("HS256");
        assertThat(signed.getPayload().getSubject()).isEqualTo("7");
        assertThat(signed.getPayload().get("role")).isEqualTo("EMPLOYER");
        assertThat(signed.getPayload().getIssuer()).isEqualTo("recruiting");
        assertThat(signed.getPayload().getAudience()).contains("recruiting-api");
        assertThat(signed.getPayload().getExpiration()).isAfter(new java.util.Date());
    }
}
