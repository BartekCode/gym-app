package pl.fitness.application.service;

import pl.fitness.application.port.in.AuthUseCase;
import pl.fitness.application.port.out.ClientRepository;
import pl.fitness.application.port.out.EmployeeRepository;
import pl.fitness.domain.exception.ClientNotFoundException;
import pl.fitness.domain.exception.EmployeeNotFoundException;
import pl.fitness.domain.model.client.Client;
import pl.fitness.domain.model.client.ClientStatus;
import pl.fitness.domain.model.employee.Employee;

public class AuthService implements AuthUseCase {
    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;


    public AuthService(ClientRepository clientRepository, EmployeeRepository employeeRepository) {
        this.clientRepository = clientRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public Client loginClient(String email, String password) {
        String normalizedEmail = email
                .strip()
                .toLowerCase();

        Client client = clientRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ClientNotFoundException("Nieprawidłowe dane logowania"));

        if (!client.getPassword().equals(password)) {
            throw new IllegalArgumentException("Nieprawidłowe dane logowania");
        }

        if (client.getClientStatus() == ClientStatus.BLOCKED) {
            throw new IllegalStateException("Konto jest zablokowane");
        }

        return client;
    }

    @Override
    public Employee loginEmployee(long id, String password) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Nieprawidłowe dane logowania"));

        if (!employee.getPassword().equals(password)) {
            throw new IllegalArgumentException("Nieprawidłowe dane logowania");
        }

        return employee;
    }
}
