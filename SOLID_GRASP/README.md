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

We follow the Single Responsibility Principle by keeping each class focused on a single responsibility: Project manages collections of tasks and members and provides query helpers, Task (as an abstract base) encapsulates task state and behaviour, TeamMember models person identity and membership actions. We further enhance this through interfaces like TeamManageable that further isolate specific responsibilities. Methods are intentionally small and responsibilities are separated so each class has one reason to change.

We follow the Open/Closed Principle by using an abstract base for tasks and by keeping public APIs minimal; new task types can be introduced by extending the Task base class (for example BugTask, MilestoneTask or other specialized variants) without modifying existing code. Our use of interfaces further supports this by allowing new variations to be added as needed without changing existing code.

We follow the Liskov Substitution Principle by ensuring concrete implementations (such as SimpleTask and RecurringTask) honor the expected contracts of Task and those defined in our interfaces. Preconditions and postconditions for operations like assignment, status changes and overdue checks so callers can rely on substitutability and predictable behaviour.

We follow the Interface Segregation Principle through focused interfaces like TeamManageable that expose only the methods needed for specific responsibilities. This ensures implementers only depend on the operations they need; types avoid large, all-encompassing APIs and instead provide the minimal methods required for expected use-cases, which makes implementers simpler and easier to test.

We follow the Dependency Inversion Principle by depending on abstractions (our interfaces and abstract classes) and by keeping high-level logic separate from low-level implementations; in this model both the abstract Task type and our interfaces serve as abstractions so higher-level components could make assumptions based on behavior contracts without relying on the concrete implementations, which enables easier testing and substitution.

We follow the Information Expert GRASP principle by assigning responsibilities to the class that has the information necessary to fulfill them: Project implements TeamManageable to manage its member collection, Task owns its own state (status, priority, assignee, due date) so it exposes accessors that allow Project and other clients to work with task properties without exposing internal implementation details, and all collection-returning methods on Project return immutable views to protect internal state while still allowing access to the information requested. This assignment ensures that each operation is performed by the object with the most relevant data, which reduces coupling between classes and keeps logic close to the data it operates on, consequently satisfying the GRASP emphasis on high cohesion and low coupling.

