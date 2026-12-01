/**
 * A live stage show presented in the park.
 *
 * <p>A show extends {@link AttractionUnit} but deliberately does
 * <em>not</em> implement {@link Inspectable}: a stage act needs no mechanical
 * safety inspection. Unlike a ride, a show goes ahead whether or not guests
 * are waiting; an empty-house performance still counts as one session.</p>
 */
public class Performance extends AttractionUnit {

    /** Performance genre, for example "Music" or "Stand-up". */
    private final String style;

    /**
     * Builds a show with its core fields and genre.
     *
     * @param unitId letters-and-digits identifier
     * @param title display title
     * @param batchCapacity audience per show
     * @param style show genre; cannot be blank
     */
    public Performance(String unitId, String title, int batchCapacity, String style) {
        super(unitId, title, batchCapacity);
        if (style == null || style.trim().isEmpty()) {
            throw new IllegalArgumentException("Show genre cannot be blank.");
        }
        this.style = style.trim();
    }

    /**
     * @return {@code true}: a show runs even to an empty house
     */
    @Override
    protected boolean mayRunToEmptySeat() {
        return true;
    }

    /** @return the label "Show" */
    @Override
    public String unitKind() {
        return "Show";
    }

    /** @return the show genre */
    public String getStyle() {
        return style;
    }

    /** @return show summary plus genre */
    @Override
    public String toString() {
        return sharedSummary() + " | Genre: " + style;
    }
}
