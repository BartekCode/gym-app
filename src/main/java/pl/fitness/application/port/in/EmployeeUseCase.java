package pl.fitness.application.port.in;

import pl.fitness.application.dto.RegisterEmployee;

public interface EmployeeUseCase {
    long register(RegisterEmployee command);
}
