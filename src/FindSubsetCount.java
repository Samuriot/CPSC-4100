//// Jomikael Ruiz
//// FindSubsetCount.java
//// CPSC-4100: Algorithms
//// 2/17/25
//
//import java.io.BufferedReader;
//import java.io.FileReader;
//import java.io.IOException;
//import java.util.ArrayList;
//import java.util.Comparator;
//import java.util.StringTokenizer;
//
///*
// Test your code with the provided test cases in \tests
// The command should look like:
//    java [your_java_file] [path_to_test_file]
// For example:
// in windows PS:
//    \> java .\FindSubsetCount.java .\tests\test1
// in Linux Bash or Windows CMD:
//    $ java FindSubsetCount.java tests/test1
// You can compare your output with the key in tests/key* files
//*/
//public class FindSubsetCount {
//
//    // Pre-Condition: points is a valid ArrayList
//    // Post-Condition: points will have a compressed version of its original points
////    static void compress(ArrayList<Point> points) {
////        // sort points by x then compress
////        points.sort(Comparator.naturalOrder());
////        for (int i = 0; i < points.size(); i++) {
////            if (points.get(i).getX() == i) {
////                continue;
////            }
////            points.get(i).changeX(i);
////        }
////        // sort points by y then compress
////        points.sort(Point::compareToY);
////        for (int i = 0; i < points.size(); i++) {
////            if (points.get(i).getY() == i) {
////                continue;
////            }
////            points.get(i).changeY(i);
////        }
////    }
//
//    // Pre-Condition: points is a valid ArrayList, sumArray is a valid PrefixSum array
//    //                n is a valid integer representing the number of points in array
//    // Post-Condition: a long integer will be returned that showcases the amount of
//    //                 subsets possible for the entire graph, based on sumArray
//    private static long getCount(int n, ArrayList<Point> points, int[][] sumArray) {
//        // edge case: empty rectangle (1)
//        // edge case: 1 point in rectangle (N)
//        // add 1 + N to count
//        long count = n + 1;
//        /* your code here to calculate the count*/
//        // double for-loop to iterate through each set of points: O(n^2)
//        for (int i = 0; i < points.size(); i++) {
//            Point pointOne = points.get(i);
//            for (int j = i + 1; j < points.size(); j++) {
//                Point pointTwo = points.get(j);
//
//                // points to use for corners of specific rectangle between two points
//                int q1X = Math.min(pointOne.getX(), pointTwo.getX());
//                int q1Y = Math.max(pointOne.getY(), pointTwo.getY());
//                int q2X = Math.min(pointOne.getX(), pointTwo.getX());
//                int q2Y = Math.min(pointOne.getY(), pointTwo.getY());
//                int q3X = Math.max(pointOne.getX(), pointTwo.getX());
//                int q3Y = Math.min(pointOne.getY(), pointTwo.getY());
//                int q4X = Math.max(pointOne.getX(), pointTwo.getX());
//                int q4Y = Math.max(pointOne.getY(), pointTwo.getY());
//
//                // coordinates would be the far left points: q1 and q2
//                // this formula returns the number of points to the left of the current rectangle
//                int leftNodes = sumArray[q1Y + 1][q1X] - sumArray[q2Y + 1][q2X]
//                        - sumArray[q1Y + 1][0] + sumArray[q2Y + 1][0];
//
//                // coordinates would be the far right points: q3 and q4
//                // this formula returns the number of points to the right of the current rectangle
//                int rightNodes = sumArray[q4Y + 1][n] - sumArray[q4Y + 1][q4X + 1]
//                        - sumArray[q3Y + 1][n] + sumArray[q3Y + 1][q3X + 1];
//
//                // apply formula to get the number of subsets possible
//                count += (long) (leftNodes + 1) * (rightNodes + 1);
//            }
//        }
//        return count;
//    }
//
//    public static void main(String[] args) throws IOException {
//        BufferedReader f = new BufferedReader(new FileReader(args[0]));
//        StringTokenizer st = new StringTokenizer(f.readLine());
//        int n = Integer.parseInt(st.nextToken());
//        ArrayList<Point> points = new ArrayList<Point>();
//
//        for (int j = 0; j < n; j++) {
//            st = new StringTokenizer(f.readLine());
//            int x = Integer.parseInt(st.nextToken());
//            int y = Integer.parseInt(st.nextToken());
//            points.add(new Point(x, y));
//        }
//
//        // compress points to exclude whitespace
//        compress(points);
//
//        // create a 2D array with n+1 rows & columns to prevent out of bounds
//        // graph will be displaced by one to accommodate for the prefixSum algorithm
//        // first row and col will be used as a buffer row & col filled with 0s
//        // ex: (0,0) is translated to point (1,1)
//        int[][] sumArray = new int[n + 1][n + 1];
//
//        // load O(N^2) 2d array
//        for (Point p : points) {
//            // adjust placement of new points
//            sumArray[p.getY() + 1][p.getX() + 1]++;
//        }
//
//        int rowSum;
//        // utilize prefix sum algorithm to build 2D array for constant time
//        for (int i = 1; i < sumArray.length; i++) {
//            // resets rowSum everytime row is incremented
//            rowSum = 0;
//            for (int j = 1; j < sumArray[i].length; j++) {
//                rowSum += sumArray[i][j];
//                // adds the rowSum & all the points in the potential rectangle from top left corner
//                // sumArray[i-1][j] is the sum of all points in the rectangle above sumArray[i][j]
//                // rowSum + the point above will provide the number of points in the rectangle
//                sumArray[i][j] = rowSum + sumArray[i - 1][j];
//            }
//        }
//
//        // returns the amount of subsets
//        long count = getCount(n, points, sumArray);
//
//        System.out.println(count);
//    }
//}
//
//// Point class to handle sorting and allow for compression of points
//class Point implements Comparable<Point> {
//    private Integer x;
//    private Integer y;
//    public Point(int x, int y) {
//        this.x = x;
//        this.y = y;
//    }
//
//    @Override
//    public int compareTo(Point otherPoint) {
//        return this.x.compareTo(otherPoint.x);
//    }
//
//    public int compareToY(Point otherPoint) {
//        return this.y.compareTo(otherPoint.y);
//    }
//
//    public String toString() {
//        return "(" + x + ", " + y + ")";
//    }
//
//    public Integer getX() {
//        return x;
//    }
//
//    public void changeX(int x) {
//        this.x = x;
//    }
//
//    public Integer getY() {
//        return y;
//    }
//
//    public void changeY(int y) {
//        this.y = y;
//    }
//}