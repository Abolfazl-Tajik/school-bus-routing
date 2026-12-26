package solvers;

import models.RouteResult;
import models.RoutingDataset;
import models.TestCase;

import java.util.ArrayList;
import java.util.List;

public class BacktrackingSolver {

    private double bestCost;
    private List<Integer> bestPath;
    private int expandedNodesCount;
    private double[][] matrix;
    private double timeLimit;
    private int schoolNode;

    public RouteResult solve(TestCase testCase, RoutingDataset dataset) {

        this.bestCost = Double.MAX_VALUE;
        this.bestPath = new ArrayList<>();
        this.expandedNodesCount = 0;
        this.matrix = dataset.timeMatrix;
        this.timeLimit = testCase.timeLimit;
        this.schoolNode = testCase.schoolNode;

        List<Integer> currentPath = new ArrayList<>();
        currentPath.add(testCase.startNode);

        List<Integer> unvisitedStudents = new ArrayList<>(testCase.studentNodes);

        backtrack(testCase.startNode, unvisitedStudents, currentPath, 0.0);

        String status = (bestCost <= timeLimit + 1e-9) ? "Possible" : "Impossible";
        double finalCost = (bestCost == Double.MAX_VALUE) ? -1 : bestCost;

        return new RouteResult(
                "Test_" + testCase.id,
                status,
                finalCost,
                bestPath,
                expandedNodesCount
        );
    }

    private void backtrack(int currentNode, List<Integer> unvisited, List<Integer> currentPath, double currentCost) {
        expandedNodesCount++;

        if (currentCost > timeLimit + 1e-9 || currentCost >= bestCost) {
            return;
        }

        if (unvisited.isEmpty()) {
            double costToSchool = matrix[currentNode][schoolNode];
            double totalCost = currentCost + costToSchool;

            if (totalCost <= timeLimit + 1e-9 && totalCost < bestCost) {
                bestCost = totalCost;
                bestPath = new ArrayList<>(currentPath);
                bestPath.add(schoolNode);
            }
            return;
        }

        for (int i = 0; i < unvisited.size(); i++) {
            int nextNode = unvisited.get(i);
            double edgeCost = matrix[currentNode][nextNode];

            List<Integer> nextUnvisited = new ArrayList<>(unvisited);
            nextUnvisited.remove(i);

            currentPath.add(nextNode);

            backtrack(nextNode, nextUnvisited, currentPath, currentCost + edgeCost);

            currentPath.remove(currentPath.size() - 1);
        }
    }
}
