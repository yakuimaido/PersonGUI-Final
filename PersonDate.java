/*
yakuimaido
Date Validation
*/
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;

/** PersonDate class with date validation. */
public class PersonDate implements Comparable<PersonDate>, java.io.Serializable {
    private static final long serialVersionUID = 1L;
    public static final boolean FORMAT_US = true;
    public static final boolean FORMAT_EURO = false;
    public static final boolean STYLE_NUMBERS = true;
    public static final boolean STYLE_NAMES = false;
    public static final boolean SHOW_DAY_NAME = true;
    public static final boolean HIDE_DAY_NAME = false;

    private int dayOfMonth;
    private int monthOfYear;
    private int year;
    private GregorianCalendar gc;
    private boolean dateFormat = FORMAT_US;
    private boolean dateStyle = STYLE_NUMBERS;
    private boolean dateDayName = SHOW_DAY_NAME;

    public PersonDate() {
        this(new GregorianCalendar());
    }

    // IMPORTANT: The UML requires DAY, MONTH, YEAR (not month, day, year).
    public PersonDate(int day, int month, int year) {
        this(new GregorianCalendar(year, month - 1, 1));
        gc.setLenient(true);
        gc.set(Calendar.DAY_OF_MONTH, day);
        if (!validDate(day, month, year)) {
            throw new InvalidDateException("Invalid date: " + month + "/" + day + "/" + year);
        }
        syncFields();
    }

    public PersonDate(GregorianCalendar calendar) {
        if (calendar == null) {
            throw new IllegalArgumentException("Calendar cannot be null");
        }
        gc = (GregorianCalendar) calendar.clone(); // avoid sharing mutable state
        gc.setLenient(true);
        syncFields();
    }

    public PersonDate(PersonDate d) {
        this(d.gc);
        dateFormat = d.dateFormat;
        dateStyle = d.dateStyle;
        dateDayName = d.dateDayName;
    }

    // The calendar changes an invalid date to a valid one.
    // Compare it to the original date to see whether it changed.
    private boolean validDate(int day, int month, int year) {
        return gc.get(Calendar.DAY_OF_MONTH) == day &&
               gc.get(Calendar.MONTH) + 1 == month &&
               gc.get(Calendar.YEAR) == year;
    }

    private void syncFields() {
        dayOfMonth = gc.get(Calendar.DAY_OF_MONTH);
        monthOfYear = gc.get(Calendar.MONTH) + 1;
        year = gc.get(Calendar.YEAR);
    }

    public int getDayofMonth() { return dayOfMonth; }
    public String getDayName() {
        return gc.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, Locale.ENGLISH);
    }
    public int getMonthNumber() { return monthOfYear; }
    public String getMonthName() {
        return gc.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.ENGLISH);
    }
    public int getYear() { return year; }

    public void setDateFormat(boolean df) { dateFormat = df; }
    public void setStyleFormat(boolean sf) { dateStyle = sf; }
    public void setDayName(boolean nf) { dateDayName = nf; }

    public int getDifferenceInYears() {
        return getDifferenceInYears(new PersonDate());
    }

    // Number of full calendar years between the dates (absolute difference).
    public int getDifferenceInYears(PersonDate d) {
        if (d == null) throw new IllegalArgumentException("Date cannot be null");
        PersonDate earlier = this;
        PersonDate later = d;
        if (compareYMD(earlier, later) > 0) {
            earlier = d;
            later = this;
        }
        int years = later.year - earlier.year;
        if (later.monthOfYear < earlier.monthOfYear ||
            (later.monthOfYear == earlier.monthOfYear && later.dayOfMonth < earlier.dayOfMonth)) {
            years--;
        }
        return years;
    }

    private static int compareYMD(PersonDate a, PersonDate b) {
        if (a.year != b.year) return Integer.compare(a.year, b.year);
        if (a.monthOfYear != b.monthOfYear)
            return Integer.compare(a.monthOfYear, b.monthOfYear);
        return Integer.compare(a.dayOfMonth, b.dayOfMonth);
    }

    // Compare year, month, then day for Unit 7 sorting.
    public int compareTo(PersonDate other) {
        return compareYMD(this, other);
    }

    public boolean equals(PersonDate dob) {
        return dob != null && dayOfMonth == dob.dayOfMonth &&
               monthOfYear == dob.monthOfYear && year == dob.year;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof PersonDate && equals((PersonDate) obj);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(dayOfMonth, monthOfYear, year);
    }

    @Override
    public String toString() {
        String date;
        if (dateStyle == STYLE_NUMBERS) {
            date = dateFormat == FORMAT_US
                ? String.format(Locale.US, "%02d/%02d/%04d", monthOfYear, dayOfMonth, year)
                : String.format(Locale.US, "%02d/%02d/%04d", dayOfMonth, monthOfYear, year);
        } else {
            date = dateFormat == FORMAT_US
                ? getMonthName() + " " + dayOfMonth + ", " + year
                : dayOfMonth + " " + getMonthName() + " " + year;
        }
        return dateDayName == SHOW_DAY_NAME ? getDayName() + ", " + date : date;
    }
}
