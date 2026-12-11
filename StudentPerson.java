/*
yakuimaido
Person Classes
*/
public class StudentPerson extends RegisteredPerson {

    private static final long serialVersionUID = -1409677252096056043L;

    private String studentID;

    public StudentPerson(String firstName, String lastName, String governmentID, String studentID) {

        super(firstName, lastName, governmentID);
        this.studentID = studentID;
    }

    public StudentPerson(RegisteredPerson person, String studentID) {

        super(person.getFirstName(), person.getLastName(), person.getGovernmentID());
        this.studentID = studentID;
    }

    public StudentPerson(String firstName, String lastName, PersonDate birthDate,
                      String governmentID, String studentID) {
        super(firstName, lastName, birthDate, governmentID);
        this.studentID = studentID;
    }

    public StudentPerson(RegisteredPerson person, String studentID, PersonDate birthDate) {
        super(person, person.getGovernmentID(), birthDate);
        this.studentID = studentID;
    }

    public String getStudentID() {
        return studentID;
    }

    public String toString() {
        return super.toString() + " (Student ID: " + studentID + ")";
    }
}
