/*
yakuimaido
Person Classes
*/
public class RegisteredPerson extends Person {

    private static final long serialVersionUID = 1141216710251295308L;

    private String governmentID;

    public RegisteredPerson(String firstName, String lastName, String governmentID) {

        super(firstName, lastName);
        this.governmentID = governmentID;
    }

    public RegisteredPerson(Person person, String governmentID) {

        super(person.getFirstName(), person.getLastName());
        this.governmentID = governmentID;
    }

    public RegisteredPerson(String firstName, String lastName, PersonDate birthDate, String governmentID) {
        super(firstName, lastName, birthDate);
        this.governmentID = governmentID;
    }

    public RegisteredPerson(Person person, String governmentID, PersonDate birthDate) {
        super(person.getFirstName(), person.getLastName(), birthDate);
        this.governmentID = governmentID;
    }

    public String getGovernmentID() {
        return governmentID;
    }

    public String toString() {
        return super.toString() + " (Government ID: " + governmentID + ")";
    }
}
