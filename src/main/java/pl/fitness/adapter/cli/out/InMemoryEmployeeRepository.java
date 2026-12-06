package pl.fitness.adapter.cli.out;

import pl.fitness.application.port.out.EmployeeRepository;
import pl.fitness.domain.model.employee.Employee;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryEmployeeRepository implements EmployeeRepository {

    private final Map<Integer, Employee> employees = new HashMap<>();
    private int sequence = 0;

    @Override
    public Employee save(Employee employee) {
        if (employee.getId() == null) {
            employee = new Employee(
                    employee.getFirstName(),
                    employee.getLastName(),
                    employee.getEmail(),
                    employee.getPassword(),
                    ++sequence
            );
        }

        employees.put(employee.getId(), employee);
        return employee;
    }

    @Override
    public Optional<Employee> findById(int id) {
        return Optional.ofNullable(employees.get(id));
    }

    @Override
    public boolean existsByEmail(String email) {
        return employees.values().stream()
                .anyMatch(employee -> employee.getEmail().equals(email));
    }
}
