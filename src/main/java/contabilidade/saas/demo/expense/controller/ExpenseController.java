package contabilidade.saas.demo.expense.controller;

import contabilidade.saas.demo.expense.dto.ExpenseDashboardResponse;
import contabilidade.saas.demo.expense.dto.ExpenseRequest;
import contabilidade.saas.demo.expense.dto.ExpenseResponse;
import contabilidade.saas.demo.expense.service.ExpenseService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {
    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) { this.expenseService = expenseService; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponse create(@AuthenticationPrincipal UUID userId, @Valid @RequestBody ExpenseRequest request) {
        return expenseService.create(userId, request);
    }

    @GetMapping
    public Page<ExpenseResponse> list(@AuthenticationPrincipal UUID userId,
                                     @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                     @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                     @RequestParam(required = false) String category,
                                     @PageableDefault(
                                             size = 20,
                                             sort = {"expenseDate", "createdAt", "id"},
                                             direction = Sort.Direction.DESC)
                                     Pageable pageable) {
        return expenseService.list(userId, from, to, category, pageable);
    }

    @GetMapping("/{id}")
    public ExpenseResponse find(@AuthenticationPrincipal UUID userId, @PathVariable UUID id) {
        return expenseService.find(userId, id);
    }

    @PutMapping("/{id}")
    public ExpenseResponse update(@AuthenticationPrincipal UUID userId, @PathVariable UUID id,
                                  @Valid @RequestBody ExpenseRequest request) {
        return expenseService.update(userId, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal UUID userId, @PathVariable UUID id) {
        expenseService.delete(userId, id);
    }

    @GetMapping("/dashboard")
    public ExpenseDashboardResponse dashboard(@AuthenticationPrincipal UUID userId,
                                              @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth from,
                                              @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth to) {
        return expenseService.dashboard(userId, from, to);
    }
}
