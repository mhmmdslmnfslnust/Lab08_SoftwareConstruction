package twitter;

import static org.junit.Assert.*;

import java.util.*;

import org.junit.Test;

public class StringPermutationsTest {

    private static Set<String> asSet(List<String> list) {
        return new HashSet<>(list);
    }

    private static Map<String, Integer> freq(List<String> list) {
        Map<String, Integer> map = new HashMap<>();
        for (String s : list) map.put(s, map.getOrDefault(s, 0) + 1);
        return map;
    }

    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // enable with -ea
    }

    // Base case: empty string -> one permutation (empty string)
    @Test
    public void testGeneratePermutationsEmptyString() {
        List<String> perms = StringPermutations.generatePermutations("", false);
        assertEquals("expected one permutation for empty string", 1, perms.size());
        assertEquals("", perms.get(0));
    }

    // Single character
    @Test
    public void testGeneratePermutationsSingleChar() {
        List<String> perms = StringPermutations.generatePermutations("a", false);
        assertEquals(1, perms.size());
        assertEquals("a", perms.get(0));
    }

    // Two characters: expect {ab, ba}
    @Test
    public void testGeneratePermutationsTwoChars() {
        List<String> perms = StringPermutations.generatePermutations("ab", false);
        Set<String> expected = new HashSet<>(Arrays.asList("ab", "ba"));
        assertEquals(expected, asSet(perms));
    }

    // Duplicate characters, exclude duplicates -> unique permutations only
    @Test
    public void testGeneratePermutationsDuplicatesExcluded() {
        List<String> perms = StringPermutations.generatePermutations("AAB", false);
        Set<String> expected = new HashSet<>(Arrays.asList("AAB", "ABA", "BAA"));
        assertEquals(3, perms.size());
        assertEquals(expected, asSet(perms));
    }

    // Duplicate characters, include duplicates -> factorial count with repeats
    @Test
    public void testGeneratePermutationsDuplicatesIncluded() {
        List<String> perms = StringPermutations.generatePermutations("AAB", true);
        // For length 3 with two 'A's, swap-based generation produces 6 total entries with duplicates
        assertEquals(6, perms.size());
        Map<String, Integer> f = freq(perms);
        assertEquals(Integer.valueOf(2), f.get("AAB"));
        assertEquals(Integer.valueOf(2), f.get("ABA"));
        assertEquals(Integer.valueOf(2), f.get("BAA"));
    }

    @Test(expected=IllegalArgumentException.class)
    public void testGeneratePermutationsNullInput() {
        StringPermutations.generatePermutations(null, false);
    }
}
