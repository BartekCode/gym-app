package pl.fitness.domain.model;

public abstract class Person {
  private String firstName;
  private String lastName;
  private String email;
  private String password;

    protected Person(String firstName, String lastName, String email, String password) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void updateDetails(
            String firstName,
            String lastName,
            String email) {

        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("Imię jest wymagane");
        }

        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Nazwisko jest wymagane");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email jest wymagany");
        }

        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }
}
