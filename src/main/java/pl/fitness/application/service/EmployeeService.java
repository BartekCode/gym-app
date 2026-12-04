package pl.fitness.application.service;

import pl.fitness.application.dto.RegisterEmployee;
import pl.fitness.application.port.in.EmployeeUseCase;
import pl.fitness.application.port.out.EmployeeRepository;
import pl.fitness.domain.model.employee.Employee;

public class EmployeeService implements EmployeeUseCase {
    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public Long register(RegisterEmployee command) {

        String email = command.email()
                .strip()
                .toLowerCase();

        if (employeeRepository.existsByEmail(email)) {
            throw new IllegalStateException("Pracownik o podanym adresie email już istnieje");
        }

        Employee employee = new Employee(
                command.firstName(),
                command.lastName(),
                email,
                command.password()
        );

        Employee savedEmployee = employeeRepository.save(employee);

        return savedEmployee.getId();
    }
}
