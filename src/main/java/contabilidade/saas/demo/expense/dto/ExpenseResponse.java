package contabilidade.saas.demo.expense.dto;

import contabilidade.saas.demo.expense.entity.Expense;
import contabilidade.saas.demo.expense.entity.ExpenseCategory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ExpenseResponse(UUID id, ExpenseCategory category, String description, BigDecimal amount,
                              LocalDate expenseDate) {
    public static ExpenseResponse from(Expense expense) {
        return new ExpenseResponse(expense.getId(), expense.getCategory(), expense.getDescription(),
                expense.getAmount(), expense.getExpenseDate());
    }
}
