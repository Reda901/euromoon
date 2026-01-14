package euromoon;

import java.time.LocalDate;

public class Passenger {

    private String firstName;
    private String lastName;
    private String nationalId; // we bewaren als 11 cijfers (na cleanup)
    private LocalDate birthDate;

    public Passenger(String firstName, String lastName, String nationalId, LocalDate birthDate) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.nationalId = nationalId;
        this.birthDate = birthDate;
    }

    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getNationalId() { return nationalId; }
    public LocalDate getBirthDate() { return birthDate; }

    @Override
    public String toString() {
        return firstName + " " + lastName + " (" + nationalId + ")";
    }
}
