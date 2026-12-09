package sw.skuniv.travelplanner.security.handler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class OAuth2FailureHandler implements AuthenticationFailureHandler {
    @org.springframework.beans.factory.annotation.Value("${app.frontend-origin}")
    private String frontendOrigin;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {

        System.out.println("소셜 로그인 실패: " + exception.getMessage());
        response.sendRedirect(frontendOrigin + "/loginError?error");

    }
}
