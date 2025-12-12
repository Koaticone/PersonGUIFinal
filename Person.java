import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Person implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String firstName;
    protected String lastName;
    protected List<Person> children;

    public Person(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName  = lastName;
        this.children  = new ArrayList<>();
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public List<Person> getChildren() {
        return children;
    }

    public void addChild(Person child) {
        if (child != null) {
            children.add(child);
        }
    }

    @Override
    public String toString() {
        return "Person: " + firstName + " " + lastName;
    }
}
