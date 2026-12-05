import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Demo entry point for the PROG2004 Assessment 2 park simulation.
 *
 * <p>The {@code main} method stands in for real guests and crew: it builds
 * objects and exercises their behaviour across eight short segments
 * (Part 1 to Part 8), writing every result to the console. Both normal flows
 * and refusal / error flows are shown.</p>
 *
 * <h2>Submission details</h2>
 * <ul>
 *     <li>Name: Max</li>
 *     <li>SCU account: 25259298</li>
 *     <li>GitHub repository link: https://github.com/Max-25259298/A2-25259298</li>
 *     <li>Demonstration video link (SCU OneDrive share): https://scuonline-my.sharepoint.com/:v:/g/personal/c_wang_52_student_scu_edu_au/IQAdnjWGH_mTSLiJ9YwCLuv1ARQijp05HLoXaiuTXjavmkc?nav=eyJyZWZlcnJhbEluZm8iOnsicmVmZXJyYWxBcHAiOiJPbmVEcml2ZUZvckJ1c2luZXNzIiwicmVmZXJyYWxBcHBQbGF0Zm9ybSI6IldlYiIsInJlZmVycmFsTW9kZSI6InZpZXciLCJyZWZlcnJhbFZpZXciOiJNeUZpbGVzTGlua0NvcHkifX0&e=W4hjqe</li>
 * </ul>
 *
 * <p>GenAI declaration: I acknowledge that I have used Generative AI tools
 * to complete this assessment in accordance with the conditions outlined in
 * the Assessment Brief. I used KiMi to research ideas, assist with learning
 * the course concepts, and assist with debugging my code.</p>
 */
public class AssignmentTwo {

    /**
     * Runs the eight demo segments in order.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        part1People();
        part2Units();
        part3Queue();
        part4History();
        part5Operating();
        part6Park();
        part7BackupRestore();
        part8Concurrency();
    }

    // ==================================================================
    // Part 1 - Modelling the park's people
    // ==================================================================

    /**
     * Builds crew and guests, prints their details, and sorts the guests by
     * age.
     */
    private static void part1People() {
        printHeader("PART 1 - Crew and guests");

        Worker noah = new Worker("101", "Noah Bennett", 38, "Senior Engineer");
        Worker ruby = new Worker("102", "Ruby Carter", 27, "Entertainer");
        System.out.println(noah);
        System.out.println(ruby);
        System.out.println();

        List<GuestVisitor> guests = new ArrayList<>();
        guests.add(new GuestVisitor("501", "Zoe Adams", 11, "Family"));
        guests.add(new GuestVisitor("502", "Liam Brooks", 29, "Solo"));
        guests.add(new GuestVisitor("503", "Ethan Reed", 67, "Couple"));
        guests.add(new GuestVisitor("504", "Ava Nash", 7, "Family"));

        System.out.println("Guests before sorting:");
        for (GuestVisitor guest : guests) {
            System.out.println("  " + guest);
        }

        Collections.sort(guests);
        System.out.println("\nGuests sorted by age (youngest first):");
        for (GuestVisitor guest : guests) {
            System.out.println("  " + guest);
        }
        System.out.println();
    }

    // ==================================================================
    // Part 2 - Modelling the park's units
    // ==================================================================

    /**
     * Builds a ride, a show and a restroom; assigns and releases an operator;
     * inspects the ride and the restroom through the shared interface.
     */
    private static void part2Units() {
        printHeader("PART 2 - Units and inspectable facilities");

        Worker inspector = new Worker("103", "Owen Foster", 45, "Safety Officer");
        Coaster coaster = new Coaster("C11", "Dragon Drop", 4);
        Performance revue = new Performance("P21", "Starlight Revue", 6, "Music");
        Lavatory restroom = new Lavatory("L31", "North Plaza Restroom");

        System.out.println(coaster);
        System.out.println(revue);
        System.out.println(restroom);
        System.out.println();

        // Assign then release an operator.
        Worker operator = new Worker("101", "Noah Bennett", 38, "Senior Engineer");
        System.out.println(coaster.appointOperator(operator));
        System.out.println(coaster.releaseOperator());
        System.out.println();

        // Inspect a ride and a restroom under the same Inspectable contract.
        System.out.println(inspector.conductInspection(coaster, "Passed - all checks clear"));
        System.out.println(inspector.conductInspection(restroom, "Passed - clean and stocked"));
        System.out.println();

        System.out.println("After inspection:");
        System.out.println(coaster);
        System.out.println(restroom);
        System.out.println();
    }

    // ==================================================================
    // Part 3 - The waiting queue
    // ==================================================================

    /**
     * Queues several guests, prints the queue, serves the next guest, then
     * prints the queue again.
     */
    private static void part3Queue() {
        printHeader("PART 3 - Waiting queue");

        Coaster river = new Coaster("C12", "Rapid River", 3);
        river.appointOperator(new Worker("101", "Noah Bennett", 38, "Operator"));

        river.enqueueGuest(new GuestVisitor("501", "Zoe Adams", 11, "Family"));
        river.enqueueGuest(new GuestVisitor("502", "Liam Brooks", 29, "Solo"));
        river.enqueueGuest(new GuestVisitor("503", "Ethan Reed", 67, "Couple"));
        river.printQueue();

        System.out.println();
        river.dequeueNextGuest();
        river.printQueue();
        System.out.println();
    }

    // ==================================================================
    // Part 4 - The visit history
    // ==================================================================

    /**
     * Records guests in the history, checks repeats, reports the count, and
     * prints the history in both available orders.
     */
    private static void part4History() {
        printHeader("PART 4 - Visit history");

        Performance comedy = new Performance("P22", "Comedy Corner", 5, "Stand-up");

        GuestVisitor liam = new GuestVisitor("502", "Liam Brooks", 29, "Solo");
        GuestVisitor zoe = new GuestVisitor("501", "Zoe Adams", 11, "Family");
        GuestVisitor ava = new GuestVisitor("504", "Ava Nash", 7, "Family");
        GuestVisitor ethan = new GuestVisitor("503", "Ethan Reed", 67, "Couple");

        comedy.logVisit(liam);
        comedy.logVisit(zoe);
        comedy.logVisit(ava);
        comedy.logVisit(liam); // same guest returns for another show

        System.out.println("Has Liam already visited? " + comedy.hasVisited(liam));
        System.out.println("Has Ethan already visited? " + comedy.hasVisited(ethan));
        System.out.println("Total hosted entries: " + comedy.visitedTotal());
        System.out.println();

        comedy.printHistory();
        System.out.println();
        comedy.printHistoryByAge();
        System.out.println();
        comedy.printHistoryByNameThenParty();
        System.out.println();
    }

    // ==================================================================
    // Part 5 - Operating a unit
    // ==================================================================

    /**
     * Sets up rides and shows with operators and queued guests, runs sessions,
     * and shows queue, history and session count before and after. Covers a
     * ride refusing on an empty queue or while suspended, and a show running
     * to an empty house.
     */
    private static void part5Operating() {
        printHeader("PART 5 - Operating units");

        Worker rideOp = new Worker("101", "Noah Bennett", 38, "Operator");
        Worker showOp = new Worker("102", "Ruby Carter", 27, "Entertainer");

        Coaster coaster = new Coaster("C11", "Dragon Drop", 2);
        Performance revue = new Performance("P21", "Starlight Revue", 4, "Music");
        coaster.appointOperator(rideOp);
        revue.appointOperator(showOp);

        coaster.enqueueGuest(new GuestVisitor("501", "Zoe Adams", 11, "Family"));
        coaster.enqueueGuest(new GuestVisitor("502", "Liam Brooks", 29, "Solo"));
        coaster.enqueueGuest(new GuestVisitor("503", "Ethan Reed", 67, "Couple"));
        revue.enqueueGuest(new GuestVisitor("504", "Ava Nash", 7, "Family"));

        System.out.println("--- Before any session ---");
        coaster.printQueue();
        coaster.printHistory();
        System.out.println("Dragon Drop sessions: " + coaster.getRunCount());
        System.out.println();

        System.out.println("--- Running sessions ---");
        System.out.println(coaster.runSession());
        System.out.println(revue.runSession());
        System.out.println(coaster.runSession());
        System.out.println();

        System.out.println("--- After sessions ---");
        coaster.printQueue();
        coaster.printHistory();
        System.out.println("Dragon Drop sessions: " + coaster.getRunCount());
        System.out.println("Starlight Revue sessions: " + revue.getRunCount());
        System.out.println();

        System.out.println("--- Refusal and empty-house cases ---");
        // The coaster queue is now empty: a ride refuses to start.
        System.out.println(coaster.runSession());

        // Suspend the ride for inspection: it refuses while locked.
        coaster.lockForInspection();
        System.out.println("Dragon Drop under inspection? " + coaster.isUnderInspection());
        System.out.println(coaster.runSession());
        coaster.unlockAfterInspection();

        // A show runs even with nobody waiting (empty house still counts).
        Performance acrobat = new Performance("P23", "Acrobat Troupe", 4, "Acrobatics");
        acrobat.appointOperator(showOp);
        System.out.println(acrobat.runSession());
        System.out.println();
    }

    // ==================================================================
    // Part 6 - Managing the park
    // ==================================================================

    /**
     * Registers several units, looks one up by ID, prints each unit's hosted
     * count, and reports the number of distinct guests across the park.
     */
    private static void part6Park() {
        printHeader("PART 6 - Managing the park");

        ParkManager park = new ParkManager();

        Worker op1 = new Worker("101", "Noah Bennett", 38, "Operator");
        Worker op2 = new Worker("102", "Ruby Carter", 27, "Entertainer");

        Coaster coaster = new Coaster("C11", "Dragon Drop", 2);
        Performance revue = new Performance("P21", "Starlight Revue", 4, "Music");
        Coaster river = new Coaster("C12", "Rapid River", 3);
        coaster.appointOperator(op1);
        revue.appointOperator(op2);
        river.appointOperator(op1);

        System.out.println(park.registerUnit(coaster));
        System.out.println(park.registerUnit(revue));
        System.out.println(park.registerUnit(river));
        System.out.println();

        // One guest visits two units; another repeats on the coaster.
        GuestVisitor liam = new GuestVisitor("502", "Liam Brooks", 29, "Solo");
        GuestVisitor zoe = new GuestVisitor("501", "Zoe Adams", 11, "Family");
        GuestVisitor ethan = new GuestVisitor("503", "Ethan Reed", 67, "Couple");
        coaster.logVisit(liam);
        coaster.logVisit(zoe);
        coaster.logVisit(liam); // repeat on the same unit = another seat
        revue.logVisit(liam);
        river.logVisit(ethan);

        AttractionUnit lookedUp = park.lookupById("P21");
        System.out.println("Lookup by ID P21: "
                + (lookedUp == null ? "not found" : lookedUp.getTitle()));
        System.out.println();

        park.printCapacityReport();
        System.out.println("Distinct guests admitted across the park: "
                + park.uniqueGuestCount());
        System.out.println();
    }

    // ==================================================================
    // Part 7 - Backing up and restoring the park
    // ==================================================================

    /**
     * Builds a park with queued and hosted guests, saves it, rebuilds it into
     * a fresh park and confirms units, operators and guest counts match. Also
     * survives a missing or corrupted file.
     */
    private static void part7BackupRestore() {
        printHeader("PART 7 - Backup and restore");

        ParkManager original = new ParkManager();
        Worker op1 = new Worker("101", "Noah Bennett", 38, "Operator");
        Worker op2 = new Worker("102", "Ruby Carter", 27, "Entertainer");

        Coaster coaster = new Coaster("C11", "Dragon Drop", 2);
        Performance revue = new Performance("P21", "Starlight Revue", 4, "Music");
        coaster.appointOperator(op1);
        revue.appointOperator(op2);
        original.registerUnit(coaster);
        original.registerUnit(revue);

        coaster.enqueueGuest(new GuestVisitor("501", "Zoe Adams", 11, "Family"));
        coaster.enqueueGuest(new GuestVisitor("502", "Liam Brooks", 29, "Solo"));
        coaster.logVisit(new GuestVisitor("503", "Ethan Reed", 67, "Couple"));
        revue.enqueueGuest(new GuestVisitor("504", "Ava Nash", 7, "Family"));
        revue.logVisit(new GuestVisitor("502", "Liam Brooks", 29, "Solo"));

        String backupFile = "park_backup.txt";
        FileStore store = new FileStore();
        System.out.println(store.exportToFile(original, backupFile));

        ParkManager restored = store.importFromFile(backupFile);
        System.out.println();
        compareParks(original, restored);
        System.out.println();

        // A missing file is reported gracefully rather than crashing.
        System.out.println("--- Missing file case ---");
        store.importFromFile("missing_backup.txt");
        System.out.println();

        // A corrupted file skips bad lines and keeps the rest.
        System.out.println("--- Corrupted file case ---");
        writeCorruptFile("corrupt_backup.txt");
        ParkManager corrupted = store.importFromFile("corrupt_backup.txt");
        System.out.println("Units recovered from corrupted file: "
                + corrupted.listUnits().size());
        System.out.println();
    }

    /**
     * Compares the original and restored parks and prints whether operator,
     * queue size and history size match per unit.
     *
     * @param original park before backup
     * @param restored park rebuilt from storage
     */
    private static void compareParks(ParkManager original, ParkManager restored) {
        System.out.println("Comparing original and rebuilt park:");
        for (AttractionUnit source : original.listUnits()) {
            AttractionUnit copy = restored.lookupById(source.getUnitId());
            if (copy == null) {
                System.out.println("  MISMATCH: " + source.getTitle() + " was not rebuilt.");
                continue;
            }
            boolean operatorMatch = sameOperator(source, copy);
            boolean queueMatch = source.waitingGuests().size() == copy.waitingGuests().size();
            boolean historyMatch = source.visitedGuests().size() == copy.visitedGuests().size();
            System.out.println("  " + source.unitKind() + " \"" + source.getTitle() + "\": "
                    + "operator=" + (operatorMatch ? "match" : "MISMATCH")
                    + ", queue=" + source.waitingGuests().size() + "/" + copy.waitingGuests().size()
                    + ", history=" + source.visitedGuests().size() + "/" + copy.visitedGuests().size()
                    + " -> " + (operatorMatch && queueMatch && historyMatch ? "MATCH" : "MISMATCH"));
        }
    }

    /**
     * Checks whether two units share the same operator.
     *
     * @param a first unit
     * @param b second unit
     * @return {@code true} if operators match (or both are unassigned)
     */
    private static boolean sameOperator(AttractionUnit a, AttractionUnit b) {
        Worker opA = a.getOperator();
        Worker opB = b.getOperator();
        if (opA == null && opB == null) {
            return true;
        }
        return opA != null && opB != null && opA.equals(opB);
    }

    /**
     * Writes a small backup file with one valid unit line and two faulty lines,
     * to demonstrate graceful recovery.
     *
     * @param filePath destination file path
     */
    private static void writeCorruptFile(String filePath) {
        try (java.io.BufferedWriter writer = new java.io.BufferedWriter(
                new java.io.FileWriter(filePath))) {
            writer.write("UNIT,RIDE,R901,Broken Coaster,2,1,109,Test Worker,30,Technician,");
            writer.newLine();
            writer.write("THIS LINE IS MALFORMED AND SHOULD BE SKIPPED");
            writer.newLine();
            writer.write("UNIT,SHOW,"); // too few fields
            writer.newLine();
        } catch (java.io.IOException e) {
            System.out.println("[!] Could not write corrupt file: " + e.getMessage());
        }
    }

    // ==================================================================
    // Part 8 - Running the park concurrently
    // ==================================================================

    /**
     * Runs several units at once through a thread pool and keeps one shared
     * park-wide hosted total. Waits for every unit to finish before reporting
     * the final total.
     */
    private static void part8Concurrency() {
        printHeader("PART 8 - Running the park concurrently");

        ParkManager park = new ParkManager();
        Worker op1 = new Worker("101", "Noah Bennett", 38, "Operator");
        Worker op2 = new Worker("102", "Ruby Carter", 27, "Entertainer");

        Coaster coaster = new Coaster("C11", "Dragon Drop", 3);
        Performance revue = new Performance("P21", "Starlight Revue", 3, "Music");
        coaster.appointOperator(op1);
        revue.appointOperator(op2);
        park.registerUnit(coaster);
        park.registerUnit(revue);

        coaster.enqueueGuest(new GuestVisitor("501", "Zoe Adams", 11, "Family"));
        coaster.enqueueGuest(new GuestVisitor("502", "Liam Brooks", 29, "Solo"));
        coaster.enqueueGuest(new GuestVisitor("503", "Ethan Reed", 67, "Couple"));
        coaster.enqueueGuest(new GuestVisitor("504", "Ava Nash", 7, "Family"));
        coaster.enqueueGuest(new GuestVisitor("505", "Lucas Grant", 23, "Group"));
        revue.enqueueGuest(new GuestVisitor("506", "Mia Ellis", 17, "Solo"));
        revue.enqueueGuest(new GuestVisitor("507", "Kai Murphy", 42, "Group"));
        revue.enqueueGuest(new GuestVisitor("508", "Ivy Sanders", 31, "Couple"));
        revue.enqueueGuest(new GuestVisitor("509", "Leo Fisher", 9, "Family"));

        ExecutorService pool = Executors.newFixedThreadPool(2);

        // Each worker runs its unit session by session, adding the guests
        // hosted in each session to the shared park-wide total.
        pool.submit(new Runnable() {
            @Override
            public void run() {
                runUnitSessions(park, coaster, 5);
            }
        });
        pool.submit(new Runnable() {
            @Override
            public void run() {
                runUnitSessions(park, revue, 5);
            }
        });

        pool.shutdown();
        try {
            // Wait for every worker to finish before reading the total.
            boolean finished = pool.awaitTermination(10, TimeUnit.SECONDS);
            System.out.println("All workers finished: " + finished);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[!] Concurrency demo was interrupted.");
        }

        int expected = 0;
        for (AttractionUnit unit : park.listUnits()) {
            expected += unit.visitedTotal();
        }
        System.out.println("Park-wide hosted total (concurrent counter): " + park.parkTotal());
        System.out.println("Sum of per-unit hosted counts: " + expected);
        System.out.println("Counter matches per-unit totals: "
                + (park.parkTotal() == expected));
        System.out.println();
    }

    /**
     * Runs up to {@code maxSessions} sessions on one unit and adds each
     * session's guests to the park-wide total.
     *
     * @param park       park holding the shared total
     * @param unit       unit to operate
     * @param maxSessions maximum sessions to attempt
     */
    private static void runUnitSessions(ParkManager park, AttractionUnit unit, int maxSessions) {
        for (int i = 0; i < maxSessions; i++) {
            int before = unit.visitedTotal();
            String result = unit.runSession();
            int served = unit.visitedTotal() - before;
            park.addToParkTotal(served);
            System.out.println("[" + Thread.currentThread().getName() + "] " + result);
        }
    }

    /**
     * Prints a section header for readable console output.
     *
     * @param title header text
     */
    private static void printHeader(String title) {
        System.out.println("=== " + title + " ===");
    }
}
