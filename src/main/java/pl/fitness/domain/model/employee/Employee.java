package pl.fitness.domain.model.employee;

import pl.fitness.domain.model.Person;

public class Employee extends Person {
    private final Integer id;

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
            Integer id
    ) {
        super(firstName, lastName, email, password);
        this.id = id;
    }

    public Integer getId() {
        return id;
    }
}
