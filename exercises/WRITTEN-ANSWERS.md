# Written course-note exercises

These answers accompany the code modules and completed PlantUML starters.
They were prepared with generative AI assistance, as permitted by the course syllabus.

## Chapter 3: UML and Java

### Question 1: account declarations

The solid generalization arrows mean `extends`. The dashed realization arrow
means `implements`. The following is a declaration sketch, not a proposed
banking implementation; method bodies are intentionally omitted as requested.

```java
abstract class Account {
    protected double balance;

    public Account(double balance) { this.balance = balance; }
    public void deposit(double amount) { /* ... */ }
    public abstract boolean withdraw(double amount);
}

interface InterestBearing {
    void addInterest();
}

class ChequingAccount extends Account {
    private double overdraftLimit;

    public ChequingAccount(double balance) { super(balance); }
    public boolean withdraw(double amount) { /* ... */ }
}

class SavingsAccount extends Account implements InterestBearing {
    private double rate;

    public SavingsAccount(double balance) { super(balance); }
    public boolean withdraw(double amount) { /* ... */ }
    public void addInterest() { /* ... */ }
}
```

The concrete `withdraw` bodies need a boolean result in an executable version.
Each child constructor must call `super(balance)` because `Account` has no
zero-argument constructor. No values for `rate` or `overdraftLimit` are given
by the diagram, so this sketch does not invent them.

### Question 2: vehicle diagram

See [the completed vehicle diagram](../plantuml/exercises/vehicles-uml-starter.puml).
`Vehicle` and its `maxSpeed` operation are abstract. `Car` extends `Vehicle`,
`ElectricCar` extends `Car`, and `ElectricCar` implements `Chargeable`.
`make` is protected and `batteryLevel` is private. Constructors are public.

## Chapter 8: program specification

### Question 1: noun–verb analysis and library diagram

Candidate nouns and their treatment:

| Noun | Decision |
| --- | --- |
| Library | Application facade coordinating member lookup and holds. |
| Member | Entity with member number and fee balance. |
| Item | Abstract entity with title and unique catalogue number. |
| Book, DVD | Item subtypes with loan periods of 21 and 7 days. |
| Reference-only item | Item subtype that does not implement `Borrowable`. |
| Librarian | Role responsible for adding items and waiving fees. |
| Catalogue | Collection that enforces unique catalogue numbers and finds items. |
| Hold | Entity recording requester and placement time; retained in item order. |
| Loan | Entity recording borrower and loan/due dates. |
| Title, catalogue number, member number | Attributes, rather than separate entity classes. |
| Three weeks, one week | Loan-period values, rather than classes. |
| Late fee | A monetary attribute of Member in this small model. |

The specification's verb phrases become these responsibilities:

| Responsibility | Owner and collaborators |
| --- | --- |
| Log in with member number | `Library` delegates to `MemberDirectory`; returns the matching member. |
| Borrow an item | `LoanableItem.borrow` checks availability and creates a `Loan`. |
| Decide whether an item is currently on loan | `LoanableItem.isOnLoan`, using its optional current loan. |
| Place a hold | `Library.placeHold` finds the item and delegates to `Borrowable.placeHold`. |
| Remember holds | `LoanableItem` retains a queue of `Hold` objects. |
| Add a new item | `Librarian` delegates to `Catalogue.add`, which rejects duplicate numbers. |
| Waive a late fee | `Librarian` requests `Member.waiveLateFee`. |

See [the completed library diagram](../plantuml/exercises/library-uml-starter.puml).
The diagram includes collaborators discovered during the scenario walk-through.

`Item` captures common catalogue identity. `Borrowable` expresses a capability
that reference-only items do not have, avoiding unsupported borrowing methods
on `ReferenceItem`. A `LoanableItem` base class shares loan and hold state.
Books and DVDs use different loan-period field values; thin named subclasses
retain the domain distinctions in the starter. If no further media-specific
behaviour is needed, a single concrete loanable-item class with a media-kind
and loan-period field would also be sufficient and simpler.

The specification gives no shared member/librarian identity or authentication
data. Therefore this model does not invent a `Person` superclass merely because
both roles are people. A person could also hold both roles. A shared user entity
with separate role objects would be a reasonable extension if shared account
information were later required. Login by number here follows the exercise's
specification; it is not a claim that a number is secure authentication.

### Question 2: placing a hold

Precondition: the requesting member is logged in and the selected item is on loan.

1. The member requests a hold; `Library.placeHold` receives the member and
   catalogue number.
2. `Library` asks `Catalogue.find` for the selected `Item`.
3. `Library` checks that the item supports `Borrowable`. A reference-only item
   cannot enter the borrowing/hold workflow.
4. `Library` delegates to `Borrowable.placeHold(member)` on the loanable item.
5. `LoanableItem` checks `isOnLoan()`, using `currentLoan != null`. If the item
   is available instead, the hold is rejected; no hold is added.
6. The loanable item creates a `Hold` containing the member and placement time,
   appends it to its queue, and returns it through `Library` for confirmation.
7. Later, returning the item clears its current loan while retaining the queue,
   so the next requester can be found. Notification and pickup deadlines are
   outside the stated specification.

`LoanableItem` is one candidate for owning availability: it can enforce the
invariant of at most one current loan locally, but a catalogue-wide loan report
must visit items. A separate `LoanRegistry` is another candidate: it makes
member-wide and catalogue-wide searches easier, but every availability check
must consult it and consistency must be coordinated centrally. This design
chooses the item and one optional `Loan` reference; it avoids a separate boolean
that could disagree with the loan. A persistent system would make the check
and change atomic.

### Question 3: reserve a study room

**Name:** Reserve an available study room. **Primary actor:** Student.

**Preconditions:** The student is signed in and has selected a room, date,
and time. **Trigger:** The student submits a reservation request.
**Success outcome:** One reservation for the selected room and time is recorded
for the student, and the student sees a confirmation identifying those details.

Main success scenario:

1. The student requests the reservation for the selected room, date, and time.
2. The system validates the request and checks that the room remains available.
3. The system records the reservation while ensuring that no conflicting
   reservation can be recorded for the same room and time.
4. The system displays the reservation confirmation to the student.

Extension **2a/3a — room becomes unavailable**: If step 2 finds that the room
became unavailable after selection, or another reservation wins before step 3
records this request, the system records no reservation for this request,
explains that the room is no longer available, and lets the student select
another room or time. A new request restarts the main scenario.

Extension **2b — invalid time**: If the selected interval is invalid or outside
permitted booking times, the system displays the validation problem and lets
the student correct it. No reservation is created or changed.

The goal is a single reservation. Preconditions are facts already true, the
steps describe observable responsibilities, and both exceptions are separated
from success. The confirmation and recorded reservation make success testable.
No UI widget, class, or database technology is prescribed.

## Chapter 9: SOLID and Java language features

### Which principle is violated by Report?

A `Report` that generates its contents, saves itself to a file, and emails itself
violates the Single Responsibility Principle. Changes to report content, file
storage, and email delivery are separate reasons to change. Keep generation in
`Report`, file writing in `ReportFileWriter`, and delivery in `ReportEmailer`.
The application coordinates these roles. If coordination depends on an output
abstraction rather than concrete file/email classes, that can also apply DIP;
introducing an interface alone does not fix the mixed responsibilities.

### Language-feature examples

- **SRP:** Encapsulation supports separating responsibilities: a formatter need
  not own persistence. The `private` keyword protects implementation choices,
  but does not by itself guarantee a single responsibility.
- **OCP:** A manager holding an `IWorker` reference can use a new implementation
  without adding a concrete-type branch. Generic algorithms can operate on new
  element types satisfying their bounds without changing the algorithm.
- **LSP:** Calling a parent constructor helps establish the parent's initial
  invariants. Subtypes must still preserve the behavioural contract; Java's
  constructor and type rules alone do not prove substitutability.
- **ISP:** Small interfaces let clients request only the operations they need,
  such as `Iterable<T>` for traversal instead of a large concrete collection API.
- **DIP:** An interface reference separates a client from a concrete implementation.
  Dependency inversion additionally requires that the abstraction reflect the
  high-level policy, rather than simply wrapping a low-level detail.

## Chapter 10: layered architecture review

A policy can be a method, collaborating classes, or a validation condition;
its business meaning determines its level, not the Java construct used.
An event listener interpreting a particular widget event is normally a low-level
UI policy. It should delegate business decisions instead of embedding them.
Entities represent high-level domain policies. Layers are useful because they
give components stable contracts, localize changes, and permit independent
testing or replacement; poor boundaries can still create coupling and overhead.

## Chapter 11: Clean Architecture questions

High-level rules should not depend on low-level implementation details because
changing a database, UI, or delivery mechanism should not force changes to the
business rules or make their tests require those mechanisms.

In the typical engine, the use-case layer owns the input boundary, output
boundary, and data-access interface. The controller depends on the input
boundary, the presenter implements the output boundary, and the concrete data
access object implements the data-access interface. The interactor depends on
these abstractions, so runtime calls can flow outward while source dependencies
still point inward. Entities have no dependency on the UI or database.

The input-boundary operation can return `void`: the interactor sends results
through its output boundary, and the presenter updates the view model. This is
the convention of the illustrated flow, rather than a language requirement for
every possible architecture.

Construction belongs in the main component. An illustrative assembly is:

```java
ViewModel viewModel = new ViewModel();
OutputBoundary presenter = new Presenter(viewModel);
DataAccessInterface dataAccess = new FileDataAccess(file);
InputBoundary interactor = new UseCaseInteractor(dataAccess, presenter);
Controller controller = new Controller(interactor);
View view = new View(controller, viewModel);
view.show();
```

These are conceptual names, not extra classes required by the Maven exercises.
The main component knows the concrete implementations; the interactor does not.
A test driver can inject an in-memory data-access implementation and a recording
presenter instead.

SOLID connections: separate controller, interactor, presenter, and persistence
responsibilities support SRP; replaceable adapters support OCP; implementations
must preserve boundary contracts for LSP; use-case-specific boundaries support
ISP; and inward-owned interfaces implemented by outer adapters express DIP.

## Chapter 12: deriving the patterns from principles

| Pattern | Principle-based motivation |
| --- | --- |
| Simple Factory / Abstract Factory | Separate creation from use (SRP) and have clients depend on product interfaces (DIP). A family factory keeps related products consistent. |
| Builder | Separate multi-step construction from product behaviour (SRP) and expose a focused construction interface. |
| Strategy | Delegate a varying algorithm to an interface (DIP), allowing new interchangeable algorithms without changing the context (OCP/LSP). |
| Observer | Let a subject publish changes through a small subscriber interface (ISP/DIP), allowing new observers without concrete dependencies in the subject (OCP). |
| Facade | Give clients a focused entry point over a subsystem (ISP) and keep coordination separate from subsystem details (SRP). |
| Adapter | Translate an incompatible API behind the contract the client expects (DIP); preserve that expected behaviour for substitutability (LSP). |

## Embedded ethics: discussion notes

An imagined default user can hide differences in disability, device access,
language, or environment. A medical account locates a limitation in an impairment;
a social account asks which design or environmental barrier turns that impairment
into exclusion. Both can inform interventions: treatment or assistive technology
may help, and accessible interaction alternatives can remove barriers directly.
Exclusion can cause material harms, such as losing access to a service, and
relational harms, such as conveying that a group is less worthy of consideration.
The authority of the decision maker, the dignity-related importance of the service,
and who is excluded matter when assessing the latter.
