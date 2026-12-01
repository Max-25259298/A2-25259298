/**
 * A guest who visits the attractions during the day.
 *
 * <p>A guest carries a numeric guest number, a name, an age and the kind of
 * party they arrived in (Solo, Couple, Family or Group). The class implements
 * {@link Comparable} so a list of guests can be sorted by age directly. Two
 * entries count as the same person when their guest numbers match, which lets
 * the park deduplicate repeat guests later on.</p>
 */
public class GuestVisitor implements Comparable<GuestVisitor> {

    /** Guest number, digits only, for example "501". */
    private final String guestNo;

    /** Guest's full name. */
    private final String fullName;

    /** Age in whole years. */
    private final int years;

    /** Party label: Solo, Couple, Family or Group. */
    private final String party;

    /**
     * Builds a guest after validating the details.
     *
     * @param guestNo digits-only guest number
     * @param fullName guest name; cannot be blank
     * @param years age; accepted between 0 and 120
     * @param party party label; cannot be blank
     * @throws IllegalArgumentException if any field fails validation
     */
    public GuestVisitor(String guestNo, String fullName, int years, String party) {
        if (guestNo == null || !digitsOnly(guestNo)) {
            throw new IllegalArgumentException("Guest number must be digits only.");
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Guest name cannot be blank.");
        }
        if (years < 0 || years > 120) {
            throw new IllegalArgumentException("Guest age must lie between 0 and 120.");
        }
        if (party == null || party.trim().isEmpty()) {
            throw new IllegalArgumentException("Party label cannot be blank.");
        }
        this.guestNo = guestNo.trim();
        this.fullName = fullName.trim();
        this.years = years;
        this.party = party.trim();
    }

    /**
     * Builds a guest whose party defaults to "Solo".
     *
     * @param guestNo digits-only guest number
     * @param fullName guest name
     * @param years age in years
     */
    public GuestVisitor(String guestNo, String fullName, int years) {
        this(guestNo, fullName, years, "Solo");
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

    /** @return the guest number */
    public String getGuestNo() {
        return guestNo;
    }

    /** @return the guest's full name */
    public String getFullName() {
        return fullName;
    }

    /** @return age in years */
    public int getYears() {
        return years;
    }

    /** @return the party label */
    public String getParty() {
        return party;
    }

    /**
     * Orders guests by age, youngest first; equal ages are settled by guest
     * number so the order never flips between runs.
     *
     * @param other guest to compare against
     * @return negative, zero or positive for younger, same age or older
     */
    @Override
    public int compareTo(GuestVisitor other) {
        int ageGap = Integer.compare(this.years, other.years);
        if (ageGap != 0) {
            return ageGap;
        }
        return this.guestNo.compareTo(other.guestNo);
    }

    /**
     * Two entries match when their guest numbers agree.
     *
     * @param o object to compare with
     * @return {@code true} if both carry the same guest number
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || !(o instanceof GuestVisitor)) {
            return false;
        }
        GuestVisitor other = (GuestVisitor) o;
        return this.guestNo.equals(other.guestNo);
    }

    /** @return hash code built from the guest number */
    @Override
    public int hashCode() {
        return guestNo.hashCode();
    }

    /** @return readable one-line summary of the guest */
    @Override
    public String toString() {
        return "Guest[" + guestNo + "] " + fullName
                + ", age " + years + ", " + party;
    }
}
