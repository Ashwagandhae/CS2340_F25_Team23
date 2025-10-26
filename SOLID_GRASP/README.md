# SOLID/GRASP — Design write-up

This repository contains a simple task management model designed to demonstrate SOLID and GRASP design principles for the CS2340 group assignment.

## Team members

- Julian Bauer
- Amogh Singh
- Justin Khemalaap
- Himank Galundia
- Thanh Long Nguyen

## Design Write-up

This project models a small task management domain with Projects, Tasks and TeamMembers and the design was intentionally kept simple and extensible to demonstrate core SOLID and GRASP principles.

We follow the Single Responsibility Principle by keeping each class focused on a single responsibility: Project manages collections of tasks and members and provides query helpers, Task (as an abstract base) encapsulates task state and behaviour, TeamMember models person identity and membership actions. Methods are deliberately small and responsibilities are separated so each class has one reason to change.

We follow the Open/Closed Principle by using an abstract base for tasks and by keeping public APIs minimal; new task types can be introduced by extending the Task base class (for example BugTask, MilestoneTask or other specialized variants) without modifying existing code. This allows the system to grow while preserving the behaviour of tested classes.

We follow the Liskov Substitution Principle by ensuring concrete task implementations (such as SimpleTask and RecurringTask) honor the contracts expected of Task: they preserve preconditions and postconditions for operations like assignment, status changes and overdue checks so callers can rely on substitutability and predictable behaviour.

We follow the Interface Segregation Principle at the API level by exposing small, focused method sets on each class so clients depend only on the operations they need; domain types avoid large, catch-all APIs and instead provide the minimal accessors and modifiers required for typical use-cases, which makes clients simpler and easier to test.

We follow the Dependency Inversion Principle by depending on abstractions and by keeping high-level logic separate from low-level implementations; in this model the abstract Task type serves as an abstraction so higher-level components can operate against task behaviour without relying on concrete implementations, enabling easier substitution and testing.

We follow the Information Expert GRASP principle by assigning responsibilities to the class that has the information necessary to fulfill them: Project owns the internal collections of tasks and members (stored as LinkedHashSets) so it naturally provides query operations like getTasksByStatus and getHighPriorityTasks that filter these collections using stream operations, Task owns its own state (status, priority, assignee, due date) so it exposes accessors that allow Project and other clients to reason about task properties without exposing internal implementation details, and all collection-returning methods on Project return unmodifiable views (via Collections.unmodifiableSet or Collectors.toUnmodifiableSet) to protect internal state while still allowing clients to access the information they need. This assignment ensures that each operation is performed by the object with the most relevant data, which reduces coupling between classes and keeps logic close to the data it operates on.
