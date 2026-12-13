package contabilidade.saas.demo.expense.exception;

public class InvalidExpenseCategoryException extends RuntimeException {
    public InvalidExpenseCategoryException() { super("The expense category is invalid"); }
}
