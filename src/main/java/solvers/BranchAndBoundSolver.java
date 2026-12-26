package solvers;

import models.RouteResult;
import models.RoutingDataset;
import models.TestCase;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

public class BranchAndBoundSolver {

    private static class SearchNode implements Comparable<SearchNode> {
        int currentNode;
        List<Integer> unvisited;
        List<Integer> path;
        double currentCost;
        double lowerBound;

        public SearchNode(int currentNode, List<Integer> unvisited, List<Integer> path, double currentCost, double lowerBound) {
            this.currentNode = currentNode;
            this.unvisited = new ArrayList<>(unvisited);
            this.path = new ArrayList<>(path);
            this.currentCost = currentCost;
            this.lowerBound = lowerBound;
        }

        @Override
        public int compareTo(SearchNode other) {
            return Double.compare(this.lowerBound, other.lowerBound);
        }
    }

    public RouteResult solve(TestCase testCase, RoutingDataset dataset) {
        int expandedNodesCount = 0;
        double bestCost = Double.MAX_VALUE;
        List<Integer> bestPath = new ArrayList<>();
        double[][] matrix = dataset.timeMatrix;
        int schoolNode = testCase.schoolNode;

        PriorityQueue<SearchNode> pq = new PriorityQueue<>();

        List<Integer> initialPath = new ArrayList<>();
        initialPath.add(testCase.startNode);
        double initialLB = calculateLB(testCase.startNode, testCase.studentNodes, schoolNode, matrix);

        pq.add(new SearchNode(testCase.startNode, testCase.studentNodes, initialPath, 0.0, initialLB));

        while (!pq.isEmpty()) {
            SearchNode node = pq.poll();
            expandedNodesCount++;

            if (node.lowerBound > testCase.timeLimit + 1e-9 || node.lowerBound >= bestCost) {
                continue;
            }

            if (node.unvisited.isEmpty()) {
                double costToSchool = matrix[node.currentNode][schoolNode];
                double totalCost = node.currentCost + costToSchool;

                if (totalCost <= testCase.timeLimit + 1e-9 && totalCost < bestCost) {
                    bestCost = totalCost;
                    bestPath = new ArrayList<>(node.path);
                    bestPath.add(schoolNode);
                }
                continue;
            }

            for (int i = 0; i < node.unvisited.size(); i++) {
                int nextNode = node.unvisited.get(i);
                double edgeCost = matrix[node.currentNode][nextNode];

                List<Integer> nextUnvisited = new ArrayList<>(node.unvisited);
                nextUnvisited.remove(i);

                List<Integer> nextPath = new ArrayList<>(node.path);
                nextPath.add(nextNode);

                double nextCost = node.currentCost + edgeCost;

                double childLB = nextCost + calculateLB(nextNode, nextUnvisited, schoolNode, matrix);

                if (childLB <= testCase.timeLimit + 1e-9 && childLB < bestCost) {
                    pq.add(new SearchNode(nextNode, nextUnvisited, nextPath, nextCost, childLB));
                }
            }
        }

        String status = (bestCost <= testCase.timeLimit + 1e-9) ? "Possible" : "Impossible";
        double finalCost = (bestCost == Double.MAX_VALUE) ? -1 : bestCost;

        return new RouteResult("Test_" + testCase.id, status, finalCost, bestPath, expandedNodesCount);
    }

    private double calculateLB(int currentNode, List<Integer> unvisited, int schoolNode, double[][] matrix) {
        double lb = 0.0;

        double minOutCurrent = Double.MAX_VALUE;
        if (unvisited.isEmpty()) {
            minOutCurrent = matrix[currentNode][schoolNode];
        } else {
            for (int v : unvisited) {
                minOutCurrent = Math.min(minOutCurrent, matrix[currentNode][v]);
            }
        }
        lb += minOutCurrent;

        for (int v : unvisited) {
            double minOutV = matrix[v][schoolNode];
            for (int u : unvisited) {
                if (v != u) {
                    minOutV = Math.min(minOutV, matrix[v][u]);
                }
            }
            lb += minOutV;
        }

        return lb;
    }
}
