package contabilidade.saas.demo.expense.service;

import contabilidade.saas.demo.expense.dto.ExpenseDashboardResponse;
import contabilidade.saas.demo.expense.dto.ExpenseRequest;
import contabilidade.saas.demo.expense.dto.ExpenseResponse;
import contabilidade.saas.demo.expense.entity.Expense;
import contabilidade.saas.demo.expense.exception.ExpenseNotFoundException;
import contabilidade.saas.demo.expense.exception.InvalidExpensePeriodException;
import contabilidade.saas.demo.expense.exception.InvalidExpenseCategoryException;
import contabilidade.saas.demo.expense.entity.ExpenseCategory;
import contabilidade.saas.demo.expense.repository.ExpenseRepository;
import contabilidade.saas.demo.user.entity.User;
import contabilidade.saas.demo.user.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.Comparator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExpenseService {
    private static final Locale BRAZIL = Locale.forLanguageTag("pt-BR");
    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;

    public ExpenseService(ExpenseRepository expenseRepository, UserRepository userRepository) {
        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ExpenseResponse create(UUID userId, ExpenseRequest request) {
        User user = userRepository.findById(userId).orElseThrow(ExpenseNotFoundException::new);
        return ExpenseResponse.from(expenseRepository.save(toEntity(user, request)));
    }

    @Transactional(readOnly = true)
    public Page<ExpenseResponse> list(UUID userId, LocalDate from, LocalDate to, String category,
                                      Pageable pageable) {
        validateDates(from, to);
        return expenseRepository.findUserExpenses(userId, from, to, parseCategory(category), pageable).map(ExpenseResponse::from);
    }

    @Transactional(readOnly = true)
    public ExpenseResponse find(UUID userId, UUID expenseId) {
        return ExpenseResponse.from(findEntity(userId, expenseId));
    }

    @Transactional
    public ExpenseResponse update(UUID userId, UUID expenseId, ExpenseRequest request) {
        Expense expense = findEntity(userId, expenseId);
        expense.update(request.category(), request.description(), request.amount(), request.expenseDate());
        return ExpenseResponse.from(expense);
    }

    @Transactional
    public void delete(UUID userId, UUID expenseId) {
        expenseRepository.delete(findEntity(userId, expenseId));
    }

    @Transactional(readOnly = true)
    public ExpenseDashboardResponse dashboard(UUID userId, YearMonth from, YearMonth to) {
        if (from == null || to == null || from.isAfter(to)) {
            throw new InvalidExpensePeriodException();
        }
        LocalDate start = from.atDay(1);
        LocalDate end = to.atEndOfMonth();
        List<ExpenseDashboardResponse.MonthlyExpense> monthly = expenseRepository.sumByMonth(userId, start, end).stream()
                .map(row -> new ExpenseDashboardResponse.MonthlyExpense(
                        Month.of(((Number) row[1]).intValue()).getDisplayName(TextStyle.FULL, BRAZIL),
                        ((Number) row[0]).intValue(), ((Number) row[1]).intValue(), (BigDecimal) row[2]))
                .toList();
        List<ExpenseDashboardResponse.CategoryExpense> categories = expenseRepository.sumByCategory(userId, start, end).stream()
                .map(row -> new ExpenseDashboardResponse.CategoryExpense((contabilidade.saas.demo.expense.entity.ExpenseCategory) row[0], (BigDecimal) row[1]))
                .sorted(Comparator.comparing(category -> category.category().ordinal()))
                .toList();
        return new ExpenseDashboardResponse(monthly, categories);
    }

    private Expense findEntity(UUID userId, UUID expenseId) {
        return expenseRepository.findByIdAndUserId(expenseId, userId).orElseThrow(ExpenseNotFoundException::new);
    }

    private Expense toEntity(User user, ExpenseRequest request) {
        return new Expense(user, request.category(), request.description(), request.amount(), request.expenseDate());
    }

    private void validateDates(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new InvalidExpensePeriodException();
        }
    }

    private ExpenseCategory parseCategory(String category) {
        if (category == null) {
            return null;
        }
        try {
            return ExpenseCategory.fromValue(category);
        } catch (IllegalArgumentException exception) {
            throw new InvalidExpenseCategoryException();
        }
    }
}
