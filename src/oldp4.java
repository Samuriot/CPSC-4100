//import java.io.BufferedReader;
//import java.io.FileReader;
//import java.io.IOException;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//public class FindAllMatches {
//
//    public static void main(String[] args) {
//        if (args.length != 1) {
//            System.out.println("Usage: java FindAllMatches <input_file>");
//            return;
//        }
//
//        String filename = args[0];
//        try {
//            // Read input file
//            BufferedReader reader = new BufferedReader(new FileReader(filename));
//            String[] params = reader.readLine().split(" ");
//            int N = Integer.parseInt(params[0]);
//            int M = Integer.parseInt(params[1]);
//
//            // Read historical stock prices
//            int[] historicalPrices = new int[N];
//            for (int i = 0; i < N; i++) {
//                historicalPrices[i] = Integer.parseInt(reader.readLine());
//            }
//
//            // Read pattern stock prices
//            int[] patternPrices = new int[M];
//            for (int i = 0; i < M; i++) {
//                patternPrices[i] = Integer.parseInt(reader.readLine());
//            }
//            reader.close();
//
//            // Find all matches using Rabin-Karp algorithm
//            List<Integer> matches = findMatchesRabinKarp(historicalPrices, patternPrices);
//            printMatches(matches);
//
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
//
//    /**
//     * Computes the rank array for a given sequence
//     * The rank represents the position of each value in the sorted sequence (y-compression)
//     */
//    private static int[] computeRanks(int[] values) {
//        int n = values.length;
//        if (n == 0) return new int[0];
//
//        // Create pairs of (value, index)
//        int[][] valuesWithIndices = new int[n][2];
//        for (int i = 0; i < n; i++) {
//            valuesWithIndices[i][0] = values[i];
//            valuesWithIndices[i][1] = i;
//        }
//
//        // Sort the pairs by value
//        Arrays.sort(valuesWithIndices, (a, b) -> Integer.compare(a[0], b[0]));
//
//        // Assign ranks (handling duplicate values)
//        int[] ranks = new int[n];
//        int currentRank = 0;
//        ranks[valuesWithIndices[0][1]] = currentRank;
//
//        for (int i = 1; i < n; i++) {
//            if (valuesWithIndices[i][0] != valuesWithIndices[i - 1][0]) {
//                currentRank++;
//            }
//            ranks[valuesWithIndices[i][1]] = currentRank;
//        }
//
//        return ranks;
//    }
//
//    /**
//     * Computes hash value as specified in the hints:
//     * h = Σ (rank[i] + 1) × (pow[i] + a)
//     * where pow[i] represents weight for position i
//     */
//    private static long computeHash(int[] ranks, int a) {
//        long hash = 0;
//        for (int i = 0; i < ranks.length; i++) {
//            // The +1 is to avoid 0 value when rank is 0
//            // The +a is to avoid 0 value when i is 0
//            hash += (long)(ranks[i] + 1) * (i + a);
//        }
//        return hash;
//    }
//
//    /**
//     * Implementation of Rabin-Karp algorithm for pattern matching with y-compressed values
//     * using the specified hash function from the hints
//     */
//    private static List<Integer> findMatchesRabinKarp(int[] text, int[] pattern) {
//        List<Integer> matches = new ArrayList<>();
//
//        int n = text.length;
//        int m = pattern.length;
//
//        if (m > n) return matches;
//
//        // Compute ranks for the pattern (y-compression)
//        int[] patternRanks = computeRanks(pattern);
//
//        // Compute hash for the pattern
//        int a = 1; // Arbitrary constant as mentioned in hints
//        long patternHash = computeHash(patternRanks, a);
//
//        // Slide the window through the text
//        for (int i = 0; i <= n - m; i++) {
//            // Extract window
//            int[] window = new int[m];
//            System.arraycopy(text, i, window, 0, m);
//
//            // Compute ranks for the window
//            int[] windowRanks = computeRanks(window);
//
//            // Compute hash for the window
//            long windowHash = computeHash(windowRanks, a);
//
//            // If hashes match, verify the pattern
//            if (windowHash == patternHash) {
//                // Verify the pattern (to handle hash collisions)
//                boolean match = true;
//                for (int j = 0; j < m; j++) {
//                    if (windowRanks[j] != patternRanks[j]) {
//                        match = false;
//                        break;
//                    }
//                }
//
//                if (match) {
//                    matches.add(i + 1); // +1 because positions are 1-indexed in output
//                }
//            }
//        }
//
//        return matches;
//    }
//
//    /**
//     * A more efficient implementation that updates the hash while sliding the window
//     * This avoids recomputing ranks for the entire window each time
//     */
//    private static List<Integer> findMatchesRabinKarpEfficient(int[] text, int[] pattern) {
//        List<Integer> matches = new ArrayList<>();
//
//        int n = text.length;
//        int m = pattern.length;
//
//        if (m > n) return matches;
//
//        // Compute ranks for the pattern
//        int[] patternRanks = computeRanks(pattern);
//
//        // Compute hash for the pattern
//        int a = 1; // Arbitrary constant
//        long patternHash = computeHash(patternRanks, a);
//
//        // Process first window
//        int[] firstWindow = new int[m];
//        System.arraycopy(text, 0, firstWindow, 0, m);
//        int[] currentRanks = computeRanks(firstWindow);
//        long windowHash = computeHash(currentRanks, a);
//
//        // Check first window
//        if (windowHash == patternHash) {
//            boolean match = true;
//            for (int j = 0; j < m; j++) {
//                if (currentRanks[j] != patternRanks[j]) {
//                    match = false;
//                    break;
//                }
//            }
//
//            if (match) {
//                matches.add(1); // First position (1-indexed)
//            }
//        }
//
//        // Slide window and update hash efficiently
//        for (int i = 1; i <= n - m; i++) {
//            // Extract new window
//            int[] window = new int[m];
//            System.arraycopy(text, i, window, 0, m);
//
//            // Compute ranks for new window
//            // Note: In a fully optimized version, we would update ranks incrementally
//            // as described in the hints, but this requires more complex tracking of rank changes
//            int[] windowRanks = computeRanks(window);
//
//            // Compute hash for new window
//            windowHash = computeHash(windowRanks, a);
//
//            // If hashes match, verify the pattern
//            if (windowHash == patternHash) {
//                boolean match = true;
//                for (int j = 0; j < m; j++) {
//                    if (windowRanks[j] != patternRanks[j]) {
//                        match = false;
//                        break;
//                    }
//                }
//
//                if (match) {
//                    matches.add(i + 1); // +1 for 1-indexed output
//                }
//            }
//        }
//
//        return matches;
//    }
//
//    private static void printMatches(List<Integer> matches) {
//        if (matches.isEmpty()) {
//            System.out.println();
//            return;
//        }
//
//        StringBuilder result = new StringBuilder();
//        for (int i = 0; i < matches.size(); i++) {
//            result.append(matches.get(i));
//            if (i < matches.size() - 1) {
//                result.append(" ");
//            }
//        }
//        System.out.println(result.toString());
//    }
//}