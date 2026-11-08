import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;

/**
 * Counts words in a text file and compares TreeMap and HashMap execution times.
 */
public class WordCountComparison {
    private static final int TOP_WORD_COUNT = 5;
    private static final int MIN_WORD_LENGTH = 7;

    public static void main(String[] args) {
        String fileName = args.length > 0 ? args[0] : "monte-cristo.txt";

        try {
            List<String> words = readWords(fileName);
            System.out.printf("Loaded %,d words from %s.%n%n", words.size(), fileName);

            long treeMapTime = runTreeMap(words);
            long hashMapTime = runHashMap(words);

            System.out.printf("TreeMap time: %.3f ms%n", treeMapTime / 1_000_000.0);
            System.out.printf("HashMap time: %.3f ms%n", hashMapTime / 1_000_000.0);
        } catch (IOException exception) {
            System.err.println("Could not read \"" + fileName + "\": "
                    + exception.getMessage());
        }
    }

    /**
     * Reads whitespace-separated words once, removes only the four punctuation
     * marks required by the assignment, and converts words to lowercase.
     */
    private static List<String> readWords(String fileName) throws IOException {
        List<String> words = new ArrayList<>();

        try (Scanner input =
                new Scanner(Files.newBufferedReader(Paths.get(fileName)))) {
            while (input.hasNext()) {
                String word = input.next()
                        .replaceAll("[,.?!]", "")
                        .toLowerCase(Locale.ROOT);

                if (!word.isEmpty()) {
                    words.add(word);
                }
            }
        }

        return words;
    }

    private static long runTreeMap(List<String> words) {
        long startTime = System.nanoTime();

        Map<String, Integer> counts = new TreeMap<>();
        countWords(words, counts);
        long endTime = System.nanoTime();
        printTopFive("TreeMap", counts);

        return endTime - startTime;
    }

    private static long runHashMap(List<String> words) {
        long startTime = System.nanoTime();

        Map<String, Integer> counts = new HashMap<>();
        countWords(words, counts);
         long endTime = System.nanoTime();
        printTopFive("HashMap", counts);

        return endTime - startTime;
    }

    private static void countWords(List<String> words, Map<String, Integer> counts) {
        for (String word : words) {
            counts.merge(word, 1, Integer::sum);
        }
    }

    /**
     * Keeps only five candidates while scanning the map. This avoids sorting
     * the entire map just to find five results.
     */
    private static void printTopFive(String mapName, Map<String, Integer> counts) {
        List<Map.Entry<String, Integer>> topFive = new ArrayList<>(TOP_WORD_COUNT);

        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            if (entry.getKey().length() >= MIN_WORD_LENGTH) {
                insertCandidate(topFive, entry);
            }
        }

        System.out.println(mapName + " top five words longer than 6 characters:");
        for (Map.Entry<String, Integer> entry : topFive) {
            System.out.printf("%s: %,d%n", entry.getKey(), entry.getValue());
        }
        System.out.println();
    }

    private static void insertCandidate(
            List<Map.Entry<String, Integer>> topFive,
            Map.Entry<String, Integer> candidate) {

        int position = 0;
        while (position < topFive.size()
                && compareEntries(topFive.get(position), candidate) <= 0) {
            position++;
        }

        if (position < TOP_WORD_COUNT) {
            topFive.add(
                    position,
                    new AbstractMap.SimpleEntry<>(
                            candidate.getKey(), candidate.getValue()));
            if (topFive.size() > TOP_WORD_COUNT) {
                topFive.remove(TOP_WORD_COUNT);
            }
        } else if (topFive.size() < TOP_WORD_COUNT) {
            topFive.add(Map.entry(candidate.getKey(), candidate.getValue()));
        }
    }

    /**
     * Higher counts come first. Alphabetical order breaks equal-count ties so
     * TreeMap and HashMap print the same deterministic result.
     */
    private static int compareEntries(
            Map.Entry<String, Integer> first,
            Map.Entry<String, Integer> second) {

        int countComparison = Integer.compare(second.getValue(), first.getValue());
        if (countComparison != 0) {
            return countComparison;
        }
        return first.getKey().compareTo(second.getKey());
    }
}
