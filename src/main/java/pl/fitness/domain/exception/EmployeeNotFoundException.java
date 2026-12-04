package pl.fitness.domain.exception;

public class EmployeeNotFoundException extends IllegalArgumentException {

    public EmployeeNotFoundException(String message) {
        super(message);
    }
}
