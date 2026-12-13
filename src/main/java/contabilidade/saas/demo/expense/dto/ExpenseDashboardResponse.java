package contabilidade.saas.demo.expense.dto;

import contabilidade.saas.demo.expense.entity.ExpenseCategory;
import java.math.BigDecimal;
import java.util.List;

public record ExpenseDashboardResponse(List<MonthlyExpense> monthlyExpenses, List<CategoryExpense> categories) {
    public record MonthlyExpense(String month, int year, int monthNumber, BigDecimal amount) {}
    public record CategoryExpense(ExpenseCategory category, BigDecimal amount) {}
}
