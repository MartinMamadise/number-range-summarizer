# Number Range Summarizer

A Java implementation of the `NumberRangeSummarizer` interface that takes a comma-separated list of integers and produces a compact range string by collapsing consecutive numbers.

**Example**
```
Input:  "1,3,6,7,8,12,13,14,15,21,22,23,24,31"
Output: "1, 3, 6-8, 12-15, 21-24, 31"
```

---

## Requirements

- Java 11+
- Maven 3.6+

---

## Building and running tests

```bash
mvn clean test
```

Test results are written to `target/surefire-reports/`.

---

## Project structure

```
src/
  main/java/numberrangesummarizer/
    NumberRangeSummarizer.java        # Provided interface 
    NumberRangeSummarizerImpl.java    # Implementation
  test/java/numberrangesummarizer/
    NumberRangeSummarizerTest.java    # Unit tests
pom.xml
```

---

## Design notes

**`collect(String input)`**
Splits the input on commas, trims whitespace from each token, and returns an ordered `ArrayList<Integer>`. Returns an empty list for null, empty, or blank input.

**`summarizeCollection(Collection<Integer> input)`**
Single pass through the list O(n) time, O(1) extra space beyond the output string. Tracks the start of the current range and the previous value; when a gap is detected, the range is closed and a new one begins.

---

## Assumptions

- Numbers are provided in ascending order. No sorting is applied.
- Input tokens are valid integers. No error handling for malformed input (e.g. letters).
- Duplicate numbers are preserved as-is. Because a duplicate is not `previous + 1`, it will not extend a range and will appear as a separate entry.
- Negative ranges use the same dash delimiter (e.g. `-3--1`), which can look a little unusual but is consistent with the notation used throughout.
