package pl.fitness.application.port.in;

import pl.fitness.application.dto.RegisterEmployee;

public interface EmployeeUseCase {
    int register(RegisterEmployee registerEmployee);
}
