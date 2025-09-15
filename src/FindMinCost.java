// Jomikael Ruiz
// CPSC 4100 - Algorithms
// FindMinCost.java
// March 5th, 2025

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.StringTokenizer;

/*
 Test your code with the provided test cases in \tests
 The command should look like:
    java [your_java_file] [path_to_test_file]

 You can compare your output with the key in tests/key* files
*/
public class FindMinCost {

    public static void main(String[] args) throws IOException {
        BufferedReader f = new BufferedReader(new FileReader(args[0]));
        StringTokenizer st = new StringTokenizer(f.readLine());
        int n = Integer.parseInt(st.nextToken());
        ArrayList<Node> nodes = new ArrayList<Node>();

        // iterate through all nodes
        for (int j = 0; j < n; j++) {
            st = new StringTokenizer(f.readLine());
            int x = Integer.parseInt(st.nextToken());
            int y = Integer.parseInt(st.nextToken());
            // nodes are numbered by order of which they appear
            nodes.add(new Node(x, y));
        }

        /* your code here to calculate the answer*/
        long answer = 0;

        // fill an arraylist with all the edges and their distances to all nodes
        ArrayList<EdgeWeights> weightedEdges = new ArrayList<EdgeWeights>();
        for(int i = 0; i < nodes.size(); i++) {
            for(int j = i + 1; j < nodes.size(); j++) {
                double distanceX = Math.pow(nodes.get(j).getX() - nodes.get(i).getX(), 2);
                double distanceY = Math.pow(nodes.get(j).getY() - nodes.get(i).getY(), 2);
                // weight is not square rooted to avoid rounding errors
                weightedEdges.add(new EdgeWeights(i, j, distanceX + distanceY));
            }
        }
        // sort edges to perform binary search
        weightedEdges.sort(EdgeWeights::weightCompare);

        // iterate through all weightedEdges to find the cheapest cost for towers
        answer = findCheapestCost(weightedEdges, n);

        System.out.println(answer);
    }

    static long findCheapestCost(ArrayList<EdgeWeights> weightedEdges, int numNodes) {

        int left = 0;
        int right = weightedEdges.size() - 1;
        double minWeight = 0;

        while(left <= right) {
            int mid = left + (right-left) / 2;
            // forms the new graph with all the edges until mid
            Graph graph = new Graph(numNodes);
            for(int i = 0; i <= mid; i++) {
                graph.addEdge(weightedEdges.get(i).getNodeOne(), weightedEdges.get(i).getNodeTwo());
            }
            boolean connectedResult = graph.isConnected();
            // test cases: if graph is not fully connected, search for a bigger radius
            if(!connectedResult) {
                left = mid + 1;
            } else {
                // use Bi-Connected Class to check if graph is bi-connected
                // i.e.: if a node is removed, the graph is still fully connected
                Biconnected graphCheck = new Biconnected(graph, numNodes);
                boolean biconnectedResult = graphCheck.hasArticulationPoints();
                if(!biconnectedResult) {
                    // stores the minimum weight in minWeight, then performs a binary search again to check
                    minWeight = weightedEdges.get(mid).getWeight();
                    right = mid - 1;

                } else {
                    // if graph is not bi-connected, use a bigger radius
                    left = mid + 1;
                }
            }
        }
        // convert the result into a long for printing
        return Math.round(minWeight);
    }
}

// Node class that stores the x and y information for each node
// Node are assigned a number via order of import from input file
// i.e., 1st node in file is node 0, 2nd is node 1, etc.
class Node {
    private final int x;
    private final int y;
    Node(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }
    public int getY() {
        return y;
    }
}

// EdgeWeight class that holds the connection between two nodes as well as the weight
class EdgeWeights {
    private final int nodeOne;
    private final int nodeTwo;
    private final double weight;

    EdgeWeights(int nodeOne, int nodeTwo, double weight) {
        this.nodeOne = nodeOne;
        this.nodeTwo = nodeTwo;
        this.weight = weight;
    }

    public int weightCompare(EdgeWeights o) {
        return Double.compare(weight, o.weight);
    }

    public int getNodeOne() {
        return nodeOne;
    }

    public int getNodeTwo() {
        return nodeTwo;
    }

    public double getWeight() {
        return weight;
    }
}

// Graph class that holds each vertex and edge and allows for adding edge capabilities
class Graph {
    private final int numNodes;
    private final ArrayList<ArrayList<Integer>> edges;
    private final boolean[] visited;

    Graph(int numVertices) {
        numNodes = numVertices;
        visited = new boolean[numVertices];
        edges = new ArrayList<ArrayList<Integer>>();
        for(int i = 0; i < numVertices; i++) {
            edges.add(new ArrayList<Integer>());
        }
    }

    // adds an edge between two nodes
    void addEdge(int node1, int node2) {
        edges.get(node1).add(node2);
        edges.get(node2).add(node1);
    }

    // returns the adjacency list for a specific node
    ArrayList<Integer> getAdjacent(int node) {
        return edges.get(node);
    }

    // depth-first-search algorithm is a graph is fully connected
    private void dfs(int node) {
        visited[node] = true;
        for(int neighbors : getAdjacent(node)) {
            if(!visited[neighbors]) {
                dfs(neighbors);
            }
        }
    }

    // isConnected method that calls dfs to check if all nodes are connected
    public boolean isConnected() {
        dfs(0);
        for(int i = 0; i < numNodes; i++) {
            if(!visited[i]) {
                return false;
            }
        }
        return true;
    }

}

// Bi-Connected Class that checks if a specific graph is Bi-connected
// Uses DFS to see if a node is removed, the graph is still connected together
// Used to find the lowest radius possible, obtained sample code from Algorithms textbook
class Biconnected {
    private final int[] minimumNode;
    private final int[] times;
    private final boolean[] articulationPoints;
    private int count;

    public Biconnected(Graph G, int numVertices) {
        minimumNode = new int[numVertices];
        times = new int[numVertices];
        articulationPoints = new boolean[numVertices];
        for(int i = 0; i < numVertices; i++) {
            minimumNode[i] = -1;
            times[i] = -1;
        }
        for(int i = 0; i < numVertices; i++) {
            if(times[i] == -1)
                dfs(G, i, i);
        }
    }

    // dfs function that finds articulation points within a graph
    // u is the root node, and v is the changing node
    private void dfs(Graph G, int root, int vertex) {
        int children = 0;
        // stores the counts of when a node is visited
        times[vertex] = count++;
        minimumNode[vertex] = times[vertex];
        // visit all adjacent nodes and perform dfs
        for(int neighbor : G.getAdjacent(vertex)) {
            if(times[neighbor] == -1) {
                children++;
                dfs(G, vertex, neighbor);
                // stores the lowest node amongst node v and node w
                minimumNode[vertex] = Math.min(minimumNode[vertex], minimumNode[neighbor]);

                // if the minimumNode is greater than the time taken to explore,
                // the node is an articulationPoint
                if(minimumNode[neighbor] >= times[vertex] && root != vertex) articulationPoints[vertex] = true;
            }
            // updates minimumNode with the minimum between times and minimum node
            else if(neighbor != root) minimumNode[vertex] = Math.min(minimumNode[vertex], times[neighbor]);
        }
        // if the root node has more than one child, it is an articulation
        if(root == vertex && children > 1) articulationPoints[vertex] = true;
    }

    // based on the results of dfs(), returns whether the graph has articulation points
    // if true, then a graph is not bi-connected
    // if not, then a graph is bi-connected and would stay connected if a node was removed
    public boolean hasArticulationPoints() {
        for (boolean articulationPoint : articulationPoints) {
            if (articulationPoint) {
                return true;
            }
        }
        return false;
    }

}