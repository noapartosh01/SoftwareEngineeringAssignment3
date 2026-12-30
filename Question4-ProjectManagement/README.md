# Question 4 - Project Management

## Implementation
Java 21, Maven, JUnit 5 and JUnit Vintage.

The system supports:
- Adding project proposals.
- Registering student teams to approved projects.
- Validation and in-memory data storage.

## Acceptance tests
RealProjectBridge connects the supplied acceptance tests
to the actual ProjectManagementSystem.

The test setup includes student ID mapping and explicit
project approval, as assumed by the supplied tests.
The original expected results were not changed.

## Run tests
mvnw.cmd clean test

## Results
21 independent tests passed.
16 supplied acceptance tests passed.
Total: 37 tests passed, 0 failures, 0 errors.
