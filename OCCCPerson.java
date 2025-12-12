public class OCCCPerson extends RegisteredPerson {
    private static final long serialVersionUID = 1L;

    private OCCCDate enrollmentDate;

    public OCCCPerson(String firstName, String lastName,
                      String registrationId, OCCCDate enrollmentDate) {
        super(firstName, lastName, registrationId);
        this.enrollmentDate = enrollmentDate;
    }

    public OCCCDate getEnrollmentDate() {
        return enrollmentDate;
    }

    @Override
    public String toString() {
        return "OCCCPerson: " + firstName + " " + lastName +
                " (RegID: " + (getRegistrationId() == null ? "" : getRegistrationId()) + ")" +
                (enrollmentDate != null ? " Enrolled: " + enrollmentDate.toString() : "");
    }
}
