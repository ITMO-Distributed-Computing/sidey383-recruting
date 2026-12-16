package ru.sidey383.platform;
import org.junit.jupiter.api.*;
import org.springframework.mock.web.*;
import static org.assertj.core.api.Assertions.*;

class TrustedHeadersTest {
    private final TrustedHeadersConfiguration config = new TrustedHeadersConfiguration();
    @Test void protectedRouteRejectsMissingIdentity() throws Exception {
        var request=new MockHttpServletRequest("GET","/vacancies");
        var response=new MockHttpServletResponse();
        config.trustedIdentityFilter("posting-service","internal").doFilter(request,response,new MockFilterChain());
        assertThat(response.getStatus()).isEqualTo(401);
    }
    @Test void internalRouteRequiresIndependentCredential() throws Exception {
        var request=new MockHttpServletRequest("GET","/internal/vacancies/1");
        request.addHeader("X-User-Id","1");request.addHeader("X-User-Role","EMPLOYER");
        var response=new MockHttpServletResponse();
        config.trustedIdentityFilter("posting-service","internal").doFilter(request,response,new MockFilterChain());
        assertThat(response.getStatus()).isEqualTo(401);
        request.addHeader("X-Internal-Token","internal");response=new MockHttpServletResponse();
        config.trustedIdentityFilter("posting-service","internal").doFilter(request,response,new MockFilterChain());
        assertThat(response.getStatus()).isEqualTo(200);
    }
    @Test void duplicateIdentityIsRejected() throws Exception {
        var request=new MockHttpServletRequest("GET","/vacancies");
        request.addHeader("X-User-Id",new String[]{"1","2"});request.addHeader("X-User-Role","EMPLOYER");
        var response=new MockHttpServletResponse();
        config.trustedIdentityFilter("posting-service","internal").doFilter(request,response,new MockFilterChain());
        assertThat(response.getStatus()).isEqualTo(401);
    }
    @Test void registrationIsPublicOnlyOnUserService() throws Exception {
        var request=new MockHttpServletRequest("POST","/employers");
        var response=new MockHttpServletResponse();
        config.trustedIdentityFilter("user-service","internal").doFilter(request,response,new MockFilterChain());
        assertThat(response.getStatus()).isEqualTo(200);
        response=new MockHttpServletResponse();
        config.trustedIdentityFilter("posting-service","internal").doFilter(request,response,new MockFilterChain());
        assertThat(response.getStatus()).isEqualTo(401);
    }
}
