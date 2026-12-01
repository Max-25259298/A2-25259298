import java.util.Comparator;

/**
 * Alternative ordering for guests: name first, then party label for ties.
 *
 * <p>This ordering deliberately ignores age, so it cannot reuse the
 * {@link Comparable} rule baked into {@link GuestVisitor}. A standalone
 * {@link Comparator} supplies this second arrangement instead.</p>
 */
public class NameThenGroupSizeComparator implements Comparator<GuestVisitor> {

    /**
     * Compares two guests by name, breaking ties on the party label.
     *
     * @param first  first guest
     * @param second second guest
     * @return negative, zero or positive for name-then-party order
     */
    @Override
    public int compare(GuestVisitor first, GuestVisitor second) {
        int nameGap = first.getFullName().compareToIgnoreCase(second.getFullName());
        if (nameGap != 0) {
            return nameGap;
        }
        return first.getParty().compareTo(second.getParty());
    }
}
