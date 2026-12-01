import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Keeps track of every runnable unit operating in the park.
 *
 * <p>The manager supports four jobs:</p>
 * <ul>
 *     <li>registering units and retrieving one straight from its identifier
 *         in a single map lookup;</li>
 *     <li>reporting how many guests each unit has hosted, counting repeat
 *         visits as another seat;</li>
 *     <li>counting how many <em>distinct</em> guests the park has admitted, so
 *         a repeat guest appears only once; a {@link HashSet} removes the
 *         duplicates, relying on the guest's ID-based equals and hashCode;</li>
 *     <li>holding one park-wide hosted total that stays correct when several
 *         units run at the same time (Part 8).</li>
 * </ul>
 */
public class ParkManager {

    /** Units keyed by identifier for one-step lookup. */
    private final Map<String, AttractionUnit> registry = new HashMap<>();

    /** Park-wide hosted total, updated under synchronization. */
    private int parkTotal;

    /**
     * Adds a unit to the park.
     *
     * @param unit unit to register
     * @return status line for the outcome
     */
    public String registerUnit(AttractionUnit unit) {
        if (unit == null) {
            return "[!] Unit not registered: no unit supplied.";
        }
        if (registry.containsKey(unit.getUnitId())) {
            return "[!] " + unit.getTitle() + " not registered: ID "
                    + unit.getUnitId() + " is already taken.";
        }
        registry.put(unit.getUnitId(), unit);
        return "[OK] Registered " + unit.unitKind() + " \"" + unit.getTitle()
                + "\" (ID " + unit.getUnitId() + ").";
    }

    /**
     * Finds a unit directly by its identifier.
     *
     * @param unitId identifier to look up
     * @return matching unit, or {@code null} when none matches
     */
    public AttractionUnit lookupById(String unitId) {
        if (unitId == null) {
            return null;
        }
        return registry.get(unitId);
    }

    /**
     * Lists all registered units.
     *
     * @return collection of registered units
     */
    public Collection<AttractionUnit> listUnits() {
        return registry.values();
    }

    /** Prints a per-unit report of hosted guest counts. */
    public void printCapacityReport() {
        System.out.println("Hosted guests per unit:");
        if (registry.isEmpty()) {
            System.out.println("  (no units registered)");
            return;
        }
        for (AttractionUnit unit : registry.values()) {
            System.out.println("  - " + unit.unitKind() + " \"" + unit.getTitle()
                    + "\" (ID " + unit.getUnitId() + "): " + unit.visitedTotal() + " guest(s).");
        }
    }

    /**
     * Counts distinct guests admitted across every unit. A guest seen at
     * several units or sessions is counted only once.
     *
     * @return number of distinct admitted guests
     */
    public int uniqueGuestCount() {
        Set<GuestVisitor> unique = new HashSet<>();
        for (AttractionUnit unit : registry.values()) {
            unique.addAll(unit.visitedGuests());
        }
        return unique.size();
    }

    /**
     * Adds the latest session's guests to the park-wide total. Synchronized so
     * concurrent units cannot corrupt the shared counter.
     *
     * @param number guests hosted in the latest session
     */
    public synchronized void addToParkTotal(int number) {
        this.parkTotal += number;
    }

    /**
     * @return park-wide hosted total
     */
    public synchronized int parkTotal() {
        return parkTotal;
    }

    /** Resets the park-wide total to zero before a concurrent run. */
    public synchronized void clearParkTotal() {
        this.parkTotal = 0;
    }
}
