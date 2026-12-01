/**
 * A member of the park's operations crew.
 *
 * <p>Each crew member carries a numeric staff number, a full name, an age and
 * a job rank such as engineer or entertainer. The fields are held privately;
 * callers reach them only through the accessors below, and every mutating path
 * re-validates the value, so a crew object cannot be left holding nonsense
 * data.</p>
 */
public class Worker {

    /** Staff number, digits only, for example "101". */
    private final String staffNo;

    /** Person's full name. */
    private String fullName;

    /** Age in whole years. */
    private int years;

    /** Job rank or role label, for example "Senior Engineer". */
    private final String jobRank;

    /**
     * Builds a crew member after checking every field.
     *
     * @param staffNo digits-only staff number
     * @param fullName person's name; cannot be blank
     * @param years age; accepted between 16 and 100
     * @param jobRank role label; cannot be blank
     * @throws IllegalArgumentException if any field fails validation
     */
    public Worker(String staffNo, String fullName, int years, String jobRank) {
        if (staffNo == null || !digitsOnly(staffNo)) {
            throw new IllegalArgumentException("Staff number must be digits only.");
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Crew member name cannot be blank.");
        }
        if (years < 16 || years > 100) {
            throw new IllegalArgumentException("Crew age must lie between 16 and 100.");
        }
        if (jobRank == null || jobRank.trim().isEmpty()) {
            throw new IllegalArgumentException("Job rank cannot be blank.");
        }
        this.staffNo = staffNo.trim();
        this.fullName = fullName.trim();
        this.years = years;
        this.jobRank = jobRank.trim();
    }

    /**
     * Builds a crew member whose rank defaults to "Trainee".
     *
     * @param staffNo digits-only staff number
     * @param fullName person's name
     * @param years age in years
     */
    public Worker(String staffNo, String fullName, int years) {
        this(staffNo, fullName, years, "Trainee");
    }

    /**
     * Tests whether a string contains digits only.
     *
     * @param text value to inspect
     * @return {@code true} when every character is a digit and it is not empty
     */
    private static boolean digitsOnly(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /** @return the staff number */
    public String getStaffNo() {
        return staffNo;
    }

    /** @return the person's full name */
    public String getFullName() {
        return fullName;
    }

    /**
     * Replaces the name after a blank check.
     *
     * @param fullName new name; cannot be blank
     */
    public void rename(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Crew member name cannot be blank.");
        }
        this.fullName = fullName.trim();
    }

    /** @return age in years */
    public int getYears() {
        return years;
    }

    /**
     * Replaces the age after a range check.
     *
     * @param years new age; between 16 and 100
     */
    public void changeYears(int years) {
        if (years < 16 || years > 100) {
            throw new IllegalArgumentException("Crew age must lie between 16 and 100.");
        }
        this.years = years;
    }

    /** @return the job rank */
    public String getJobRank() {
        return jobRank;
    }

    /**
     * Runs an inspection over any object that follows the {@link Inspectable}
     * contract. The object is locked first, its state is noted while closed,
     * the inspector's comment is saved, and the object is unlocked again. The
     * same routine serves a coaster and a restroom because both implement the
     * interface.
     *
     * @param item object to inspect
     * @param note inspector's written outcome
     * @return a status line summarising the inspection
     */
    public String conductInspection(Inspectable item, String note) {
        if (item == null) {
            return "[!] " + fullName + " inspection skipped: no item was supplied.";
        }
        item.lockForInspection();
        String phase = item.isUnderInspection() ? "locked" : "open";
        item.saveInspectionNote(note);
        item.unlockAfterInspection();
        return "[OK] " + fullName + " finished the inspection (" + phase
                + " during check). Note: " + note + ".";
    }

    /**
     * Two crew entries match when their staff numbers agree.
     *
     * @param o object to compare with
     * @return {@code true} if both carry the same staff number
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || !(o instanceof Worker)) {
            return false;
        }
        Worker other = (Worker) o;
        return this.staffNo.equals(other.staffNo);
    }

    /** @return hash code built from the staff number */
    @Override
    public int hashCode() {
        return staffNo.hashCode();
    }

    /** @return readable one-line summary of the crew member */
    @Override
    public String toString() {
        return "Worker[" + staffNo + "] " + fullName
                + ", age " + years + ", rank " + jobRank;
    }
}
