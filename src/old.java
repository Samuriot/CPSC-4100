//// Jomikael Ruiz
//// CSPC-4100 Algorithms
//// FindAllMatches.java
//// Mar 17, 2025
//
//import java.io.*;
//import java.util.*;
//
//public class old {
//
//    static int N, M;
//    static long[] pos;
//
//
//    @SuppressWarnings("unchecked")
//    // radixSort that places values into a bucket
//    static ArrayList<ArrayList<Integer>> radixSort(int[] arr) {
//        ArrayList[] buckets = new ArrayList[101];
//        for(int i = 0; i <= 100; i++) {
//            buckets[i] = new ArrayList<Integer>();
//        }
//        for(int i = 0; i < arr.length; i++) {
//            buckets[arr[i]].add(i);
//        }
//        ArrayList<ArrayList<Integer>> returnVal = new ArrayList<>();
//        for(int i = 0; i <= 100; i++) {
//            if(buckets[i].isEmpty()) {
//                continue;
//            }
//            returnVal.add(buckets[i]);
//        }
//        return returnVal;
//    }
//
//    // hashing function to keep track of patterns
//    static long hash(ArrayList<ArrayList<Integer>> arr) {
//        long hash = 0;
//        for(int i = 0; i < arr.size(); i++) {
//            long total = (long)Math.pow(i + 1, 10);
//            long sum = 0;
//            for(int j = 0; j < arr.get(i).size(); j++) {
//                sum += (pos[arr.get(i).get(j)] + 97);
//            }
//            hash += (total * sum);
//        }
//        return hash;
//    }
//
//    public static void main(String[] args) throws IOException {
//        if (args.length != 1) {
//            System.out.println("Usage: java FindAllMatches.java <test_file_name>");
//            return;
//        }
//
//        BufferedReader in = new BufferedReader(new FileReader(args[0]));
//        String[] head = in.readLine().split(" ");
//        N = Integer.parseInt(head[0]);
//        M = Integer.parseInt(head[1]);
//
//        // pos array for hashing function
//        pos = new long[M];
//        // O(M)
//        for(int i = 0; i < M; i++) {
//            if(i == 0) {
//                pos[i] = 97;
//            } else {
//                pos[i] = 97L * i;
//            }
//        }
//        // keeps track of all N variables from input
//        int[] historic = new int[N];
//        // keeps track of all M variables from input
//        int[] recent = new int[M];
//
//        // O(N)
//        for (int i = 0; i < N; i++) {
//            int n = Integer.parseInt(in.readLine());
//            historic[i] = n;
//        }
//
//        // O(M)
//        for (int i = 0; i < M; i++) {
//            int m = Integer.parseInt(in.readLine());
//            recent[i] = m;
//        }
//        in.close();
//
//        // YOUR CODE
//        // sort recent via radix sort and return the index in bags, then hash all those values
//        ArrayList<ArrayList<Integer>> ranks = radixSort(recent);
//        ArrayList<Integer> result = new ArrayList<>();
//        long recentHash = hash(ranks);
//
//        // O(N-M)
//        for(int i = 0; i <= N - M; i++) {
//            // creates the subset window with the values of historic
//            int[] subset = new int[M];
//            int count = 0;
//            for(int j = i; j < i + M; j++) {
//                subset[count] = historic[j];
//                count++;
//            }
//            // O(M): radix sorts the slided window & hashes to get a value
//            ArrayList<ArrayList<Integer>> subsetRanks = radixSort(subset);
//
//            // O(M)
//            long subsetHash = hash(subsetRanks);
//
//            // if there is a match, double check to see if pattern matches
//            if(subsetHash == recentHash) {
//                boolean equal = true;
//                // O(M)
//                for(int j = 0; j < subsetRanks.size(); j++) {
//                    if(subsetRanks.get(j).size() != ranks.get(j).size()) {
//                        equal = false;
//                        break;
//                    }
//                    for(int k = 0; k < subsetRanks.get(j).size(); k++) {
//                        if(!Objects.equals(subsetRanks.get(j).get(k), ranks.get(j).get(k))) {
//                            equal = false;
//                            break;
//                        }
//                    }
//                }
//
//                // if everything matches, print out the index and continue through
//                if(equal) {
//                    result.add(i);
//                }
//            }
//        }
//
//        // Overall Time Complexity: O(NM - M^2)
//        for(int r: result) {
//            System.out.print(r + " ");
//        }
//        System.out.println();
//    }
//}
//
