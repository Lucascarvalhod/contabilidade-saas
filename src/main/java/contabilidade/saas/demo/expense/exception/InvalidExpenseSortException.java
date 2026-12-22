package contabilidade.saas.demo.expense.exception;

public class InvalidExpenseSortException extends RuntimeException {
    public InvalidExpenseSortException() {
        super("The requested sort field is not supported");
    }
}
