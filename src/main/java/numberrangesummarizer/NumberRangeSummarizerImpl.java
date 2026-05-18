package numberrangesummarizer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Implementation of NumberRangeSummarizer.
 *
 * Parses a comma-separated string of integers into an ordered list,
 * then collapses consecutive sequences into ranges (e.g. 6,7,8 to "6-8").
 *
 * Assumptions:
 *   - Input numbers are provided in ascending order (no sorting is applied).
 *   - Input contains valid integers separated by commas.
 *   - Duplicate numbers are preserved as-is and will not form a range.
 *   - Null, blank, or empty input returns an empty collection / empty string.
 *   - "Sequential" means each number is exactly 1 greater than the previous.
 *   - Negative number ranges are formatted as e.g. "-3--1" (start-end),
 *     which can look unusual but is consistent with the chosen delimiter.
 */
public class NumberRangeSummarizerImpl implements NumberRangeSummarizer {

    /**
     * Parses a comma-separated string of integers into an ordered list.
     *
     * @param input comma-separated integers, e.g. "1,3,6,7,8"
     * @return ordered list of integers; empty list if input is null or blank
     */
    @Override
    public Collection<Integer> collect(String input) {
        List<Integer> numbers = new ArrayList<>();

        if (input == null || input.trim().isEmpty()) {
            return numbers;
        }

        for (String token : input.split(",")) {
            numbers.add(Integer.parseInt(token.trim()));
        }

        return numbers;
    }

    /**
     * Summarizes a collection of integers into a comma-delimited range string.
     * Consecutive integers are grouped with a dash (e.g. 6,7,8 to "6-8").
     * Non-consecutive integers appear individually (e.g. 1, 3).
     *
     * Single pass: O(n) time, O(1) extra space beyond the output.
     *
     * @param input ordered collection of integers
     * @return summarized range string, or empty string if input is null or empty
     */
    @Override
    public String summarizeCollection(Collection<Integer> input) {
        if (input == null || input.isEmpty()) {
            return "";
        }

        List<Integer> numbers = new ArrayList<>(input);
        StringBuilder result = new StringBuilder();

        int rangeStart = numbers.get(0);
        int previous   = numbers.get(0);

        for (int i = 1; i < numbers.size(); i++) {
            int current = numbers.get(i);

            if (current != previous + 1) {
                appendRange(result, rangeStart, previous);
                result.append(", ");
                rangeStart = current;
            }

            previous = current;
        }

        appendRange(result, rangeStart, previous);

        return result.toString();
    }

    /**
     * Appends a single value or a start-end range to the builder.
     * Only uses range notation when start and end differ.
     */
    private void appendRange(StringBuilder builder, int start, int end) {
        builder.append(start);
        if (start != end) {
            builder.append("-").append(end);
        }
    }
}