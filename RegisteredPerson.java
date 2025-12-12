public class RegisteredPerson extends Person {
    private static final long serialVersionUID = 1L;

    private String registrationId;

    public RegisteredPerson(String firstName, String lastName, String registrationId) {
        super(firstName, lastName);
        this.registrationId = registrationId;
    }

    public String getRegistrationId() {
        return registrationId;
    }

    @Override
    public String toString() {
        return "RegisteredPerson: " + firstName + " " + lastName +
                (registrationId != null && !registrationId.isEmpty()
                        ? " (RegID: " + registrationId + ")"
                        : "");
    }
}
