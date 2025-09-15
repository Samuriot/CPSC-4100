// Jomikael Ruiz
// CSPC-4100 Algorithms
// FindAllMatches.java
// Mar 17, 2025

import java.io.*;
import java.util.*;

public class FindAllMatches {

    static int N, M;

    // radixSort to make sure that two arrays are equal after hash value is equal
    @SuppressWarnings("unchecked")
    static ArrayList<ArrayList<Integer>> radixSort(int[] arr) {
        ArrayList[] buckets = new ArrayList[101];
        for(int i = 0; i <= 100; i++) {
            buckets[i] = new ArrayList<Integer>();
        }
        for(int i = 0; i < arr.length; i++) {
            buckets[arr[i]].add(i);
        }
        ArrayList<ArrayList<Integer>> returnVal = new ArrayList<>();
        for(int i = 0; i <= 100; i++) {
            if(buckets[i].isEmpty()) {
                continue;
            }
            returnVal.add(buckets[i]);
        }
        return returnVal;
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.out.println("Usage: java FindAllMatches.java <test_file_name>");
            return;
        }

        BufferedReader in = new BufferedReader(new FileReader(args[0]));
        String[] head = in.readLine().split(" ");
        N = Integer.parseInt(head[0]);
        M = Integer.parseInt(head[1]);
        // keeps track of all N variables from input
        int[] historic = new int[N];
        // keeps track of all M variables from input
        int[] recent = new int[M];

        // O(N)
        for (int i = 0; i < N; i++) {
            int n = Integer.parseInt(in.readLine());
            historic[i] = n;
        }

        // O(M)
        for (int i = 0; i < M; i++) {
            int m = Integer.parseInt(in.readLine());
            recent[i] = m;
        }
        in.close();

        // YOUR CODE
        // sort recent via radix sort and return the index in bags, then hash all those values
        ArrayList<Integer> indexes = new ArrayList<>();

        // radix sort the window and pattern
        // buckets for each pattern and window
        // [0] is the sum of all indexes
        // [1] is the number of points in that index
        int[][] patternBucket = new int[101][2];
        int[][] historicBucket = new int[101][2];

        for(int i = 0; i < M; i++) {
            patternBucket[recent[i]][0] += i;
            patternBucket[recent[i]][1]++;

            historicBucket[historic[i]][0] += i;
            historicBucket[historic[i]][1]++;
        }

        // hash the pattern and window
        long recentHash = 0;
        long windowHash = 0;
        int recentRank = 0;
        int windowRank = 0;
        for(int i = 1; i <= 100; i++) {
            if(patternBucket[i][1] > 0) {
                recentHash += ((recentRank + 1) * (7L * patternBucket[i][0]));
                recentRank++;
            }
            if(historicBucket[i][1] != 0) {
                windowHash += ((windowRank + 1) * (7L * historicBucket[i][0]));
                windowRank++;
            }
        }

        // iterate through all the possible windows
        for (int i = 0; i <= N - M; i++) {
            // if there is a match, double check to see if pattern matches
            if (windowHash == recentHash) {
                // radix sort the array & check
                boolean equal = true;
                int[] window = new int[M];
                int counter = 0;
                for(int j = i; j < i + M; j++) {
                    window[counter] = historic[j];
                    counter++;
                }
                // radix sort to check equality
                ArrayList<ArrayList<Integer>> patternCheck = radixSort(recent);
                ArrayList<ArrayList<Integer>> histCheck = radixSort(window);

                for(int j = 0; j < patternCheck.size(); j++) {
                    if(patternCheck.get(j).size() != histCheck.get(j).size()) {
                        equal = false;
                        break;
                    }
                    for(int k = 0; k < patternCheck.get(j).size(); k++) {
                        if(!Objects.equals(patternCheck.get(j).get(k), histCheck.get(j).get(k))) {
                            equal = false;
                            break;
                        }
                    }
                }

                // if everything matches, print out the index and continue through
                if (equal)  indexes.add(i);
            }

            // update hash
            if(i != N - M) {
                // update first index count
                historicBucket[historic[i]][1]--;
                // update all indices based on removal
                for(int j = 1; j <= 100; j++) {
                    if(historicBucket[j][1] > 0) {
                        for(int k = 0; k < historicBucket[j][1]; k++) {
                            historicBucket[j][0]--;
                        }
                    }
                }

                // take the next index: i + M and add it to the bucket
                // M-1 to prevent index out of bounds error
                historicBucket[historic[i+M]][0] += (M - 1);
                historicBucket[historic[i+M]][1]++;

                // compute the new hash
                windowHash = 0;
                windowRank = 0;
                // computes new hash in O(100)
                for(int j = 0; j <= 100; j++) {
                    if(historicBucket[j][1] > 0) {
                        windowHash += ((windowRank + 1) * (7L * (historicBucket[j][0])));
                        windowRank++;
                    }
                }
            }
        }
        // print out the results from the
        for(int result: indexes) {
            System.out.print(result + " ");
        }
        System.out.println();
    }
}
