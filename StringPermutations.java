package twitter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * StringPermutations
 * ------------------
 * A utility program to generate permutations of a given string using
 * both recursive and non-recursive algorithms with an option to include
 * or exclude duplicate permutations (when the input contains repeated characters).
 *
 * Usage:
 *   java twitter.StringPermutations "<string>" [includeDuplicates] [algorithm] [benchmark]
 *
 *   - <string>            The input string. Wrap in quotes if it contains spaces.
 *   - includeDuplicates   Optional boolean (true|false). Default: false (exclude duplicates).
 *   - algorithm           Optional: recursive | iterative | both. Default: recursive.
 *   - benchmark           Optional boolean (true|false). If omitted, defaults to true when algorithm=both, otherwise false.
 *
 * Examples:
 *   java twitter.StringPermutations "abc"
 *   java twitter.StringPermutations "AAB" false recursive
 *   java twitter.StringPermutations "AAB" false iterative
 *   java twitter.StringPermutations "AAB" false both true
 *
 * Complexity (analysis):
 *   Let n = input length. The number of distinct permutations is n!/Π(freq[c]!).
 *   - Recursive backtracking (swap-based):
 *       Time  ≈ O(n · P), Space ≈ O(n) recursion depth (+ O(P·n) if storing results), where P is number of produced permutations.
 *       With "include duplicates" on inputs with repeated characters, P can reach n! (with duplicates included).
 *   - Iterative (Heap's algorithm for includeDuplicates=true, lexicographic nextPermutation for unique permutations):
 *       Time  ≈ O(n · P), Space ≈ O(n) working array (+ O(P·n) if storing results).
 *   In both approaches, asymptotics are factorial in n; iterative may have better constants. For large n (e.g., n ≥ 9), expect very large output sizes and runtimes.
 */
public class StringPermutations {

    /**
     * Convenience overload: generate all permutations (including duplicates).
     *
     * @param input input string (non-null)
     * @return list of permutations (may be extremely large)
     * @throws IllegalArgumentException if input is null
     */
    public static List<String> generatePermutations(String input) {
        return generatePermutations(input, true);
    }

    /**
     * Generate permutations using a recursive backtracking algorithm.
     *
     * Contract:
     * - Input: any string (null not allowed). Empty string returns a singleton list [""].
     * - Output: a list containing all permutations; duplicates are included/excluded based on flag.
     * - Errors: throws IllegalArgumentException for null input.
     *
     * @param input             input string
     * @param includeDuplicates if true, include duplicate permutations; if false, produce unique permutations only
     * @return list of permutations
     */
    public static List<String> generatePermutations(String input, boolean includeDuplicates) {
        if (input == null) {
            throw new IllegalArgumentException("input must not be null");
        }
        // Mathematically, permutations("") = [""] (1 permutation: empty string)
        if (input.isEmpty()) {
            List<String> base = new ArrayList<>();
            base.add("");
            return base;
        }

        List<String> results = new ArrayList<>();
        char[] arr = input.toCharArray();
        permuteRecursive(arr, 0, results, includeDuplicates);
        return results;
    }

    // Recursive helper that permutes arr starting at index 'pos'
    private static void permuteRecursive(char[] arr, int pos, List<String> out, boolean includeDuplicates) {
        if (pos == arr.length - 1) {
            out.add(new String(arr));
            return;
        }

        // Track which characters we've placed at position 'pos' when excluding duplicates
        Set<Character> usedAtThisPos = includeDuplicates ? null : new HashSet<>();

        for (int i = pos; i < arr.length; i++) {
            if (!includeDuplicates) {
                char ch = arr[i];
                if (usedAtThisPos.contains(ch)) continue; // skip duplicate branch
                usedAtThisPos.add(ch);
            }

            swap(arr, pos, i);
            permuteRecursive(arr, pos + 1, out, includeDuplicates);
            swap(arr, pos, i); // backtrack
        }
    }

    private static void swap(char[] arr, int i, int j) {
        if (i == j) return;
        char tmp = arr[i];
        arr[i] = arr[j];
        arr[j] = tmp;
    }

    /**
     * Generate permutations using a non-recursive algorithm.
     * - If includeDuplicates is true: use Heap's algorithm (iterative) which will generate duplicates
     *   when the input contains repeated characters.
     * - If includeDuplicates is false: use lexicographic nextPermutation starting from sorted order,
     *   which enumerates each unique permutation exactly once for inputs with repeated characters.
     *
     * @param input             input string (non-null)
     * @param includeDuplicates whether to include duplicates
     * @return list of permutations (order depends on algorithm)
     */
    public static List<String> generatePermutationsIterative(String input, boolean includeDuplicates) {
        if (input == null) {
            throw new IllegalArgumentException("input must not be null");
        }
        if (input.isEmpty()) {
            List<String> base = new ArrayList<>();
            base.add("");
            return base;
        }

        if (includeDuplicates) {
            return heapPermutationsIterative(input);
        } else {
            return lexicographicUniquePermutations(input);
        }
    }

    // Iterative Heap's algorithm (generates all permutations; duplicates included if input has repeats)
    private static List<String> heapPermutationsIterative(String input) {
        char[] a = input.toCharArray();
        int n = a.length;
        int[] c = new int[n];
        Arrays.fill(c, 0);

        List<String> out = new ArrayList<>();
        out.add(new String(a));
        int i = 0;
        while (i < n) {
            if (c[i] < i) {
                if ((i & 1) == 0) swap(a, 0, i); else swap(a, c[i], i);
                out.add(new String(a));
                c[i]++;
                i = 0;
            } else {
                c[i] = 0;
                i++;
            }
        }
        return out;
    }

    // Lexicographic enumeration starting from sorted array: yields each unique permutation exactly once
    private static List<String> lexicographicUniquePermutations(String input) {
        char[] a = input.toCharArray();
        Arrays.sort(a);
        List<String> out = new ArrayList<>();
        out.add(new String(a));
        while (nextPermutation(a)) {
            out.add(new String(a));
        }
        return out;
    }

    // Standard next_permutation for char[] (strictly increasing comparator)
    private static boolean nextPermutation(char[] a) {
        int i = a.length - 2;
        while (i >= 0 && a[i] >= a[i + 1]) i--;
        if (i < 0) return false;
        int j = a.length - 1;
        while (a[j] <= a[i]) j--;
        swap(a, i, j);
        // reverse suffix
        for (int l = i + 1, r = a.length - 1; l < r; l++, r--) {
            swap(a, l, r);
        }
        return true;
    }

    /**
     * Simple benchmarking helper.
     */
    private static class BenchmarkResult {
        final long nanos;
        final int count;
        final String label;
        BenchmarkResult(long nanos, int count, String label) {
            this.nanos = nanos; this.count = count; this.label = label;
        }
    }

    private static BenchmarkResult benchmarkRecursive(String s, boolean includeDuplicates) {
        long t0 = System.nanoTime();
        List<String> res = generatePermutations(s, includeDuplicates);
        long t1 = System.nanoTime();
        return new BenchmarkResult(t1 - t0, res.size(), "recursive");
    }

    private static BenchmarkResult benchmarkIterative(String s, boolean includeDuplicates) {
        long t0 = System.nanoTime();
        List<String> res = generatePermutationsIterative(s, includeDuplicates);
        long t1 = System.nanoTime();
        return new BenchmarkResult(t1 - t0, res.size(), "iterative");
    }

    private static void printSample(List<String> list, int max) {
        int toShow = Math.min(max, list.size());
        for (int i = 0; i < toShow; i++) {
            System.out.println(list.get(i));
        }
        if (list.size() > toShow) {
            System.out.println("... (" + (list.size() - toShow) + " more)");
        }
    }

    /**
     * CLI entrypoint.
     * @param args args[0]=input string, args[1]=includeDuplicates (optional),
     *             args[2]=algorithm (recursive|iterative|both, optional), args[3]=benchmark (optional)
     */
    public static void main(String[] args) {
        if (args.length < 1 || args.length > 4) {
            System.out.println("Usage: java twitter.StringPermutations \"<string>\" [includeDuplicates] [algorithm] [benchmark]");
            System.out.println(" - includeDuplicates: true|false (default: false)");
            System.out.println(" - algorithm: recursive | iterative | both (default: recursive)");
            System.out.println(" - benchmark: true|false (default: true if algorithm=both, else false)");
            return;
        }

        String input = args[0];
        boolean includeDuplicates = false; // default: exclude duplicates for practicality
        if (args.length >= 2) {
            includeDuplicates = Boolean.parseBoolean(args[1]);
        }
        String algorithm = (args.length >= 3) ? args[2].toLowerCase() : "recursive";
        boolean benchmark = (args.length >= 4) ? Boolean.parseBoolean(args[3]) : "both".equals(algorithm);

        if (input == null) {
            System.err.println("Error: input must not be null");
            return;
        }
        if (input.isEmpty()) {
            System.out.println("Empty input has 1 permutation: the empty string \"\".");
        }

        try {
            switch (algorithm) {
                case "recursive": {
                    List<String> perms = generatePermutations(input, includeDuplicates);
                    System.out.println("Total permutations: " + perms.size());
                    printSample(perms, 50);
                    if (benchmark) {
                        BenchmarkResult br = benchmarkRecursive(input, includeDuplicates);
                        System.out.printf("[Timing] recursive: %,d ns (%.3f ms) for %d permutations%n",
                                br.nanos, br.nanos / 1_000_000.0, br.count);
                    }
                    break;
                }
                case "iterative": {
                    List<String> perms = generatePermutationsIterative(input, includeDuplicates);
                    System.out.println("Total permutations: " + perms.size());
                    printSample(perms, 50);
                    if (benchmark) {
                        BenchmarkResult br = benchmarkIterative(input, includeDuplicates);
                        System.out.printf("[Timing] iterative: %,d ns (%.3f ms) for %d permutations%n",
                                br.nanos, br.nanos / 1_000_000.0, br.count);
                    }
                    break;
                }
                case "both": {
                    if (!benchmark) {
                        // Ensure we benchmark when comparing
                        benchmark = true;
                    }
                    BenchmarkResult br1 = benchmarkRecursive(input, includeDuplicates);
                    BenchmarkResult br2 = benchmarkIterative(input, includeDuplicates);
                    System.out.printf("Recursive: %,d perms in %,d ns (%.3f ms)%n", br1.count, br1.nanos, br1.nanos / 1_000_000.0);
                    System.out.printf("Iterative: %,d perms in %,d ns (%.3f ms)%n", br2.count, br2.nanos, br2.nanos / 1_000_000.0);
                    if (br1.count != br2.count) {
                        System.out.println("Note: counts differ due to duplicate handling and algorithm differences.");
                    }
                    break;
                }
                default:
                    System.err.println("Error: unknown algorithm '" + algorithm + "'. Use recursive | iterative | both.");
            }
        } catch (IllegalArgumentException ex) {
            System.err.println("Error: " + ex.getMessage());
        } catch (OutOfMemoryError oom) {
            System.err.println("Error: ran out of memory while generating permutations. Try a shorter string or exclude duplicates.");
        }
    }
}
