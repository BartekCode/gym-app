package pl.fitness.domain.model.employee;

import pl.fitness.domain.model.Person;

public class Employee extends Person {

    protected Employee(String firstName, String lastName, String email, String password) {
        super(firstName, lastName, email, password);
    }
}
