/*
yakuimaido
Person Classes
*/
public class Person implements java.io.Serializable {

    private static final long serialVersionUID = 1080870566116174265L;

    private String firstName;
    private String lastName;
    private PersonDate birthDate;

    public Person(String firstName, String lastName) {

        this.firstName = firstName;
        this.lastName = lastName;
    }

    public Person(String firstName, String lastName, PersonDate birthDate) {
        this(firstName, lastName);
        this.birthDate = birthDate;
    }

    public PersonDate getBirthDate() {
        return birthDate;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String toString() {
        String result = firstName + " " + lastName;
        if (birthDate != null) {
            result += " (DOB: " + birthDate + ")";
        }
        return result;
    }
}
