/**
 * A mechanical ride, such as a coaster or a flume.
 *
 * <p>A ride extends {@link AttractionUnit} and implements {@link Inspectable},
 * because rides need a technical safety check before they may run. A ride only
 * opens when there is someone to carry; with an empty queue it stays shut, and
 * while an inspection is under way it cannot start a session at all.</p>
 */
public class Coaster extends AttractionUnit implements Inspectable {

    /** Whether the ride is currently suspended for an inspection. */
    private boolean inspectionOpen;

    /** Most recent inspector note, or {@code null} if none was saved. */
    private String inspectionNote;

    /**
     * Builds a ride with its core fields.
     *
     * @param unitId letters-and-digits identifier
     * @param title display title
     * @param batchCapacity riders per session
     */
    public Coaster(String unitId, String title, int batchCapacity) {
        super(unitId, title, batchCapacity);
        this.inspectionOpen = false;
        this.inspectionNote = null;
    }

    /**
     * @return {@code false}: a ride does not run to an empty house
     */
    @Override
    protected boolean mayRunToEmptySeat() {
        return false;
    }

    /**
     * @return {@code true} while the ride is suspended for inspection
     */
    @Override
    protected boolean underInspection() {
        return inspectionOpen;
    }

    @Override
    public boolean isUnderInspection() {
        return inspectionOpen;
    }

    @Override
    public void lockForInspection() {
        this.inspectionOpen = true;
        System.out.println("[INSPECT] " + getTitle() + " is now locked for inspection.");
    }

    @Override
    public void unlockAfterInspection() {
        this.inspectionOpen = false;
        System.out.println("[INSPECT] " + getTitle() + " is back in service after inspection.");
    }

    @Override
    public void saveInspectionNote(String note) {
        this.inspectionNote = note;
    }

    @Override
    public String fetchInspectionNote() {
        return inspectionNote;
    }

    /** @return the label "Ride" */
    @Override
    public String unitKind() {
        return "Ride";
    }

    /** @return ride summary plus inspection status */
    @Override
    public String toString() {
        return sharedSummary()
                + " | Under inspection: " + (inspectionOpen ? "Yes" : "No")
                + " | Last note: " + (inspectionNote == null ? "n/a" : inspectionNote);
    }
}
