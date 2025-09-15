//import java.io.FileWriter;
//import java.io.IOException;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//import java.util.Random;
//
//public class GenerateTestCase {
//    public static void main(String[] args) {
//        int N = 100000;
//        int M = 30000;
//        String testFileName = "test_large.txt";
//        String solutionFileName = "test_large_solution.txt";
//
//        try {
//            // Generate the test file and get the list of match positions
//            List<Integer> matchPositions = generateTestFile(N, M, testFileName);
//
//            // Generate the solution file
//            generateSolutionFile(matchPositions, solutionFileName);
//
//            System.out.println("Test case and solution generated successfully!");
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
//
//    private static List<Integer> generateTestFile(int N, int M, String fileName) throws IOException {
//        List<Integer> matchPositions = new ArrayList<>();
//
//        try (FileWriter writer = new FileWriter(fileName)) {
//            // Write N and M on the first line
//            writer.write(N + " " + M + "\n");
//
//            Random random = new Random(42); // Fixed seed for reproducibility
//
//            // Create a pattern that will repeat a few times
//            int[] pattern = new int[100];
//            for (int i = 0; i < pattern.length; i++) {
//                pattern[i] = random.nextInt(100) + 1; // Values between 1 and 100
//            }
//
//            // Get the y-compressed pattern for comparison
//            int[] compressedPattern = compressY(pattern);
//
//            // Array to hold the historical data for later comparison
//            int[] historicalData = new int[N];
//
//            // Write N historical prices
//            for (int i = 0; i < N; i++) {
//                // Insert the pattern at specific locations
//                if (i % 10000 == 5000) {
//                    // Record this position as a potential match
//                    matchPositions.add(i + 1); // +1 because positions are 1-indexed in the output
//
//                    // Insert the pattern with a transformation that keeps values in range [1,100]
//                    int offset = random.nextInt(20) + 1;
//                    for (int j = 0; j < pattern.length && i < N; j++, i++) {
//                        // Ensure values stay within [1,100] range
//                        int newValue = pattern[j] + offset;
//                        if (newValue > 100) {
//                            newValue = 1 + (newValue % 100);
//                        }
//                        writer.write(newValue + "\n");
//                        if (i < N) historicalData[i] = newValue;
//                    }
//                    i--; // Adjust for the loop increment
//                } else {
//                    int value = random.nextInt(100) + 1;
//                    writer.write(value + "\n");
//                    historicalData[i] = value;
//                }
//            }
//
//            // Create M recent prices (using the same pattern with another transformation)
//            int[] recentData = new int[M];
//            int offset = random.nextInt(20) + 1;
//            for (int i = 0; i < M; i++) {
//                if (i < pattern.length) {
//                    // Ensure values stay within [1,100] range
//                    int newValue = pattern[i] + offset;
//                    if (newValue > 100) {
//                        newValue = 1 + (newValue % 100);
//                    }
//                    writer.write(newValue + "\n");
//                    recentData[i] = newValue;
//                } else {
//                    int value = random.nextInt(100) + 1;
//                    writer.write(value + "\n");
//                    recentData[i] = value;
//                }
//            }
//
//            // Get the y-compressed recent data for comparison
//            int[] compressedRecent = compressY(Arrays.copyOfRange(recentData, 0, Math.min(M, 100)));
//
//            // Validate our match positions by checking the patterns
//            List<Integer> validatedMatches = new ArrayList<>();
//            for (int pos : matchPositions) {
//                if (pos + 100 <= N) { // Ensure we have enough space for the pattern
//                    int[] segment = Arrays.copyOfRange(historicalData, pos - 1, pos - 1 + 100);
//                    int[] compressedSegment = compressY(segment);
//
//                    // If the compressed patterns match, this is a valid match position
//                    if (Arrays.equals(compressedSegment, compressedRecent)) {
//                        validatedMatches.add(pos);
//                    }
//                }
//            }
//
//            // Also look for any other matches we might have missed
//            for (int i = 0; i <= N - 100; i++) {
//                if (!validatedMatches.contains(i + 1)) { // Skip already validated positions
//                    int[] segment = Arrays.copyOfRange(historicalData, i, i + 100);
//                    int[] compressedSegment = compressY(segment);
//
//                    if (Arrays.equals(compressedSegment, compressedRecent)) {
//                        validatedMatches.add(i + 1);
//                    }
//                }
//            }
//
//            return validatedMatches;
//        }
//    }
//
//    private static void generateSolutionFile(List<Integer> matchPositions, String fileName) throws IOException {
//        try (FileWriter writer = new FileWriter(fileName)) {
//            // Sort the match positions in ascending order
//            matchPositions.sort(Integer::compareTo);
//
//            // Write the match positions separated by space
//            for (int i = 0; i < matchPositions.size(); i++) {
//                writer.write(matchPositions.get(i).toString());
//                if (i < matchPositions.size() - 1) {
//                    writer.write(" ");
//                }
//            }
//        }
//    }
//
//    // Function to compute the y-compressed pattern
//    private static int[] compressY(int[] arr) {
//        if (arr.length == 0) return new int[0];
//
//        int[] result = new int[arr.length];
//        int min = Arrays.stream(arr).min().getAsInt();
//
//        // Find all unique values and assign them indices in sorted order
//        int[] uniqueValues = Arrays.stream(arr).distinct().sorted().toArray();
//
//        // Create a mapping from values to their compressed index
//        for (int i = 0; i < arr.length; i++) {
//            for (int j = 0; j < uniqueValues.length; j++) {
//                if (arr[i] == uniqueValues[j]) {
//                    result[i] = j;
//                    break;
//                }
//            }
//        }
//
//        return result;
//    }
//}