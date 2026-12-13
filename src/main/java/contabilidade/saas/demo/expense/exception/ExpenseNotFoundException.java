package contabilidade.saas.demo.expense.exception;

public class ExpenseNotFoundException extends RuntimeException {
    public ExpenseNotFoundException() { super("Expense not found"); }
}
