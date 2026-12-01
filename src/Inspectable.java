/**
 * Behaviour shared by every park object that can be taken out of service for
 * a safety check.
 *
 * <p>A coaster and a restroom have nothing else in common: one runs visitors
 * through a ride, the other is a facility. Because both still need to be
 * inspected, this interface captures only the inspection behaviour so an
 * unrelated set of classes can follow the same contract. Implementers must be
 * able to close the item, mark it as being checked, record the inspector's
 * note, and bring it back into service afterwards.</p>
 */
public interface Inspectable {

    /** Takes the item out of use while an inspection is carried out. */
    void lockForInspection();

    /** Puts the item back into service once the inspection is finished. */
    void unlockAfterInspection();

    /**
     * Tells whether the item is currently suspended for inspection.
     *
     * @return {@code true} if the item cannot be used right now
     */
    boolean isUnderInspection();

    /**
     * Stores the written outcome of the most recent inspection.
     *
     * @param note short inspector comment to keep
     */
    void saveInspectionNote(String note);

    /**
     * Reads back the stored inspection outcome.
     *
     * @return saved note, or {@code null} if no inspection has been recorded
     */
    String fetchInspectionNote();
}
