package euromoon;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class Personnel {

    private String role;
    private String firstName;
    private String lastName;
    private String nationalId;
    private LocalDate birthDate;

    private List<String> certifications = new ArrayList<>();

    public Personnel(String role, String firstName, String lastName, String nationalId, LocalDate birthDate) {
        this.role = role;
        this.firstName = firstName;
        this.lastName = lastName;
        this.nationalId = nationalId;
        this.birthDate = birthDate;
    }

    public String getRole() { return role; }
    public List<String> getCertifications() { return certifications; }

    public void addCertification(String cert) {
        certifications.add(cert);
    }

    @Override
    public String toString() {
        return role + ": " + firstName + " " + lastName + " | Certs: " + certifications;
    }
}
