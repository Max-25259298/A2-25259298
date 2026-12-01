import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

/**
 * Common supertype shared by every runnable unit in the park.
 *
 * <p>All units keep the same machinery: an identifier, a display title, a
 * waiting queue, a log of guests already hosted, a crew operator, the maximum
 * guests handled per session, and a count of sessions run. This state and the
 * routine that uses it live here once, so {@link Coaster} and
 * {@link Performance} do not repeat it.</p>
 *
 * <p>The class is {@code abstract}: a generic unit cannot be instantiated on
 * its own. The one thing that differs between the two real kinds is whether a
 * session may start with nobody waiting. Each subclass answers that through
 * {@link #mayRunToEmptySeat()}.</p>
 */
public abstract class AttractionUnit {

    /** Unit identifier, letters and digits, used for park-wide lookup. */
    private final String unitId;

    /** Display title, for example "Dragon Drop". */
    private final String title;

    /** Maximum guests served in one session. */
    private final int batchCapacity;

    /** Crew member running this unit; {@code null} when unassigned. */
    private Worker operator;

    /** Guests waiting, kept in strict arrival order. */
    private final Queue<GuestVisitor> waiting = new ArrayDeque<>();

    /** Guests already hosted; the same guest may appear more than once. */
    private final List<GuestVisitor> history = new ArrayList<>();

    /** Sessions completed so far today. */
    private int runCount;

    /**
     * Builds a unit with its shared core fields.
     *
     * @param unitId letters-and-digits identifier
     * @param title display title; cannot be blank
     * @param batchCapacity guests per session; must be positive
     */
    public AttractionUnit(String unitId, String title, int batchCapacity) {
        if (unitId == null || !codeOk(unitId)) {
            throw new IllegalArgumentException("Unit ID must contain letters or digits only.");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Unit title cannot be blank.");
        }
        if (batchCapacity <= 0) {
            throw new IllegalArgumentException("Batch capacity must be positive.");
        }
        this.unitId = unitId.trim();
        this.title = title.trim();
        this.batchCapacity = batchCapacity;
        this.runCount = 0;
    }

    /**
     * Checks that a code holds only letters and digits.
     *
     * @param code value to inspect
     * @return {@code true} when non-empty and every character is alphanumeric
     */
    private static boolean codeOk(String code) {
        if (code == null || code.isEmpty()) {
            return false;
        }
        for (int i = 0; i < code.length(); i++) {
            if (!Character.isLetterOrDigit(code.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    // -- Operator -------------------------------------------------------

    /**
     * Puts a crew member in charge of this unit.
     *
     * @param worker operator to assign; must not be {@code null}
     * @return status line for the assignment
     */
    public String appointOperator(Worker worker) {
        if (worker == null) {
            return "[!] " + title + " operator not set: no crew member supplied.";
        }
        this.operator = worker;
        return "[OK] " + worker.getFullName() + " (" + worker.getJobRank()
                + ") is now running " + title + ".";
    }

    /**
     * Removes the current operator.
     *
     * @return status line for the removal
     */
    public String releaseOperator() {
        if (operator == null) {
            return "[!] " + title + " has no operator to remove.";
        }
        String removed = operator.getFullName();
        this.operator = null;
        return "[OK] " + removed + " stepped down from " + title + ".";
    }

    // -- Waiting queue (Part 3) -----------------------------------------

    /**
     * Appends a guest to the back of the queue.
     *
     * @param guest guest joining; must not be {@code null}
     * @return status line for the enqueue
     */
    public String enqueueGuest(GuestVisitor guest) {
        if (guest == null) {
            return "[!] " + title + " guest not added: no guest supplied.";
        }
        waiting.offer(guest);
        return "[OK] " + guest.getFullName() + " joined " + title
                + " (" + waiting.size() + " waiting).";
    }

    /**
     * Removes and returns the guest at the front, who goes next.
     *
     * @return next guest, or {@code null} when the queue is empty
     */
    public GuestVisitor dequeueNextGuest() {
        GuestVisitor next = waiting.poll();
        if (next == null) {
            System.out.println("[!] " + title + " queue empty: nobody to serve next.");
            return null;
        }
        System.out.println("[OK] " + next.getFullName() + " is next for " + title + ".");
        return next;
    }

    /** Prints the waiting guests in arrival order. */
    public void printQueue() {
        System.out.println("Queue for " + title + " (" + waiting.size() + " waiting):");
        if (waiting.isEmpty()) {
            System.out.println("  (empty)");
            return;
        }
        int slot = 1;
        for (GuestVisitor guest : waiting) {
            System.out.println("  " + slot + ". " + guest);
            slot++;
        }
    }

    // -- Visit history (Part 4) -----------------------------------------

    /**
     * Records that a guest has been hosted by this unit.
     *
     * @param guest hosted guest; ignored when {@code null}
     */
    public void logVisit(GuestVisitor guest) {
        if (guest != null) {
            history.add(guest);
        }
    }

    /**
     * Checks whether a guest already appears in the history.
     *
     * @param guest guest to look for
     * @return {@code true} if the guest is already recorded
     */
    public boolean hasVisited(GuestVisitor guest) {
        return guest != null && history.contains(guest);
    }

    /**
     * Counts history entries, repeat visits included.
     *
     * @return number of recorded visits
     */
    public int visitedTotal() {
        return history.size();
    }

    /** Prints the history in visit order. */
    public void printHistory() {
        System.out.println("History for " + title + " (" + history.size() + " hosted):");
        printList(history);
    }

    /** Prints the history sorted by guest age. */
    public void printHistoryByAge() {
        List<GuestVisitor> sorted = new ArrayList<>(history);
        Collections.sort(sorted);
        System.out.println("History for " + title + " sorted by age:");
        printList(sorted);
    }

    /** Prints the history sorted by name, then party label. */
    public void printHistoryByNameThenParty() {
        List<GuestVisitor> sorted = new ArrayList<>(history);
        sorted.sort(new NameThenGroupSizeComparator());
        System.out.println("History for " + title + " sorted by name then party:");
        printList(sorted);
    }

    /**
     * Prints every guest in a list, or an empty note.
     *
     * @param list guests to print
     */
    private void printList(List<GuestVisitor> list) {
        if (list.isEmpty()) {
            System.out.println("  (no guests hosted yet)");
            return;
        }
        for (GuestVisitor guest : list) {
            System.out.println("  - " + guest);
        }
    }

    // -- Running a session (Part 5) -------------------------------------

    /**
     * Runs one session with the template-method pattern. Shared checks and
     * serving steps live here; each subclass only supplies its empty-seat rule.
     *
     * @return status line, including any refusal reason
     */
    public final String runSession() {
        if (operator == null) {
            return "[BLOCKED] " + title + " cannot start: no operator assigned.";
        }
        if (underInspection()) {
            return "[BLOCKED] " + title + " cannot start: suspended for inspection.";
        }
        if (!mayRunToEmptySeat() && waiting.isEmpty()) {
            return "[BLOCKED] " + title + " cannot start: the queue is empty.";
        }

        int batch = Math.min(batchCapacity, waiting.size());
        List<GuestVisitor> servedNow = new ArrayList<>();
        for (int i = 0; i < batch; i++) {
            GuestVisitor guest = waiting.poll();
            history.add(guest);
            servedNow.add(guest);
        }
        runCount++;

        if (servedNow.isEmpty()) {
            return "SESSION " + runCount + ": " + title + " ran to an empty house.";
        }
        StringBuilder names = new StringBuilder();
        for (GuestVisitor guest : servedNow) {
            if (names.length() > 0) {
                names.append(", ");
            }
            names.append(guest.getFullName());
        }
        return "SESSION " + runCount + ": " + title + " hosted " + servedNow.size()
                + " guest(s): " + names + ".";
    }

    /**
     * Whether this unit may start a session with an empty queue.
     *
     * @return {@code true} if the unit runs even to an empty house
     */
    protected abstract boolean mayRunToEmptySeat();

    /**
     * Whether the unit is currently suspended for inspection. The default is
     * not suspended; a ride overrides this with its own inspection flag.
     *
     * @return {@code true} if suspended for inspection
     */
    protected boolean underInspection() {
        return false;
    }

    /**
     * @return the kind label of this unit, for example "Ride" or "Show"
     */
    public abstract String unitKind();

    // -- Accessors ------------------------------------------------------

    /** @return the unit identifier */
    public String getUnitId() {
        return unitId;
    }

    /** @return the display title */
    public String getTitle() {
        return title;
    }

    /** @return guests handled per session */
    public int getBatchCapacity() {
        return batchCapacity;
    }

    /** @return current operator, or {@code null} when unassigned */
    public Worker getOperator() {
        return operator;
    }

    /** @return sessions completed so far */
    public int getRunCount() {
        return runCount;
    }

    /**
     * Restores the session count when loading a unit back from storage.
     *
     * @param cycles previously recorded count
     */
    protected void restoreRunCount(int cycles) {
        this.runCount = Math.max(0, cycles);
    }

    /**
     * Returns an unmodifiable copy of the queue so external code cannot alter
     * the internal collection.
     *
     * @return waiting guests in arrival order
     */
    public List<GuestVisitor> waitingGuests() {
        return Collections.unmodifiableList(new ArrayList<>(waiting));
    }

    /**
     * Returns an unmodifiable copy of the hosted history.
     *
     * @return hosted guests
     */
    public List<GuestVisitor> visitedGuests() {
        return Collections.unmodifiableList(new ArrayList<>(history));
    }

    /**
     * Common fields reused by subclass {@code toString} output.
     *
     * @return shared summary text
     */
    protected String sharedSummary() {
        String operatorName = operator == null ? "none" : operator.getFullName();
        return "ID " + unitId
                + " | " + title
                + " | Kind: " + unitKind()
                + " | Batch: " + batchCapacity
                + " | Operator: " + operatorName
                + " | Waiting: " + waiting.size()
                + " | Hosted: " + history.size()
                + " | Sessions: " + runCount;
    }
}
