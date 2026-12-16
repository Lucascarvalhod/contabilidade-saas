package contabilidade.saas.demo.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Enumeration;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.InvalidCsrfTokenException;
import org.springframework.security.web.csrf.MissingCsrfTokenException;

public class CsrfAccessDeniedHandler implements AccessDeniedHandler {

    private static final String EXPECTED_CSRF_HEADER = "X-XSRF-TOKEN";
    private static final Logger logger = LoggerFactory.getLogger(CsrfAccessDeniedHandler.class);

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException exception)
            throws IOException, ServletException {
        String reason = failureReason(request, exception);
        if (reason == null) {
            logger.warn("Access denied: reason={} method={} path={}",
                    exception.getClass().getSimpleName(), request.getMethod(), request.getRequestURI());
        } else {
            logger.warn("CSRF validation failed: reason={} method={} path={}",
                    reason, request.getMethod(), request.getRequestURI());
        }
        response.sendError(HttpServletResponse.SC_FORBIDDEN);
    }

    private String failureReason(HttpServletRequest request, AccessDeniedException exception) {
        if (!(exception instanceof MissingCsrfTokenException)
                && !(exception instanceof InvalidCsrfTokenException)) {
            return null;
        }
        if (request.getHeader(EXPECTED_CSRF_HEADER) == null && hasIncorrectCsrfHeader(request)) {
            return "HEADER_INCORRETO";
        }
        if (exception instanceof InvalidCsrfTokenException
                || (request.getHeader(EXPECTED_CSRF_HEADER) != null && hasCsrfCookie(request))) {
            return "TOKEN_INVALIDO";
        }
        if (exception instanceof MissingCsrfTokenException) {
            return "TOKEN_AUSENTE";
        }
        return null;
    }

    private boolean hasCsrfCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return false;
        }
        for (Cookie cookie : cookies) {
            if ("XSRF-TOKEN".equals(cookie.getName())) {
                return true;
            }
        }
        return false;
    }

    private boolean hasIncorrectCsrfHeader(HttpServletRequest request) {
        Enumeration<String> headers = request.getHeaderNames();
        while (headers != null && headers.hasMoreElements()) {
            String header = headers.nextElement();
            String normalizedHeader = header.toLowerCase(Locale.ROOT);
            if (!EXPECTED_CSRF_HEADER.equalsIgnoreCase(header)
                    && (normalizedHeader.contains("csrf") || normalizedHeader.contains("xsrf"))) {
                return true;
            }
        }
        return false;
    }
}
