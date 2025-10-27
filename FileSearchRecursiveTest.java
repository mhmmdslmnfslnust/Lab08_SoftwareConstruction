package twitter;

import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class FileSearchRecursiveTest {

    private Path tempRoot;

    @Before
    public void setup() throws IOException {
        tempRoot = Files.createTempDirectory("filesearch-test");
    }

    @After
    public void cleanup() throws IOException {
        // Recursively delete temp dir
        if (tempRoot != null && Files.exists(tempRoot)) {
            Files.walk(tempRoot)
                 .sorted((a,b) -> b.getNameCount() - a.getNameCount()) // delete children first
                 .forEach(p -> {
                     try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                 });
        }
    }

    // Use reflection to call the private recursive helper
    private List<String> invokeFind(File directory, String targetName, boolean caseSensitive) throws Exception {
        Method m = FileSearch.class.getDeclaredMethod("findFilesRecursively", File.class, String.class, List.class, boolean.class);
        m.setAccessible(true);
        List<String> out = new ArrayList<>();
        m.invoke(null, directory, targetName, out, caseSensitive);
        return out;
    }

    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // enable with -ea
    }

    @Test
    public void testNoMatches() throws Exception {
        // create structure without the target
        Files.createDirectories(tempRoot.resolve("a/b"));
        Files.createFile(tempRoot.resolve("a/file1.txt"));
        Files.createFile(tempRoot.resolve("a/b/file2.txt"));
        List<String> found = invokeFind(tempRoot.toFile(), "missing.txt", false);
        assertTrue(found.isEmpty());
    }

    @Test
    public void testSingleMatch() throws Exception {
        Files.createDirectories(tempRoot.resolve("x"));
        Path target = Files.createFile(tempRoot.resolve("x/notes.txt"));
        List<String> found = invokeFind(tempRoot.toFile(), "notes.txt", false);
        assertEquals(1, found.size());
        assertEquals(target.toFile().getAbsolutePath(), found.get(0));
    }

    @Test
    public void testMultipleMatchesAcrossSubdirs() throws Exception {
        Files.createDirectories(tempRoot.resolve("d1/d2"));
        Path t1 = Files.createFile(tempRoot.resolve("d1/target.TXT"));
        Path t2 = Files.createFile(tempRoot.resolve("d1/d2/target.txt"));
        List<String> foundCaseInsensitive = invokeFind(tempRoot.toFile(), "target.txt", false);
        assertEquals(2, foundCaseInsensitive.size());
        assertTrue(foundCaseInsensitive.contains(t1.toFile().getAbsolutePath()));
        assertTrue(foundCaseInsensitive.contains(t2.toFile().getAbsolutePath()));

        List<String> foundCaseSensitive = invokeFind(tempRoot.toFile(), "target.txt", true);
        assertEquals(1, foundCaseSensitive.size());
        assertEquals(t2.toFile().getAbsolutePath(), foundCaseSensitive.get(0));
    }

    @Test
    public void testInvalidDirectory() throws Exception {
        File invalid = new File(tempRoot.toFile(), "does-not-exist");
        List<String> found = invokeFind(invalid, "anything.txt", false);
        assertTrue(found.isEmpty());
    }
}
