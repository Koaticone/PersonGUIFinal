import java.io.Serializable;
import java.util.GregorianCalendar;

public class OCCCDate implements Serializable {
    private static final long serialVersionUID = 1L;

    private int month;
    private int day;
    private int year;

    public OCCCDate(int month, int day, int year) throws OCCCDateException {
        validate(month, day, year);
        this.month = month;
        this.day   = day;
        this.year  = year;
    }

    private void validate(int month, int day, int year) throws OCCCDateException {
        try {
            GregorianCalendar cal = new GregorianCalendar();
            cal.setLenient(false);
            cal.set(year, month - 1, day); // months 0-11
            cal.getTime(); // force validation

            int gm = cal.get(GregorianCalendar.MONTH) + 1;
            int gd = cal.get(GregorianCalendar.DAY_OF_MONTH);
            int gy = cal.get(GregorianCalendar.YEAR);

            if (gm != month || gd != day || gy != year) {
                throw new OCCCDateException("Input date does not match GregorianCalendar.");
            }
        } catch (Exception e) {
            throw new OCCCDateException("Invalid date.");
        }
    }

    public int getMonth() {
        return month;
    }

    public int getDay() {
        return day;
    }

    public int getYear() {
        return year;
    }

    @Override
    public String toString() {
        return String.format("%02d/%02d/%04d", month, day, year);
    }
}
