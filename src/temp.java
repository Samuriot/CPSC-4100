import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class temp {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java FindAllMatches.java <input_file>");
            return;
        }

        try {
            // Read input file
            List<String> lines = Files.readAllLines(Paths.get(args[0]));

            // Parse N and M
            String[] firstLine = lines.get(0).split(" ");
            int N = Integer.parseInt(firstLine[0]);
            int M = Integer.parseInt(firstLine[1]);

            // Parse historical and pattern data
            int[] historical = new int[N];
            int[] pattern = new int[M];

            for (int i = 0; i < N; i++) {
                historical[i] = Integer.parseInt(lines.get(i + 1));
            }

            for (int i = 0; i < M; i++) {
                pattern[i] = Integer.parseInt(lines.get(i + N + 1));
            }

            // Find all matches
            List<Integer> matches = findMatches(historical, pattern);

            // Print results
            if (matches.isEmpty()) {
                System.out.println("");
            } else {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < matches.size(); i++) {
                    sb.append(matches.get(i)); // Convert to 1-based indexing
                    if (i < matches.size() - 1) {
                        sb.append(" ");
                    }
                }
                System.out.println(sb.toString());
            }

        } catch (IOException e) {
            System.err.println("Error reading input file: " + e.getMessage());
        }
    }

    private static List<Integer> findMatches(int[] historical, int[] pattern) {
        List<Integer> matches = new ArrayList<>();
        int N = historical.length;
        int M = pattern.length;

        if (M > N) {
            return matches;
        }

        // Get y-compressed pattern
        int[] compressedPattern = yCompress(pattern);

        // Prime number for hash calculation
        final int PRIME = 101;

        // Calculate pattern hash
        long patternHash = calculateHash(compressedPattern, PRIME);

        // Initialize window hash
        int[] window = Arrays.copyOfRange(historical, 0, M);
        int[] compressedWindow = yCompress(window);
        long windowHash = calculateHash(compressedWindow, PRIME);

        // Slide window and check for matches
        for (int i = 0; i <= N - M; i++) {
            // Check hash match
            if (windowHash == patternHash) {
                // Verify actual pattern match
                if (Arrays.equals(compressedWindow, compressedPattern)) {
                    matches.add(i);
                }
            }

            // Slide window if not at the end
            if (i < N - M) {
                // Update window
                for (int j = 0; j < M - 1; j++) {
                    window[j] = window[j + 1];
                }
                window[M - 1] = historical[i + M];

                // Recalculate compressed window
                compressedWindow = yCompress(window);
                windowHash = calculateHash(compressedWindow, PRIME);
            }
        }

        return matches;
    }

    private static int[] yCompress(int[] arr) {
        int n = arr.length;
        int[] compressed = new int[n];

        if (n == 0) return compressed;

        // Create a copy with index information
        int[][] indexedArr = new int[n][2];
        for (int i = 0; i < n; i++) {
            indexedArr[i][0] = arr[i];
            indexedArr[i][1] = i;
        }

        // Sort using radix sort
        radixSort(indexedArr);

        // Assign ranks
        int rank = 0;
        compressed[indexedArr[0][1]] = rank;

        for (int i = 1; i < n; i++) {
            // If current value is different from previous, increment rank
            if (indexedArr[i][0] != indexedArr[i-1][0]) {
                rank++;
            }
            compressed[indexedArr[i][1]] = rank;
        }

        return compressed;
    }

    private static long calculateHash(int[] arr, int prime) {
        long hash = 0;
        for (int i = 0; i < arr.length; i++) {
            hash = (hash * prime + arr[i]) % Long.MAX_VALUE;
        }
        return hash;
    }

    // Radix sort implementation for the indexed array
    private static void radixSort(int[][] arr) {
        // Find the maximum number to know number of digits
        int max = Integer.MIN_VALUE;
        for (int[] num : arr) {
            if (num[0] > max) {
                max = num[0];
            }
        }

        // Do counting sort for every digit
        for (int exp = 1; max / exp > 0; exp *= 10) {
            countingSort(arr, exp);
        }
    }

    private static void countingSort(int[][] arr, int exp) {
        int n = arr.length;
        int[][] output = new int[n][2];
        int[] count = new int[10];

        // Store count of occurrences in count[]
        for (int i = 0; i < n; i++) {
            count[(arr[i][0] / exp) % 10]++;
        }

        // Change count[i] so that count[i] now contains
        // actual position of this digit in output[]
        for (int i = 1; i < 10; i++) {
            count[i] += count[i - 1];
        }

        // Build the output array
        for (int i = n - 1; i >= 0; i--) {
            int digit = (arr[i][0] / exp) % 10;
            output[count[digit] - 1][0] = arr[i][0];
            output[count[digit] - 1][1] = arr[i][1];
            count[digit]--;
        }

        // Copy the output array to arr[]
        for (int i = 0; i < n; i++) {
            arr[i][0] = output[i][0];
            arr[i][1] = output[i][1];
        }
    }
}