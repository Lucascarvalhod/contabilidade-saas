package contabilidade.saas.demo.expense;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import contabilidade.saas.demo.expense.entity.Expense;
import contabilidade.saas.demo.expense.entity.ExpenseCategory;
import contabilidade.saas.demo.expense.repository.ExpenseRepository;
import contabilidade.saas.demo.security.JwtService;
import contabilidade.saas.demo.user.entity.User;
import contabilidade.saas.demo.user.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ExpenseIntegrationTests {
    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private ExpenseRepository expenseRepository;
    @Autowired private JwtService jwtService;

    @BeforeEach
    void cleanDatabase() {
        expenseRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void createsExpenseWithCsrfAndRejectsInvalidAmount() throws Exception {
        User user = userRepository.save(new User("Lucas", "lucas@example.com", "hash"));
        String token = jwtService.generateToken(user.getId());

        mockMvc.perform(post("/api/expenses")
                        .cookie(new jakarta.servlet.http.Cookie("token", token))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"category":"Moradia","description":"Aluguel","amount":1200.50,"expenseDate":"2026-05-10"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.category").value("Moradia"))
                .andExpect(jsonPath("$.amount").value(1200.50));

        mockMvc.perform(post("/api/expenses")
                        .cookie(new jakarta.servlet.http.Cookie("token", token))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"category":"Moradia","description":"Invalido","amount":0,"expenseDate":"2026-05-10"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void requiresCsrfAndKeepsExpensesAndDashboardIsolatedByUser() throws Exception {
        User owner = userRepository.save(new User("Owner", "owner@example.com", "hash"));
        User other = userRepository.save(new User("Other", "other@example.com", "hash"));
        expenseRepository.save(new Expense(owner, ExpenseCategory.MORADIA, "Aluguel", new BigDecimal("1000.00"), LocalDate.of(2026, 5, 1)));
        expenseRepository.save(new Expense(owner, ExpenseCategory.ALIMENTACAO, "Mercado", new BigDecimal("250.50"), LocalDate.of(2026, 6, 5)));
        expenseRepository.save(new Expense(other, ExpenseCategory.MORADIA, "Outro", new BigDecimal("9999.99"), LocalDate.of(2026, 5, 1)));
        String token = jwtService.generateToken(owner.getId());

        mockMvc.perform(post("/api/expenses")
                        .cookie(new jakarta.servlet.http.Cookie("token", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"category\":\"Lazer\",\"description\":\"Cinema\",\"amount\":30,\"expenseDate\":\"2026-05-20\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/expenses/dashboard?from=2026-05&to=2026-06")
                        .cookie(new jakarta.servlet.http.Cookie("token", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.monthlyExpenses[0].month").value("maio"))
                .andExpect(jsonPath("$.monthlyExpenses[0].amount").value(1000.00))
                .andExpect(jsonPath("$.monthlyExpenses[1].month").value("junho"))
                .andExpect(jsonPath("$.monthlyExpenses[1].amount").value(250.50))
                .andExpect(jsonPath("$.categories[0].category").value("Moradia"))
                .andExpect(jsonPath("$.categories[0].amount").value(1000.00));

        mockMvc.perform(get("/api/expenses")
                        .param("category", "Moradia")
                        .cookie(new jakarta.servlet.http.Cookie("token", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void capsPageSizeAndRestrictsSortFields() throws Exception {
        User user = userRepository.save(new User("Lucas", "lucas@example.com", "hash"));
        for (int amount = 1; amount <= 101; amount++) {
            expenseRepository.save(new Expense(
                    user,
                    ExpenseCategory.MORADIA,
                    "Despesa " + amount,
                    BigDecimal.valueOf(amount),
                    LocalDate.of(2026, 5, 1)));
        }
        String token = jwtService.generateToken(user.getId());

        mockMvc.perform(get("/api/expenses")
                        .param("size", "10000")
                        .param("sort", "amount,asc")
                        .cookie(new jakarta.servlet.http.Cookie("token", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(100))
                .andExpect(jsonPath("$.numberOfElements").value(100))
                .andExpect(jsonPath("$.content[0].amount").value(1.0));

        mockMvc.perform(get("/api/expenses")
                        .param("sort", "untrustedField,asc")
                        .cookie(new jakarta.servlet.http.Cookie("token", token)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void limitsDashboardToTwentyFourInclusiveMonths() throws Exception {
        User user = userRepository.save(new User("Lucas", "lucas@example.com", "hash"));
        String token = jwtService.generateToken(user.getId());
        jakarta.servlet.http.Cookie authCookie = new jakarta.servlet.http.Cookie("token", token);

        mockMvc.perform(get("/api/expenses/dashboard?from=2026-01&to=2027-12")
                        .cookie(authCookie))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/expenses/dashboard?from=2026-01&to=2028-01")
                        .cookie(authCookie))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsExpensePostWhenCsrfTokenIsMissingInvalidOrUsesWrongHeader() throws Exception {
        User user = userRepository.save(new User("Lucas", "lucas@example.com", "hash"));
        String token = jwtService.generateToken(user.getId());
        String payload =
                "{\"category\":\"Lazer\",\"description\":\"Cinema\",\"amount\":30,\"expenseDate\":\"2026-05-20\"}";

        mockMvc.perform(post("/api/expenses")
                        .cookie(new jakarta.servlet.http.Cookie("token", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/expenses")
                        .cookie(new jakarta.servlet.http.Cookie("token", token))
                        .cookie(new jakarta.servlet.http.Cookie("XSRF-TOKEN", "csrf-cookie-token"))
                        .header("X-XSRF-TOKEN", "invalid-header-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/expenses")
                        .cookie(new jakarta.servlet.http.Cookie("token", token))
                        .header("X-CSRF-TOKEN", "csrf-token-in-wrong-header")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isForbidden());
    }

}
