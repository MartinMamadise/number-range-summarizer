package numberrangesummarizer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for NumberRangeSummarizerImpl.
 *
 * Assumptions tested:
 *   - Input numbers are provided in ascending order.
 *   - Input contains valid integers separated by commas.
 *   - Null or empty input returns empty collection / empty string.
 *   - Sequential numbers (differing by 1) are grouped into ranges.
 *   - Non-sequential numbers appear as individual entries.
 *   - Duplicate numbers are preserved and do not form a range.
 *   - Negative ranges use the same dash delimiter, e.g. "-3--1".
 */
@DisplayName("NumberRangeSummarizer Tests")
class NumberRangeSummarizerTest {

    private NumberRangeSummarizerImpl summarizer;

    @BeforeEach
    void setUp() {
        summarizer = new NumberRangeSummarizerImpl();
    }

    // collect()

    @Test
    @DisplayName("collect: standard comma-separated input returns correct list")
    void collect_standardInput_returnsCorrectList() {
        Collection<Integer> result = summarizer.collect("1,3,6,7,8,12,13,14,15,21,22,23,24,31");
        assertEquals(List.of(1, 3, 6, 7, 8, 12, 13, 14, 15, 21, 22, 23, 24, 31), result);
    }

    @Test
    @DisplayName("collect: single number returns single-element list")
    void collect_singleNumber_returnsSingleElementList() {
        Collection<Integer> result = summarizer.collect("42");
        assertEquals(List.of(42), result);
    }

    @Test
    @DisplayName("collect: spaces around commas are trimmed before parsing")
    void collect_inputWithSpaces_trimsAndParses() {
        Collection<Integer> result = summarizer.collect("1, 2, 3");
        assertEquals(List.of(1, 2, 3), result);
    }

    @Test
    @DisplayName("collect: empty string returns empty collection")
    void collect_emptyString_returnsEmptyCollection() {
        Collection<Integer> result = summarizer.collect("");
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("collect: null input returns empty collection")
    void collect_nullInput_returnsEmptyCollection() {
        Collection<Integer> result = summarizer.collect(null);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("collect: blank string returns empty collection")
    void collect_blankString_returnsEmptyCollection() {
        Collection<Integer> result = summarizer.collect("   ");
        assertTrue(result.isEmpty());
    }

    // summarizeCollection()

    @Test
    @DisplayName("summarize: sample input from interface spec produces correct output")
    void summarize_sampleInput_returnsExpectedRangeString() {
        Collection<Integer> input = summarizer.collect("1,3,6,7,8,12,13,14,15,21,22,23,24,31");
        String result = summarizer.summarizeCollection(input);
        assertEquals("1, 3, 6-8, 12-15, 21-24, 31", result);
    }

    @Test
    @DisplayName("summarize: all sequential numbers produce one range")
    void summarize_allSequential_producesOneRange() {
        String result = summarizer.summarizeCollection(List.of(1, 2, 3, 4, 5));
        assertEquals("1-5", result);
    }

    @Test
    @DisplayName("summarize: no sequential numbers produce comma-separated individuals")
    void summarize_noSequential_producesIndividualValues() {
        String result = summarizer.summarizeCollection(List.of(1, 3, 5, 7));
        assertEquals("1, 3, 5, 7", result);
    }

    @Test
    @DisplayName("summarize: single element returns just that number")
    void summarize_singleElement_returnsJustTheNumber() {
        String result = summarizer.summarizeCollection(List.of(10));
        assertEquals("10", result);
    }

    @Test
    @DisplayName("summarize: two consecutive numbers produce a range")
    void summarize_twoConsecutiveNumbers_producesRange() {
        String result = summarizer.summarizeCollection(List.of(4, 5));
        assertEquals("4-5", result);
    }

    @Test
    @DisplayName("summarize: two non-consecutive numbers produce separate values")
    void summarize_twoNonConsecutiveNumbers_producesSeparateValues() {
        String result = summarizer.summarizeCollection(List.of(4, 6));
        assertEquals("4, 6", result);
    }

    @Test
    @DisplayName("summarize: empty collection returns empty string")
    void summarize_emptyCollection_returnsEmptyString() {
        String result = summarizer.summarizeCollection(Collections.emptyList());
        assertEquals("", result);
    }

    @Test
    @DisplayName("summarize: null collection returns empty string")
    void summarize_nullCollection_returnsEmptyString() {
        String result = summarizer.summarizeCollection(null);
        assertEquals("", result);
    }

    @Test
    @DisplayName("summarize: negative sequential numbers produce a range (e.g. -3--1)")
    void summarize_negativeSequentialNumbers_producesRange() {
        // Assumption: negative ranges use the same dash delimiter.
        // "-3--1" reads as "from -3 to -1"; unusual visually but consistent.
        String result = summarizer.summarizeCollection(List.of(-3, -2, -1));
        assertEquals("-3--1", result);
    }

    @Test
    @DisplayName("summarize: range spanning negatives through zero produces correct output")
    void summarize_negativeToPositiveRange_producesRange() {
        String result = summarizer.summarizeCollection(List.of(-2, -1, 0, 1, 2));
        assertEquals("-2-2", result);
    }

    @Test
    @DisplayName("summarize: large range with gaps is handled correctly")
    void summarize_largeRangeWithGaps_handlesCorrectly() {
        Collection<Integer> input = Arrays.asList(1, 2, 3, 100, 101, 200);
        String result = summarizer.summarizeCollection(input);
        assertEquals("1-3, 100-101, 200", result);
    }

    @Test
    @DisplayName("summarize: duplicate numbers are preserved and do not form a range")
    void summarize_duplicateNumbers_preservedAsIndividuals() {
        // Assumption: duplicates are not expected in normal use but are kept as-is.
        // Two identical numbers are not sequential (current != previous + 1),
        // so they appear as separate entries rather than collapsing into a range.
        String result = summarizer.summarizeCollection(List.of(1, 1, 2));
        assertEquals("1, 1-2", result);
    }

    @Test
    @DisplayName("end-to-end: collect then summarize matches interface contract")
    void endToEnd_collectThenSummarize_matchesInterfaceContract() {
        String input   = "1,3,6,7,8,12,13,14,15,21,22,23,24,31";
        String expected = "1, 3, 6-8, 12-15, 21-24, 31";

        Collection<Integer> collected = summarizer.collect(input);
        String result = summarizer.summarizeCollection(collected);

        assertEquals(expected, result);
    }
}