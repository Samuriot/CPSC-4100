// Jomikael Ruiz
// CPSC 4100 - Algorithms
// Assignment #1
// Jan. 31st, 2025

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class CliqueDetector {
    static int N, M;

    // Pre-condition: connections is a valid 2D ArrayList, visited is a valid HashSet
    // Post-condition: the node's index with the smallest amount of edges will be returned
    static int getMinEdges(ArrayList<ArrayList<Integer>> connections, HashSet<Integer> visited) {
        int count = 0;
        if(!visited.isEmpty()) {
            while(count < N && visited.contains(count))
                count++;
        }
        if(count == N) return -1;
        int minConnections = count;
        for(int i = 0; i < N; i++) {
            if(visited.contains(i)) continue;
            if(connections.get(minConnections).size() > connections.get(i).size()) {
                minConnections = i;
            }
        }
        return minConnections;
    }

    // Pre-Condition:connections is a valid 2D ArrayList
    // Post-Condition: a Stack<Integer> object will be returned with the reversed order of node removals
    static Stack<Integer> getReverseOrder(ArrayList<ArrayList<Integer>> connections) {
        Stack<Integer> s = new Stack<Integer>();
        HashSet<Integer> alreadyVisited = new HashSet<Integer>();

        for(int i = 0; i < M; i++) {
            int minEdges = getMinEdges(connections, alreadyVisited);
            if(minEdges == -1) break;

            while(!connections.get(minEdges).isEmpty()) {
                int edge = connections.get(minEdges).getFirst();
                s.push(minEdges);
                s.push(edge);
                connections.get(minEdges).remove(Integer.valueOf(edge));
                connections.get(edge).remove(Integer.valueOf(minEdges));
            }
            alreadyVisited.add(minEdges);
        }
        return s;
    }

    // Pre-Condition: reverseOrder is a valid Stack<Integer> object, assumes reverseOrder is a stack
    //                with an even total size, with each entry representing a node
    // Post-condition: returns the highest calculatable score based on analysis of each clique
    //                 reverseOrder is popped until it is fully empty
    static int calculateScore(Stack<Integer> reverseOrder) {
        int maxScore = 0;
        UF uf = new UF(N);
        int[] degrees = new int[N];

        while(!reverseOrder.empty()) {
            int nodeOne = reverseOrder.pop();
            int nodeTwo = reverseOrder.pop();
            uf.union(nodeOne, nodeTwo);

            degrees[nodeOne]++;
            degrees[nodeTwo]++;

            int cliqueSize = uf.getSize(nodeOne);
            int minDegree = Math.min(degrees[nodeOne], degrees[nodeTwo]);

            for(int i = 0; i < N; i++) {
                if(degrees[i] == 0) continue;
                if(uf.connected(i, nodeOne) || uf.connected(i, nodeTwo)) {
                    minDegree = Math.min(minDegree, degrees[i]);
                }
            }
            maxScore = Math.max(maxScore, (cliqueSize * minDegree));
        }
        return maxScore;
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Please provide the input filename as the first argument.");
            System.exit(1);
        }

        try {
            BufferedReader br = new BufferedReader(new FileReader(args[0]));
            // Read N and M
            String[] tokens = br.readLine().split("\\s+");
            N = Integer.parseInt(tokens[0]);
            M = Integer.parseInt(tokens[1]);

            ArrayList<ArrayList<Integer>> connections = new ArrayList<ArrayList<Integer>>(N);
            for(int i = 0; i < N; i++) {
                connections.add(new ArrayList<Integer>());
            }

            // Read edges
            for (int i = 0; i < M; i++) {
                tokens = br.readLine().split("\\s+");
                int x = Integer.parseInt(tokens[0]);
                int y = Integer.parseInt(tokens[1]);
                // your code here
                connections.get(x-1).add(y-1);
                connections.get(y-1).add(x-1);
            }
            br.close();

            int maxScore = 0;
            // your code here

            Stack<Integer> reverseOrder = getReverseOrder(connections);
            maxScore = calculateScore(reverseOrder);

            // Output the result
            System.out.println("Score is: " + maxScore);
        } catch (IOException e) {
            System.err.println("An error occurred while reading the input file:");
            e.printStackTrace();
            System.exit(1);
        }
    }
}

// Union Find Class, representing a Weighted Quick-Union Class
// with path compression to prevent expansion of big trees
class UF {
    private int[] ids;
    private int[] sizes;

    public UF(int N) {
        ids = new int[N];
        sizes = new int[N];
        for (int i = 0; i < N; i++) {
            ids[i] = i;
            sizes[i] = 1;
        }
    }

    public int find(int i) {
        while(i != ids[i]) {
            ids[i] = ids[ids[i]];
            i = ids[i];
        }
        return i;
    }

    public void union(int p, int q) {
        int i = find(p);
        int j = find(q);
        if (i == j) return;
        if (sizes[i] < sizes[j]) {
            ids[i] = j;
            sizes[j] += sizes[i];
        } else {
            ids[j] = i;
            sizes[i] += sizes[j];
        }
    }

    public boolean connected(int p, int q) {
        return find(p) == find(q);
    }

    public int getSize(int i) {
        return sizes[find(i)];
    }

}
