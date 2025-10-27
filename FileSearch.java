package twitter;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * FileSearch
 * ----------
 * A utility program that recursively searches for a file name starting from a given directory.
 *
 * Usage:
 *   java twitter.FileSearch <directory-path> <file-name> [caseSensitive]
 *
 * Examples:
 *   java twitter.FileSearch "C:/Users/Suleman/Documents" "notes.txt"
 *   java twitter.FileSearch "C:/Users/Suleman/Documents" "notes.txt" true
 *
 * Features:
 *   - Uses recursion to traverse all subdirectories.
 *   - Optionally performs case-sensitive or case-insensitive search.
 *   - Prints all occurrences of the target file with absolute paths.
 *   - Includes meaningful variable names, error handling, and clear documentation.
 */
public class FileSearch {

    /**
     * Recursively searches for files matching a specific name.
     *
     * @param directory     The directory from which to start the search.
     * @param targetName    The file name to search for.
     * @param foundPaths    A list to store absolute paths of matching files.
     * @param caseSensitive If true, performs a case-sensitive search; otherwise, case-insensitive.
     *
     * Preconditions:
     *   - 'directory' must not be null and should exist.
     *   - 'targetName' must not be null or empty.
     *
     * Postconditions:
     *   - 'foundPaths' will contain all paths of files matching the target name.
     */
    private static void findFilesRecursively(File directory, String targetName, List<String> foundPaths, boolean caseSensitive) {
        if (directory == null || !directory.exists() || !directory.isDirectory()) {
            return; // Defensive check for invalid directories
        }

        File[] filesAndDirs = directory.listFiles();
        if (filesAndDirs == null) {
            // This can occur due to permission issues or I/O errors
            return;
        }

        for (File entry : filesAndDirs) {
            try {
                if (entry.isDirectory()) {
                    // Recursive call for subdirectory
                    findFilesRecursively(entry, targetName, foundPaths, caseSensitive);
                } else {
                    // File match check (case-sensitive or not)
                    boolean isMatch = caseSensitive
                            ? entry.getName().equals(targetName)
                            : entry.getName().equalsIgnoreCase(targetName);

                    if (isMatch) {
                        foundPaths.add(entry.getAbsolutePath());
                    }
                }
            } catch (SecurityException e) {
                // Skip folders or files that cause permission issues
                System.err.println("Access denied: " + entry.getAbsolutePath());
            }
        }
    }

    /**
     * Main entry point of the program.
     * Reads command-line arguments, validates them, invokes the recursive search, and prints results.
     *
     * @param args Command-line arguments:
     *             args[0] = directory path
     *             args[1] = file name to search for
     *             args[2] (optional) = "true" or "false" indicating case sensitivity
     */
    public static void main(String[] args) {
        // Validate argument count
        if (args.length < 2 || args.length > 3) {
            System.out.println("Usage: java twitter.FileSearch <directory-path> <file-name> [caseSensitive]");
            System.out.println("Example: java twitter.FileSearch \"C:/Users/Suleman/Documents\" \"example.txt\" true");
            return;
        }

        String directoryPath = args[0];
        String targetFileName = args[1];
        boolean caseSensitive = false; // default: case-insensitive

        // Optional third argument
        if (args.length == 3) {
            caseSensitive = Boolean.parseBoolean(args[2]);
        }

        File rootDirectory = new File(directoryPath);

        // Validate directory existence
        if (!rootDirectory.exists() || !rootDirectory.isDirectory()) {
            System.err.println("Error: Invalid directory path.");
            return;
        }

        List<String> foundPaths = new ArrayList<>();

        // Perform recursive search
        findFilesRecursively(rootDirectory, targetFileName, foundPaths, caseSensitive);

        // Display results
        if (foundPaths.isEmpty()) {
            System.out.println("No file found.");
        } else if (foundPaths.size() == 1) {
            System.out.println("File found:");
            System.out.println(foundPaths.get(0));
        } else {
            System.out.println(foundPaths.size() + " files found:");
            for (String path : foundPaths) {
                System.out.println(path);
            }
        }
    }
}
