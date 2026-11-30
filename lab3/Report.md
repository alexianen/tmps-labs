# Lab 3: Observer, Strategy and Command design patterns

----
## 1. Introduction

I finalized this laboratory work by applying 3 design patterns
from the last category, behavioral design patterns, which I
applied to the Company Manager console application. 
The user can open several businesses (a restaurant, a game shop,
an IT company or a general business), describe each one with a
name, location, worker count and revenue, attach departments to
it, and print a report of everything that was entered.

The project was built in three stages, each adding a group of 
design patterns:


Behavioral patterns are concerned with how objects communicate 
and how responsibilities are distributed among them. Each of the
three patterns added in this stage solves a concrete problem of
the previous design:

- **Observer**, so that other parts of the program can react 
when a business or a department is added or removed, without 
`Company` and `Business` knowing who is listening.
- **Strategy**, so that the report format can be chosen at run 
time instead of being hard-coded.
- **Command**, so that user actions become objects that can be
recorded, described and undone.

## 2. Architecture

### 2.1 Overview and package structure

The code is divided into seven packages and an entry point.

| Package | Contents | Responsibility |
|---|---|---|
| `command` | `Command`, `OpenBusinessCommand`, `AddDepartmentCommand`, `CommandHistory` | User actions as undoable objects |
| `facade` | `CompanyFacade`, `BusinessType` | A single entry point to the system |
| `factory` | `BusinessFactory`, `RestaurantFactory`, `GameShopFactory`, `ITCompanyFactory`, `GeneralBusinessFactory` | Creation of `Business` objects |
| `model` | `Company`, `Business` and its subclasses, `Department`, `Worker`, `WorkerTeam`, workers, `BusinessListener`, `ReportStrategy` | Domain objects, rules and the two interfaces the model needs |
| `observer` | `LogListener`, `StatisticsListener` | Concrete reactions to events |
| `output` | `Output`, `ConsoleOutput`, `OutputDecorator`, `TimestampOutput`, `PrefixOutput` | Where and how text is written |
| `report` | `DetailedReportStrategy`, `CompactReportStrategy`, `CsvReportStrategy` | Concrete report formats |
| (default) | `Main` | Menu and user input |

Dependencies flow in one direction only:
`Main` uses `command`, `facade`, `observer`, `report`, `output`
and `model`; `command` uses `facade` and `model`; `facade` uses
`factory`, `model` and `output`; `factory`, `observer` and 
`report` use `model` (and `output`); and `model` uses only
`output`.

Two interfaces, `BusinessListener` and `ReportStrategy`, are
deliberately placed in `model` and not in the packages of their
implementations. `Company` and `Business` must refer to them,
so if the interfaces were in `observer` or `report`, the model
would depend on those packages while they depend on the model,
which would create a circular dependency. Keeping the interface
next to the class that uses it, and the concrete classes in
separate packages, avoids this.

### 2.2 Recap: the earlier patterns

The behavioral patterns build on six earlier ones.

- **Singleton.** `Company` is a `final` class with a private 
constructor and a `volatile` static instance obtained through
double-checked locking. Its methods are `synchronized`.
- **Factory Method.** `BusinessFactory` is an abstract creator 
whose `final` template method `createBusiness(...)` calls the 
abstract factory method `createBusinessInstance()`. Each concrete
factory returns its own product.
- **Builder.** `Department` is immutable and can only be created
through `Department.Builder`, which collects required and
optional values and validates them in `build()`.
- **Composite.** `WorkerTeam` is a `Worker` that contains other
`Worker`s, so a business can hold single workers and nested 
teams through the same interface.
- **Decorator.** `OutputDecorator` is an `Output` that wraps
another `Output`. `TimestampOutput` and `PrefixOutput` add
behaviour without changing the classes that print.
- **Facade.** `CompanyFacade` hides the factories, the builder
and the singleton from the user-interface code.

### 2.3 Observer: `BusinessListener`, `Company` and `Business`

**Problem.** The system has natural events: a business is 
registered, a department is added. Something outside `Company` 
and `Business` should be able to react to these events (print
a log line, update statistics), but the two classes must not
be edited, or even aware, every time a new kind of reaction 
is needed.

**Solution.** The Observer pattern lets objects subscribe to
another object and be notified when it changes. In this project:

- `BusinessListener` is the **observer** interface. It declares
four methods: `onBusinessRegistered`, `onBusinessRemoved`, 
`onDepartmentAdded` and `onDepartmentRemoved`.
- `Company` and `Business` are the **subjects**. Each keeps a
list of listeners (a `CopyOnWriteArrayList`, so that notifying 
while subscribing is safe) and offers `addListener` and 
`removeListener`.
- `LogListener` is a **concrete observer** that prints one line
per event through an `Output`.
- `StatisticsListener` is a **concrete observer** that keeps 
running totals of businesses, departments, workers and revenue.
Its removal methods subtract what the add methods added, so 
the totals stay correct when actions are undone.

The flow of a subscription is as follows. `Main` subscribes 
the listeners once through `CompanyFacade.addListener`, which forwards to `Company.addListener`. `Company` stores the listener and also subscribes it to every business that already exists. When a new business is registered, `Company` subscribes every listener to it and then calls `onBusinessRegistered`. Because each `Business` now has the listeners itself, `Business.addDepartment` can notify them directly with `onDepartmentAdded`, and `Company` does not have to pass department events along. `Company.removeBusiness` and `Business.removeDepartment` notify in the same way.

`Company` and `Business` only know the `BusinessListener` interface. A third listener (for example one that writes to a file) can be added with no change to either class.

**Result.** The model announces what happened and does not care who listens. Reactions are added by writing one small class and subscribing it.

### 2.4 Strategy: `ReportStrategy` and its implementations

**Problem.** The report was printed by `Company.printBusinesses` in a single hard-coded format. Offering another format would have meant adding flags and conditions inside `Company`.

**Solution.** The Strategy pattern defines a family of interchangeable algorithms behind one interface, so the client can choose one at run time.

- `ReportStrategy` is the **strategy** interface with one method, `print(List<Business> businesses, Output output)`.
- `DetailedReportStrategy` prints the full summary of each business, followed by its workers doing their work. This is the original report.
- `CompactReportStrategy` prints one line per business.
- `CsvReportStrategy` prints a header and one CSV row per business. Values that contain a comma, a quote or a line break are wrapped in quotes with inner quotes doubled, so the output remains valid CSV.
- `CompanyFacade.printReport(strategy, output)` is the **context**. It obtains the businesses from `Company` and hands them to whichever strategy it received. It does not know which format it is printing.

To make this possible, `Company` no longer prints. `printBusinesses` was replaced by `getBusinesses()`, which returns a copy of the list (`List.copyOf`), so that a strategy cannot modify the company's own data. Formatting now lives only in the strategies.

In `Main`, the user's menu choice selects the concrete strategy object. This also interacts with the Decorator from Lab 2: the human-readable formats are printed through a `TimestampOutput`, but the CSV format is printed straight to the console, because timestamps in front of each row would make the CSV invalid.

**Result.** A new report format (for example XML) is one new class. `Company`, the facade and the existing strategies are not touched.

### 2.5 Command: `Command`, `CommandHistory` and the concrete commands

**Problem.** "Open a business" and "add a department" were ordinary method calls. Once executed, they could not be undone, listed or described.

**Solution.** The Command pattern turns a request into an object, so that requests can be stored, executed later and reversed.

- `Command` is the **command** interface with `execute()`, `undo()` and `describe()`.
- `OpenBusinessCommand` stores the values the user typed. `execute` opens the business through the facade and remembers the created `Business`; `undo` removes it again.
- `AddDepartmentCommand` stores the target business and the department values. `execute` adds the department through the facade and remembers the created `Department`; `undo` removes that department.
- `CompanyFacade` is the **receiver**: the commands delegate the real work to it. To support undo, the facade gained `removeBusiness` and `removeDepartment`, and `addDepartment` now returns the department it created.
- `CommandHistory` is the **invoker**. `execute(command)` runs a command and, only if it succeeded, pushes it onto a stack (`ArrayDeque`). `undoLast()` pops the most recent command and undoes it, returning it inside an `Optional`, which is empty when there is nothing to undo.

Because the history is a stack, undo always happens in reverse order. A department added to a business is therefore always undone before the business itself is removed, so undo can never leave the data in an inconsistent state. If a command throws during `execute` (for example an empty business name), it is not recorded.

To make the commands useful, `Main` was restructured as a menu:

```
1. Open a business
2. Add a department to a business
3. Undo last action
4. Print report
5. Quit
```

**Result.** Undo is available with very little code, and any future action (for example "rename a business") only needs a new command class.

### 2.6 How the patterns work together

The behavioral patterns cooperate with each other and with the earlier ones:

1. `Main` creates a `CommandHistory` and subscribes a `LogListener` and a `StatisticsListener` through the facade (**Command**, **Observer**, **Facade**).
2. The user chooses "Open a business". `Main` builds an `OpenBusinessCommand` and gives it to the history. The command calls the facade, which picks a factory, creates the business and registers it with the `Company` singleton (**Command**, **Facade**, **Factory Method**, **Singleton**).
3. `Company` notifies its listeners, so the log line appears and the statistics are updated (**Observer**).
4. The user adds a department. The facade uses the `Department.Builder` and the business announces it to the listeners (**Builder**, **Observer**).
5. The user chooses "Undo". The history pops the last command and undoes it. The removal triggers the removal events, so the `StatisticsListener` subtracts exactly what was added (**Command**, **Observer**).
6. The user prints a report. The chosen strategy formats the businesses, the Composite prints the nested worker teams, and the Decorator adds timestamps (**Strategy**, **Composite**, **Decorator**).

A real run produces output such as the following (menu text omitted):

```
[event] Business registered: Pizza Place (Restaurant)
[event] Department added to Pizza Place: Sales (4 workers)
The total workers in departments cannot exceed the business worker count (10).
[event] Business registered: TechCorp, Ltd (IT Company)

[14:50:58] Company businesses (compact):
[14:50:58] 1. Pizza Place | Restaurant | Chisinau | 10 workers | revenue 5000.00 | 1 departments
[14:50:58] 2. TechCorp, Ltd | IT Company | Balti | 6 workers | revenue 90000.00 | 0 departments

type,name,location,workers,revenue,departments
Restaurant,Pizza Place,Chisinau,10,5000.00,1
IT Company,"TechCorp, Ltd",Balti,6,90000.00,0

[event] Business removed: TechCorp, Ltd
Undid: Open business 'TechCorp, Ltd'
[event] Department removed from Pizza Place: Sales
Undid: Add department 'Sales' to 'Pizza Place'
```

The second line shows a rejected department: the validation exception is caught, its message is shown, and no event is fired and nothing is recorded in the history. At quit, the `StatisticsListener` prints its totals; in a run with two businesses, one department and a total of 16 workers, it reported a total revenue of 95000.00, and after every action in another run was undone, all totals returned to zero.

## 3. UML Diagrams

### 3.1 Observer

```mermaid
classDiagram
    direction TB
    class BusinessListener {
        <<interface>>
        +onBusinessRegistered(Business business)
        +onBusinessRemoved(Business business)
        +onDepartmentAdded(Business business, Department department)
        +onDepartmentRemoved(Business business, Department department)
    }
    class LogListener {
        -Output output
        +onBusinessRegistered(Business business)
        +onBusinessRemoved(Business business)
        +onDepartmentAdded(Business business, Department department)
        +onDepartmentRemoved(Business business, Department department)
    }
    class StatisticsListener {
        -int businesses
        -int departments
        -int workers
        -double revenue
        +onBusinessRegistered(Business business)
        +onBusinessRemoved(Business business)
        +onDepartmentAdded(Business business, Department department)
        +onDepartmentRemoved(Business business, Department department)
        +printSummary(Output output)
    }
    class Company {
        <<Singleton>>
        -List~BusinessListener~ listeners
        +addListener(BusinessListener listener)
        +removeListener(BusinessListener listener)
        +registerBusiness(Business business)
        +removeBusiness(Business business)
        +getBusinesses() List~Business~
    }
    class Business {
        <<abstract>>
        -CopyOnWriteArrayList~BusinessListener~ listeners
        +addListener(BusinessListener listener)
        +removeListener(BusinessListener listener)
        +addDepartment(Department department)
        +removeDepartment(Department department)
        +getDepartments() List~Department~
    }

    BusinessListener <|.. LogListener : concrete observer
    BusinessListener <|.. StatisticsListener : concrete observer
    Company o-- BusinessListener : subscribers 0..*
    Business o-- BusinessListener : subscribers 0..*
    Company o-- Business : businesses 0..*
    Company ..> BusinessListener : notifies
    Business ..> BusinessListener : notifies
```
<a href="https://ibb.co/N2WZQkP0"><img src="https://i.ibb.co/xqzJPc0n/lab3-observer.png" alt="lab3-observer" border="0" /></a>

`Company` and `Business` (the subjects) depend only on the `BusinessListener` interface. The two concrete listeners can be replaced or extended without touching them.

### 3.2 Strategy

```mermaid
classDiagram
    direction TB
    class ReportStrategy {
        <<interface>>
        +print(List~Business~ businesses, Output output)
    }
    class DetailedReportStrategy {
        +print(List~Business~ businesses, Output output)
    }
    class CompactReportStrategy {
        +print(List~Business~ businesses, Output output)
    }
    class CsvReportStrategy {
        +print(List~Business~ businesses, Output output)
        -escape(String value) String$
    }
    class CompanyFacade {
        <<Facade, context>>
        +printReport(ReportStrategy strategy, Output output)
    }
    class Company {
        <<Singleton>>
        +getBusinesses() List~Business~
    }
    class Business {
        <<abstract>>
        +printSummary(Output output)
        +performWork(Output output)
    }
    class Output {
        <<interface>>
        +println(String message)
    }
    class Main

    ReportStrategy <|.. DetailedReportStrategy : concrete strategy
    ReportStrategy <|.. CompactReportStrategy : concrete strategy
    ReportStrategy <|.. CsvReportStrategy : concrete strategy
    CompanyFacade ..> ReportStrategy : delegates to
    CompanyFacade ..> Company : gets businesses
    Main ..> ReportStrategy : chooses a concrete strategy
    Main ..> CompanyFacade : calls printReport
    ReportStrategy ..> Business : reads
    ReportStrategy ..> Output : prints through
```
<a href="https://ibb.co/DHSQq6bP"><img src="https://i.ibb.co/67fFdpZc/lab3-strategy.png" alt="lab3-strategy" border="0" /></a>

The facade depends only on the `ReportStrategy` interface. Which concrete class is used is decided in `Main` from the user's choice.

### 3.3 Command

```mermaid
classDiagram
    direction TB
    class Command {
        <<interface>>
        +execute()
        +undo()
        +describe() String
    }
    class OpenBusinessCommand {
        -CompanyFacade facade
        -BusinessType type
        -String name
        -String location
        -int numWorkers
        -float revenue
        -Business created
        +execute()
        +undo()
        +describe() String
    }
    class AddDepartmentCommand {
        -CompanyFacade facade
        -Business business
        -String departmentName
        -int numWorkers
        -String manager
        -double budget
        -String socialMedia
        -Department created
        +execute()
        +undo()
        +describe() String
    }
    class CommandHistory {
        <<invoker>>
        -Deque~Command~ executed
        +execute(Command command)
        +undoLast() Optional~Command~
    }
    class CompanyFacade {
        <<receiver>>
        +openBusiness(BusinessType type, String name, String location, int numWorkers, float revenue) Business
        +removeBusiness(Business business)
        +addDepartment(Business business, String departmentName, int numWorkers, String manager, double budget, String socialMedia) Department
        +removeDepartment(Business business, Department department)
    }
    class Main {
        <<client>>
    }

    Command <|.. OpenBusinessCommand : concrete command
    Command <|.. AddDepartmentCommand : concrete command
    CommandHistory o-- Command : stack of executed commands
    OpenBusinessCommand ..> CompanyFacade : delegates work to
    AddDepartmentCommand ..> CompanyFacade : delegates work to
    Main ..> OpenBusinessCommand : creates
    Main ..> AddDepartmentCommand : creates
    Main ..> CommandHistory : executes and undoes through
```
<a href="https://ibb.co/PGbPpsHT"><img src="https://i.ibb.co/s9DNSpY5/lab3-command.png" alt="lab3-command" border="0" /></a>
`CommandHistory` knows only the `Command` interface. It does not know what any command does, which is what lets new commands be added without changing it.

## 4. Conclusion

Adding Observer, Strategy and Command to Company Manager made the program more flexible and added visible features (event messages, statistics, report formats and undo) without rewriting the earlier design. Each pattern solved a specific problem and reused something that already existed:

| Pattern | Problem in the earlier design | What changed | What it gained |
|---|---|---|---|
| Observer | Nothing outside the model could react to changes | `BusinessListener`, with `Company` and `Business` notifying subscribers | New reactions by adding a listener class, with no change to the model |
| Strategy | One hard-coded report format | `ReportStrategy` with three implementations, chosen at run time | New formats by adding a class, and a model that no longer prints |
| Command | User actions could not be undone or described | `Command`, two concrete commands and a `CommandHistory` stack | Undo, and a menu-driven `Main` that is easy to extend |

Across the three labs the project now demonstrates nine patterns that cooperate rather than compete. The facade is the receiver of the commands; the commands trigger the factory, the builder and the singleton; the model announces its changes to the observers; the report strategies print through the decorated output and the composite worker teams.
