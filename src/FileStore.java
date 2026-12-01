import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Persists a park to a plain text file and rebuilds it on restart.
 *
 * <p>Each line holds one record with comma-separated fields. Three record
 * tags are written:</p>
 * <ul>
 *     <li>{@code UNIT} - a unit, its operator and its session count;</li>
 *     <li>{@code WAIT} - a guest still queued at a unit;</li>
 *     <li>{@code PAST} - a guest already hosted by a unit.</li>
 * </ul>
 *
 * <p>Storage can fail: the file may be missing, unreadable or carry a bad
 * line. Every I/O error is caught and reported, a faulty line is skipped
 * without losing the rest of the park, and file handles are released
 * automatically by try-with-resources.</p>
 */
public class FileStore {

    /** Field separator inside one record. */
    private static final String SEP = ",";

    /**
     * Writes all units, operators, queues and histories to a text file.
     *
     * @param park     park to persist
     * @param filePath destination file path
     * @return status line for success or failure
     */
    public String exportToFile(ParkManager park, String filePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (AttractionUnit unit : park.listUnits()) {
                Worker operator = unit.getOperator();
                String opId = operator == null ? "" : operator.getStaffNo();
                String opName = operator == null ? "" : operator.getFullName();
                String opAge = operator == null ? "" : String.valueOf(operator.getYears());
                String opRank = operator == null ? "" : operator.getJobRank();
                String extra = unit instanceof Performance
                        ? ((Performance) unit).getStyle() : "";

                writer.write("UNIT" + SEP
                        + unit.unitKind().toUpperCase() + SEP
                        + unit.getUnitId() + SEP
                        + unit.getTitle() + SEP
                        + unit.getBatchCapacity() + SEP
                        + unit.getRunCount() + SEP
                        + opId + SEP + opName + SEP + opAge + SEP + opRank
                        + SEP + extra);
                writer.newLine();

                for (GuestVisitor guest : unit.waitingGuests()) {
                    writeGuestRecord(writer, "WAIT", unit.getUnitId(), guest);
                }
                for (GuestVisitor guest : unit.visitedGuests()) {
                    writeGuestRecord(writer, "PAST", unit.getUnitId(), guest);
                }
            }
            return "[OK] Park saved to \"" + filePath + "\".";
        } catch (IOException e) {
            return "[!] Could not save to \"" + filePath + "\": " + e.getMessage();
        }
    }

    /**
     * Writes one WAIT or PAST record for a guest.
     *
     * @param writer   active writer
     * @param tag      {@code WAIT} or {@code PAST}
     * @param unitId   unit the guest belongs to
     * @param guest    guest to record
     * @throws IOException if the write fails
     */
    private void writeGuestRecord(BufferedWriter writer, String tag,
                                  String unitId, GuestVisitor guest) throws IOException {
        writer.write(tag + SEP
                + unitId + SEP
                + guest.getGuestNo() + SEP
                + guest.getFullName() + SEP
                + guest.getYears() + SEP
                + guest.getParty());
        writer.newLine();
    }

    /**
     * Rebuilds a park from a backup file. A missing or unreadable file, or a
     * malformed line, is reported and skipped instead of crashing.
     *
     * @param filePath source backup path
     * @return restored park (empty when the file could not be read)
     */
    public ParkManager importFromFile(String filePath) {
        ParkManager park = new ParkManager();
        Map<String, AttractionUnit> unitById = new HashMap<>();
        Map<String, Worker> staffById = new HashMap<>();
        Map<String, GuestVisitor> guestById = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    restoreRecord(line, park, unitById, staffById, guestById);
                } catch (Exception e) {
                    System.out.println("[!] Skipping faulty line " + lineNumber
                            + " in \"" + filePath + "\": " + e.getMessage());
                }
            }
            System.out.println("[OK] Park rebuilt from \"" + filePath + "\".");
        } catch (IOException e) {
            System.out.println("[!] Could not read backup \"" + filePath + "\": " + e.getMessage());
        }
        return park;
    }

    /**
     * Parses and restores a single record line.
     *
     * @param line        one backup record
     * @param park        park being rebuilt
     * @param unitById    cache of restored units
     * @param staffById   cache of restored workers
     * @param guestById   cache of restored guests
     */
    private void restoreRecord(String line, ParkManager park, Map<String, AttractionUnit> unitById,
                               Map<String, Worker> staffById, Map<String, GuestVisitor> guestById) {
        String[] parts = line.split(SEP, -1);
        String tag = parts[0];

        if ("UNIT".equals(tag)) {
            restoreUnit(parts, park, unitById, staffById);
        } else if ("WAIT".equals(tag)) {
            restoreGuest(parts, unitById, guestById, true);
        } else if ("PAST".equals(tag)) {
            restoreGuest(parts, unitById, guestById, false);
        } else {
            throw new IllegalArgumentException("unknown record tag \"" + tag + "\"");
        }
    }

    /**
     * Restores a UNIT record, including its operator and session count.
     *
     * @param parts      split fields
     * @param park       park being rebuilt
     * @param unitById   unit cache
     * @param staffById  worker cache
     */
    private void restoreUnit(String[] parts, ParkManager park,
                             Map<String, AttractionUnit> unitById,
                             Map<String, Worker> staffById) {
        if (parts.length < 11) {
            throw new IllegalArgumentException("UNIT record needs 11 fields, found " + parts.length);
        }
        String kind = parts[1];
        String id = parts[2];
        String title = parts[3];
        int capacity = Integer.parseInt(parts[4]);
        int sessions = Integer.parseInt(parts[5]);
        String opId = parts[6];
        String opName = parts[7];
        int opAge = parts[8].trim().isEmpty() ? 0 : Integer.parseInt(parts[8]);
        String opRank = parts[9];
        String extra = parts[10];

        AttractionUnit unit;
        if ("RIDE".equals(kind)) {
            unit = new Coaster(id, title, capacity);
        } else if ("SHOW".equals(kind)) {
            unit = new Performance(id, title, capacity, extra);
        } else {
            throw new IllegalArgumentException("unknown unit kind \"" + kind + "\"");
        }
        unit.restoreRunCount(sessions);

        if (!opId.trim().isEmpty()) {
            Worker operator = staffById.get(opId);
            if (operator == null) {
                operator = new Worker(opId, opName, opAge, opRank);
                staffById.put(opId, operator);
            }
            unit.appointOperator(operator);
        }

        park.registerUnit(unit);
        unitById.put(id, unit);
    }

    /**
     * Restores a WAIT or PAST guest record.
     *
     * @param parts      split fields
     * @param unitById   unit cache
     * @param guestById  guest cache
     * @param toWait     {@code true} to queue, {@code false} to history
     */
    private void restoreGuest(String[] parts, Map<String, AttractionUnit> unitById,
                              Map<String, GuestVisitor> guestById, boolean toWait) {
        if (parts.length < 6) {
            throw new IllegalArgumentException("guest record needs 6 fields, found " + parts.length);
        }
        String unitId = parts[1];
        String guestNo = parts[2];
        String guestName = parts[3];
        int guestAge = Integer.parseInt(parts[4]);
        String party = parts[5];

        AttractionUnit unit = unitById.get(unitId);
        if (unit == null) {
            throw new IllegalArgumentException("no unit with ID " + unitId);
        }
        GuestVisitor guest = guestById.get(guestNo);
        if (guest == null) {
            guest = new GuestVisitor(guestNo, guestName, guestAge, party);
            guestById.put(guestNo, guest);
        }

        if (toWait) {
            unit.enqueueGuest(guest);
        } else {
            unit.logVisit(guest);
        }
    }
}
