import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public class Main {

    // ---------- File functions ----------

    // Reads the whole file into one string
    public static String readFile(String path) throws IOException {
        return Files.readString(Paths.get(path));
    }

    // Writes a string into a file (creates the folder if needed)
    public static void writeFile(String path, String text) throws IOException {
        Path p = Paths.get(path);
        if (p.getParent() != null) {
            Files.createDirectories(p.getParent());
        }
        Files.writeString(p, text);
    }

    // ---------- Compression ----------

    // Compresses the whole text: every line separately, line breaks stay as they are
    public static String compress(String text) {
        String[] lines = text.split("\n", -1);
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < lines.length; i++) {
            if (i > 0) {
                result.append("\n");
            }
            result.append(compressLine(lines[i]));
        }
        return result.toString();
    }

    // Compresses one line: "AAAB" -> "3A1B"
    public static String compressLine(String line) {
        StringBuilder result = new StringBuilder();
        int i = 0;
        while (i < line.length()) {
            char c = line.charAt(i);
            int count = 0;
            while (i < line.length() && line.charAt(i) == c) {
                count++;
                i++;
            }
            result.append(count).append(escapeChar(c));
        }
        return result.toString();
    }

    // Digits and backslash get a backslash before them: '1' -> "\1", '\' -> "\\"
    public static String escapeChar(char c) {
        if (isDigit(c) || c == '\\') {
            return "\\" + c;
        }
        return String.valueOf(c);
    }

    public static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    // ---------- Decompression ----------

    // Restores the whole text, line by line
    public static String decompress(String compressed) {
        String[] lines = compressed.split("\n", -1);
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < lines.length; i++) {
            if (i > 0) {
                result.append("\n");
            }
            result.append(decompressLine(lines[i], i + 1));
        }
        return result.toString();
    }

    // Restores one line: "3A1B" -> "AAAB". Throws an error if the line is corrupted.
    public static String decompressLine(String line, int lineNumber) {
        StringBuilder result = new StringBuilder();
        int i = 0;
        while (i < line.length()) {
            // 1. read the count (can have many digits, like 12)
            if (!isDigit(line.charAt(i))) {
                throw new IllegalArgumentException("Line " + lineNumber + ", position " + (i + 1)
                        + ": '" + line.charAt(i) + "' has no count before it");
            }
            String countText = "";
            while (i < line.length() && isDigit(line.charAt(i))) {
                countText += line.charAt(i);
                i++;
            }
            if (i >= line.length()) {
                throw new IllegalArgumentException("Line " + lineNumber
                        + ": incomplete count '" + countText + "' at end of line");
            }
            if (countText.length() > 6 || Integer.parseInt(countText) == 0) {
                throw new IllegalArgumentException("Line " + lineNumber
                        + ": count must be from 1 to 999999");
            }
            int count = Integer.parseInt(countText);

            // 2. read the character (it can be escaped with a backslash)
            char c = line.charAt(i);
            if (c == '\\') {
                i++;
                if (i >= line.length()) {
                    throw new IllegalArgumentException("Line " + lineNumber
                            + ": '\\' at end of line has no character after it");
                }
                c = line.charAt(i);
                if (!isDigit(c) && c != '\\') {
                    throw new IllegalArgumentException("Line " + lineNumber + ", position " + (i + 1)
                            + ": wrong escape '\\" + c + "'");
                }
            }
            i++;

            // 3. repeat the character 'count' times
            result.append(String.valueOf(c).repeat(count));
        }
        return result.toString();
    }

    // ---------- Statistics ----------

    // Percent of saved space (negative if the file became bigger)
    public static double calculatePercent(int originalSize, int compressedSize) {
        if (originalSize == 0) {
            return 0.0;
        }
        return (originalSize - compressedSize) * 100.0 / originalSize;
    }

    // Builds the report text
    public static String buildReport(String inputName, int originalSize,
                                     String outputName, int compressedSize) {
        int saved = originalSize - compressedSize;
        double percent = calculatePercent(originalSize, compressedSize);
        String status = "SUCCESS";
        if (compressedSize > originalSize) {
            status = "WARNING - compression made the file BIGGER";
        }
        return "=== COMPRESSION REPORT ===\n"
                + "Input File:       " + inputName + " (" + originalSize + " chars)\n"
                + "Output File:      " + outputName + " (" + compressedSize + " chars)\n"
                + "Space Saved:      " + saved + " chars (" + String.format(java.util.Locale.US, "%.2f", percent) + "%)\n"
                + "Status:           " + status + "\n";
    }

    // ---------- Program modes ----------

    // Mode A: raw_input.txt -> compressed.txt + stats_output.txt
    public static void runCompression() throws IOException {
        String original = readFile("input/raw_input.txt");
        String compressed = compress(original);
        writeFile("output/compressed.txt", compressed);
        String report = buildReport("raw_input.txt", original.length(),
                "compressed.txt", compressed.length());
        writeFile("output/stats_output.txt", report);
        System.out.println(report);
    }

    // Mode B: compressed.txt -> restored.txt (shows a clear error if the file is corrupted)
    public static void runDecompression() throws IOException {
        String compressed = readFile("output/compressed.txt");
        try {
            String restored = decompress(compressed);
            writeFile("output/restored.txt", restored);
            System.out.println("Done. Restored text saved to output/restored.txt");
        } catch (IllegalArgumentException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);
        System.out.println("1 - Compress");
        System.out.println("2 - Decompress");
        System.out.print("Choose mode: ");
        String choice = scanner.nextLine().trim();
        if (choice.equals("1")) {
            runCompression();
        } else if (choice.equals("2")) {
            runDecompression();
        } else {
            System.out.println("Please enter 1 or 2.");
        }
    }
}
