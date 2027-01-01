# To-Do List

A command-line program for personal daily tasks, written in Java 17 without external libraries.
Every user has an account, keeps tasks in separate lists and can reach only their own data.
Data is kept in memory and is lost when the program ends.

Individual midterm project, Principles of Software Design, Amirkabir University of Technology.

**Report (Persian):** [docs/report/report.pdf](docs/report/report.pdf)

## Run

You need JDK 17 or newer.

| System | Command |
| --- | --- |
| Linux, macOS, Git Bash | `./run.sh` |
| Windows | `run.bat` |

With Maven:

```
mvn package
java -jar target/todo-list-cli.jar
```

A first session: choose `1` to register, `2` to log in, `1` to create a list, then `4` to add a task.
Dates are written as `yyyy-MM-dd`.

## Tests

```
mvn test
```

In an IDE, open `pom.xml` as a project and run everything in `src/test/java`.

- `behavior`: plays 14 scenarios through the real program and compares the whole screen text with
  the text recorded from the initial version (`src/test/resources/scenarios`).
- `repository`: contract tests that every implementation of a repository must pass.
- `architecture`: checks the imports of every source file against the layer rules.
- `model`, `service`, `cli`: rules of the domain, services without a terminal, storage failure.

## Structure

```
src/main/java/com/todolist
├── app                  start-up; creates the objects and connects them
├── cli                  menus, input and output
├── service              one class per group of user stories, plus ownership and session
├── repository           storage contracts (interfaces)
│   └── memory           in-memory implementations
├── security             password hashing (PBKDF2)
└── model                entities, value objects and their rules
docs
├── diagrams
│   ├── domain-stories   source of the domain stories (stories.json) and the drawing script
│   ├── uml              source of the UML diagrams (PlantUML)
│   ├── images           rendered diagrams (SVG)
│   └── render.sh        draws all images again
└── report               report.pdf, its LaTeX source (main.tex), figures, logo and fonts
```

Dependencies point one way: `cli` → `service` → `repository`. The in-memory storage implements the
interfaces in `repository`, and only `app` knows the concrete classes.

## Report

```
cd docs/report
xelatex main.tex    # run it twice for the table of contents and references
```

## Diagrams

| Diagram | File |
| --- | --- |
| Domain stories | [images/domain-*.svg](docs/diagrams/images) |
| Domain model | [domain-model.svg](docs/diagrams/images/domain-model.svg) |
| Class | [model](docs/diagrams/images/class-model.svg), [account](docs/diagrams/images/class-services-account.svg), [lists and tasks](docs/diagrams/images/class-services-lists.svg), [cli](docs/diagrams/images/class-cli.svg), [exceptions](docs/diagrams/images/class-exceptions.svg) |
| Object | [object-snapshot.svg](docs/diagrams/images/object-snapshot.svg) |
| Activity | [edit a task](docs/diagrams/images/activity-edit-task.svg), [delete a task](docs/diagrams/images/activity-delete-task.svg) |
| Component | [component.svg](docs/diagrams/images/component.svg) |
| Deployment | [deployment.svg](docs/diagrams/images/deployment.svg) |
| Sequence | [sequence-change-status.svg](docs/diagrams/images/sequence-change-status.svg) |
