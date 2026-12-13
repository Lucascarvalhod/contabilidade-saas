package contabilidade.saas.demo.expense.exception;

public class InvalidExpensePeriodException extends RuntimeException {
    public InvalidExpensePeriodException() { super("The period is invalid"); }
}
