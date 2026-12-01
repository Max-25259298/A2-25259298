/**
 * A restroom facility scattered around the park.
 *
 * <p>A restroom is <em>not</em> an attraction: it has no queue, no audience
 * and no sessions. It still needs periodic inspection, so it implements
 * {@link Inspectable} with the same inspection contract as a ride. This is how
 * one interface serves two otherwise unrelated kinds of object.</p>
 */
public class Lavatory implements Inspectable {

    /** Facility identifier, letters and digits. */
    private final String facilityId;

    /** Location label or display name. */
    private final String title;

    /** Whether the restroom is currently suspended for inspection. */
    private boolean inspectionOpen;

    /** Most recent inspector note, or {@code null} if none was saved. */
    private String inspectionNote;

    /**
     * Builds a restroom facility.
     *
     * @param facilityId letters-and-digits identifier
     * @param title location label; cannot be blank
     */
    public Lavatory(String facilityId, String title) {
        if (facilityId == null || !codeOk(facilityId)) {
            throw new IllegalArgumentException("Facility ID must contain letters or digits only.");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Facility label cannot be blank.");
        }
        this.facilityId = facilityId.trim();
        this.title = title.trim();
        this.inspectionOpen = false;
        this.inspectionNote = null;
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

    /** @return the facility identifier */
    public String getFacilityId() {
        return facilityId;
    }

    /** @return the location label */
    public String getTitle() {
        return title;
    }

    @Override
    public void lockForInspection() {
        this.inspectionOpen = true;
        System.out.println("[INSPECT] " + title + " is now locked for inspection.");
    }

    @Override
    public void unlockAfterInspection() {
        this.inspectionOpen = false;
        System.out.println("[INSPECT] " + title + " is back in service after inspection.");
    }

    @Override
    public boolean isUnderInspection() {
        return inspectionOpen;
    }

    @Override
    public void saveInspectionNote(String note) {
        this.inspectionNote = note;
    }

    @Override
    public String fetchInspectionNote() {
        return inspectionNote;
    }

    /** @return restroom summary plus inspection status */
    @Override
    public String toString() {
        return "Facility[" + facilityId + "] " + title
                + " | Under inspection: " + (inspectionOpen ? "Yes" : "No")
                + " | Last note: " + (inspectionNote == null ? "n/a" : inspectionNote);
    }
}
