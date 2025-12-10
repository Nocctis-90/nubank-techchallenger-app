# Capital Gains CLI

A command-line application for calculating capital gains tax on stock market operations.

## Technical and Architectural Decisions

### Language and Platform
- **Java 17**: Chosen for its robust type system, excellent support for BigDecimal (essential for financial calculations), and mature ecosystem.
- **Maven**: Industry-standard build tool with excellent dependency management and reproducible builds.

### Architecture

The application follows a **clean architecture** with clear separation of concerns:

```
com.capitalgains
├── Application.java          # Entry point and orchestration
├── model/                    # Domain models
│   ├── Operation.java        # Stock operation (buy/sell)
│   ├── OperationType.java    # Enum for operation types
│   ├── Portfolio.java        # Portfolio state management
│   └── TaxResult.java        # Tax calculation result
├── service/
│   └── TaxCalculator.java    # Core business logic
└── io/
    ├── InputReader.java      # Stdin reading
    └── JsonParser.java       # JSON serialization/deserialization
```

### Key Design Decisions

1. **BigDecimal for Monetary Values**: All monetary calculations use `BigDecimal` with `RoundingMode.HALF_UP` to ensure precision and avoid floating-point errors common in financial applications.

2. **Immutable Operations, Mutable Portfolio**: Operations are treated as immutable inputs, while the Portfolio maintains mutable state for tracking weighted average, quantity, and accumulated losses.

3. **Single Responsibility Principle**: Each class has a single, well-defined responsibility:
   - `TaxCalculator`: Tax calculation logic
   - `Portfolio`: State management
   - `JsonParser`: Serialization concerns

4. **Referential Transparency**: The `TaxCalculator.calculateTaxes()` method is referentially transparent - given the same list of operations, it always produces the same result by starting with a fresh Portfolio instance.

5. **Testability**: All classes are designed for easy unit testing with minimal coupling.

## Libraries Used

| Library | Version | Justification |
|---------|---------|---------------|
| **Gson** | 2.10.1 | Lightweight JSON parsing with annotation support. Chosen over Jackson for simplicity given the straightforward JSON structure. |
| **JUnit 5** | 5.10.0 | Modern testing framework with excellent support for parameterized tests and nested test classes. |

## Building the Project

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher

### Compile and Package

```bash
# Clean and package (creates JAR with dependencies)
mvn clean package

# The executable JAR will be at:
# target/capital-gains-1.0.0-jar-with-dependencies.jar
```

### Running the Application

```bash
# Run with input from file
java -jar target/capital-gains-1.0.0-jar-with-dependencies.jar < input.txt

# Run with inline input (Unix/Mac)
echo '[{"operation":"buy", "unit-cost":10.00, "quantity": 10000},{"operation":"sell", "unit-cost":20.00, "quantity": 5000}]' | java -jar target/capital-gains-1.0.0-jar-with-dependencies.jar

# Run with interactive input (type operations, end with empty line)
java -jar target/capital-gains-1.0.0-jar-with-dependencies.jar
```

### Docker Build (Alternative)

```bash
# Build the Docker image
docker build -t capital-gains .

# Run with input file
docker run -i capital-gains < input.txt

# Run with inline input
echo '[{"operation":"buy", "unit-cost":10.00, "quantity": 10000}]' | docker run -i capital-gains
```

## Running Tests

### All Tests
```bash
mvn test
```

### With Coverage Report
```bash
mvn test jacoco:report
# Report available at: target/site/jacoco/index.html
```

### Specific Test Classes
```bash
# Unit tests only
mvn test -Dtest="*Test"

# Integration tests only
mvn test -Dtest="IntegrationTest"
```

## Example Usage

### Input (input.txt)
```json
[{"operation":"buy", "unit-cost":10.00, "quantity": 10000},{"operation":"sell", "unit-cost":20.00, "quantity": 5000},{"operation":"sell", "unit-cost":5.00, "quantity": 5000}]
[{"operation":"buy", "unit-cost":10.00, "quantity": 10000},{"operation":"sell", "unit-cost":5.00, "quantity": 5000},{"operation":"sell", "unit-cost":20.00, "quantity": 3000}]

```

### Output
```json
[{"tax":0},{"tax":10000.0},{"tax":0}]
[{"tax":0},{"tax":0},{"tax":1000.0}]
```

## Tax Calculation Rules

| Rule | Description |
|------|-------------|
| **Tax Rate** | 20% on profits from sell operations |
| **Exemption Threshold** | No tax if total operation value ≤ R$ 20,000.00 |
| **Buy Operations** | Never generate tax |
| **Loss Deduction** | Accumulated losses are deducted from future profits |
| **Weighted Average** | Cost basis is calculated using weighted average price |

### Weighted Average Formula
```
new_avg = ((current_qty × current_avg) + (buy_qty × buy_price)) / (current_qty + buy_qty)
```

## Project Structure

```
capital-gains/
├── pom.xml                    # Maven configuration
├── Dockerfile                 # Docker build configuration
├── README.md                  # This file
└── src/
    ├── main/java/com/capitalgains/
    │   ├── Application.java
    │   ├── model/
    │   │   ├── Operation.java
    │   │   ├── OperationType.java
    │   │   ├── Portfolio.java
    │   │   └── TaxResult.java
    │   ├── service/
    │   │   └── TaxCalculator.java
    │   └── io/
    │       ├── InputReader.java
    │       └── JsonParser.java
    └── test/java/com/capitalgains/
        ├── IntegrationTest.java
        ├── model/
        │   ├── OperationTest.java
        │   └── PortfolioTest.java
        ├── service/
        │   └── TaxCalculatorTest.java
        └── io/
            └── JsonParserTest.java
```

## Additional Notes

1. **State Isolation**: Each input line is processed independently with a fresh Portfolio state, ensuring no cross-contamination between simulations.

2. **Precision Handling**: All decimal values are rounded to 2 decimal places using `RoundingMode.HALF_UP`.

3. **Error Handling**: As per the challenge specification, input is assumed to be well-formed. The application focuses on correct business logic rather than error handling.

4. **Extensibility**: The modular design allows easy extension for:
   - Additional operation types
   - Different tax rates
   - Alternative input/output formats
   - Different tax rules per jurisdiction
