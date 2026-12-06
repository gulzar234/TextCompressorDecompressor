import java.io.File;
import java.io.IOException;
import java.util.Arrays;

// Runs all tests from the "tests" folder.
// c01_input.txt + c01_expected.txt -> compression test
// d01_input.txt + d01_expected.txt -> decompression test (expected can be an "ERROR: ..." message)
public class TestRunner {

    // Runs one test, prints PASS or FAIL
    public static boolean runTest(String name) throws IOException {
        String input = Main.readFile("tests/" + name + "_input.txt");
        String expected = Main.readFile("tests/" + name + "_expected.txt");
        String actual;
        if (name.startsWith("c")) {
            actual = Main.compress(input);
            // extra check: decompress must give back the original text
            if (!Main.decompress(actual).equals(input)) {
                actual = "ROUND-TRIP FAILED";
            }
        } else {
            try {
                actual = Main.decompress(input);
            } catch (IllegalArgumentException e) {
                actual = "ERROR: " + e.getMessage();
            }
        }
        boolean ok = actual.equals(expected);
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) {
            System.out.println("   expected: [" + expected + "]");
            System.out.println("   actual:   [" + actual + "]");
        }
        return ok;
    }

    public static void main(String[] args) throws IOException {
        File[] files = new File("tests").listFiles((dir, n) -> n.endsWith("_input.txt"));
        Arrays.sort(files);
        int passed = 0;
        for (File f : files) {
            if (runTest(f.getName().replace("_input.txt", ""))) {
                passed++;
            }
        }
        System.out.println("\nPassed: " + passed + " / " + files.length);
    }
}
