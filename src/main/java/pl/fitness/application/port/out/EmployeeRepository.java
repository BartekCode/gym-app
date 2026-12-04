package pl.fitness.application.port.out;

import pl.fitness.domain.model.employee.Employee;

import java.util.Optional;

public interface EmployeeRepository {
    Employee save(Employee employee);

    Optional<Employee> findById(long id);

    boolean existsByEmail(String email);
}
