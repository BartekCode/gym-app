package pl.fitness.application.port.in;

import pl.fitness.domain.model.client.Client;
import pl.fitness.domain.model.employee.Employee;

public interface AuthUseCase {
    Client loginClient(String email, String password);
    Employee loginEmployee(long id, String password);
}
