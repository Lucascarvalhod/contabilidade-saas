package contabilidade.saas.demo.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import contabilidade.saas.demo.expense.repository.ExpenseRepository;
import contabilidade.saas.demo.auth.dto.LoginRequest;
import contabilidade.saas.demo.auth.dto.RegisterRequest;
import contabilidade.saas.demo.security.JwtService;
import contabilidade.saas.demo.user.entity.User;
import contabilidade.saas.demo.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;
import java.util.UUID;

@SpringBootTest
@AutoConfigureMockMvc
class AuthenticationIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private ExpenseRepository expenseRepository;

    @BeforeEach
    void clearUsers() {
        expenseRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void registerPersistsBcryptPasswordAndReturnsHttpOnlyCookie() throws Exception {
        RegisterRequest request = new RegisterRequest("Lucas", "lucas@example.com", "password123");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Set-Cookie", org.hamcrest.Matchers.containsString("token=")))
                .andExpect(header().string("Set-Cookie", org.hamcrest.Matchers.containsString("HttpOnly")))
                .andExpect(header().string("Set-Cookie", org.hamcrest.Matchers.containsString("SameSite=Lax")))
                .andExpect(jsonPath("$.user.name").value("Lucas"))
                .andExpect(jsonPath("$.user.email").value("lucas@example.com"))
                .andExpect(jsonPath("$.user.password").doesNotExist())
                .andExpect(jsonPath("$.message").value("Usuário cadastrado com sucesso"));

        User persistedUser = userRepository.findByEmail("lucas@example.com").orElseThrow();
        assertThat(persistedUser.getPassword()).startsWith("$2a$10$");
        assertThat(persistedUser.getPassword()).isNotEqualTo("password123");
    }

    @Test
    void registerRejectsDuplicateEmailAndInvalidPayload() throws Exception {
        userRepository.save(new User("Lucas", "lucas@example.com", "hashed-password"));

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new RegisterRequest("Lucas", "lucas@example.com", "password123"))))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"invalid\",\"password\":\"short\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }

    @Test
    void loginAcceptsCorrectPasswordAndRejectsUnknownOrIncorrectCredentials() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new RegisterRequest("Lucas", "lucas@example.com", "password123"))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("lucas@example.com", "password123"))))
                .andExpect(status().isOk())
                .andExpect(header().string("Set-Cookie", org.hamcrest.Matchers.containsString("HttpOnly")))
                .andExpect(jsonPath("$.message").value("Login realizado com sucesso"));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("missing@example.com", "password123"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("lucas@example.com", "wrong-password"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void allowsReactCorsPreflightAndIssuesCsrfCookie() throws Exception {
        mockMvc.perform(options("/auth/login")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/auth/csrf").with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    void allowsDeployedFrontendCorsPreflight() throws Exception {
        mockMvc.perform(options("/auth/login")
                        .header("Origin", "https://dashboard-gastos-seven-gamma.vercel.app")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Access-Control-Allow-Origin",
                        "https://dashboard-gastos-seven-gamma.vercel.app"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    void allowsRenderFrontendCorsPreflight() throws Exception {
        mockMvc.perform(options("/auth/login")
                        .header("Origin", "https://dashboard-fullstack-x1kz.onrender.com")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Access-Control-Allow-Origin",
                        "https://dashboard-fullstack-x1kz.onrender.com"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    void csrfBootstrapReturnsUsableTokenForCrossOriginExpenseCreation() throws Exception {
        String origin = "https://dashboard-fullstack-x1kz.onrender.com";
        MvcResult csrfResult = mockMvc.perform(get("/auth/csrf")
                        .header("Origin", origin))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Access-Control-Allow-Origin",
                        origin))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(header().string("Set-Cookie", org.hamcrest.Matchers.containsString("XSRF-TOKEN=")))
                .andReturn();

        String csrfToken = objectMapper.readTree(csrfResult.getResponse().getContentAsString())
                .get("token").asText();
        jakarta.servlet.http.Cookie csrfCookie = csrfResult.getResponse().getCookie("XSRF-TOKEN");
        assertThat(csrfCookie).isNotNull();
        assertThat(csrfToken).isEqualTo(csrfCookie.getValue());

        User user = userRepository.save(new User("Lucas", "csrf-expense@example.com", "hashed-password"));
        mockMvc.perform(post("/api/expenses")
                        .header("Origin", origin)
                        .cookie(new jakarta.servlet.http.Cookie("token", jwtService.generateToken(user.getId())))
                        .cookie(csrfCookie)
                        .header("X-XSRF-TOKEN", csrfToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"category":"Moradia","description":"Aluguel","amount":1200.50,"expenseDate":"2026-05-10"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.description").value("Aluguel"));
    }

    @Test
    void meRequiresCookieAndRejectsInvalidCookie() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/auth/me").cookie(new jakarta.servlet.http.Cookie("token", "invalid-token")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void meReturnsOnlyPublicUserFieldsForValidCookie() throws Exception {
        User user = userRepository.save(new User("Lucas", "lucas@example.com", "hashed-password"));
        String token = jwtService.generateToken(user.getId());

        mockMvc.perform(get("/api/auth/me")
                        .header("Origin", "http://localhost:5173")
                        .cookie(new jakarta.servlet.http.Cookie("token", token)))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"))
                .andExpect(jsonPath("$.id").value(user.getId().toString()))
                .andExpect(jsonPath("$.name").value("Lucas"))
                .andExpect(jsonPath("$.email").value("lucas@example.com"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.token").doesNotExist())
                .andExpect(jsonPath("$.hash").doesNotExist());
    }

    @Test
    void meReturnsNotFoundForValidTokenWithMissingUser() throws Exception {
        String token = jwtService.generateToken(UUID.randomUUID());

        mockMvc.perform(get("/api/auth/me")
                        .cookie(new jakarta.servlet.http.Cookie("token", token)))
                .andExpect(status().isNotFound());
    }
}
