package hospital.model;

import java.time.LocalDate;
import java.time.Period;

/** Abstract base for anyone with personal details (Patient now, Doctor later). */
public abstract class Person {
    private final String name;
    private final String phone;
    private final String address;
    private final LocalDate dateOfBirth;

    protected Person(String name, String phone, String address, LocalDate dateOfBirth) {
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
    }

    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public int getAge() { return Period.between(dateOfBirth, LocalDate.now()).getYears(); }
}
