# A2-25259298 — PROG2004 Assessment 2

A theme park ride, show and guest management backbone, built with Java. The
system models crew and guests, coasters and performances, waiting queues, visit
histories, park-wide reporting, file backup/restore, and concurrent operation
of multiple units. There is no UI; the `main` method runs a scripted simulation
that prints normal and refusal/error cases to the console.

- Name: Max
- SCU account: 25259298

## Project structure

```
A2-25259298/
└── src/
    ├── AssignmentTwo.java                  # main method: scripted demonstration (Parts 1–8)
    ├── Worker.java                         # crew member with job rank (Part 1)
    ├── GuestVisitor.java                   # guest, Comparable by age, party label (Part 1)
    ├── Inspectable.java                    # contract for safety-inspectable items (Part 2)
    ├── AttractionUnit.java                 # abstract common supertype for all units (Part 2)
    ├── Coaster.java                        # subclass: ride, inspectable (Parts 2, 5)
    ├── Performance.java                    # subclass: show, runs to an empty house (Parts 2, 5)
    ├── Lavatory.java                       # facility, inspectable, not a unit (Part 2)
    ├── NameThenGroupSizeComparator.java    # second ordering: name then party (Part 4)
    ├── ParkManager.java                    # registry: HashMap lookup, HashSet distinct count (Part 6)
    └── FileStore.java                      # text backup/restore with error handling (Part 7)
```

## How to compile and run

From the project root (`A2-25259298`):

```
javac -encoding UTF-8 -d out src\*.java
java -cp out AssignmentTwo
```

Or open the folder in VS Code with the Java extension pack and run
`AssignmentTwo` directly.

## Concept map (Modules 3–6)

| Part | Module | Key concept |
| --- | --- | --- |
| 1 People | M3 | Encapsulation, `Comparable`, `equals`/`hashCode`, overloaded constructors |
| 2 Units | M3 | Abstract class, inheritance, polymorphism, interface |
| 3 Queue | M3–M4 | `ArrayDeque` FIFO queue |
| 4 History | M3–M4 | `ArrayList`, `contains`, `Comparator`, `Collections.sort` |
| 5 Operating | M3–M4 | Template method, per-session capacity, session count |
| 6 Park | M3–M4 | `HashMap` lookup, `HashSet` distinct guests |
| 7 Backup/restore | M5 | File I/O, exception handling, try-with-resources |
| 8 Concurrency | M6 | `ExecutorService` thread pool, `synchronized`, `awaitTermination` |

## Submission checklist

- [x] Java project with all source files (`src/`)
- [x] GitHub repository: https://github.com/Max-25259298/A2-25259298
- [ ] WakaTime report / screenshots attached as `A2-25259298-WakaTime.png/jpg/pdf`
- [x] Short demonstration video link: https://scuonline-my.sharepoint.com/:v:/g/personal/c_wang_52_student_scu_edu_au/IQAdnjWGH_mTSLiJ9YwCLuv1ARQijp05HLoXaiuTXjavmkc?nav=eyJyZWZlcnJhbEluZm8iOnsicmVmZXJyYWxBcHAiOiJPbmVEcml2ZUZvckJ1c2luZXNzIiwicmVmZXJyYWxBcHBQbGF0Zm9ybSI6IldlYiIsInJlZmVycmFsTW9kZSI6InZpZXciLCJyZWZlcnJhbFZpZXciOiJNeUZpbGVzTGlua0NvcHkifX0&e=W4hjqe
- [ ] GenAI declaration statement included in the submission comments
