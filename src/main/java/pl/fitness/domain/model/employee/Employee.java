package pl.fitness.domain.model.employee;

import pl.fitness.domain.model.Person;

public class Employee extends Person {

    private final Long id;

    public Employee(
            String firstName,
            String lastName,
            String email,
            String password
    ) {
        this(firstName, lastName, email, password, null);
    }

    public Employee(
            String firstName,
            String lastName,
            String email,
            String password,
            Long id
    ) {
        super(firstName, lastName, email, password);
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
