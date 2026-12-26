package utils;

import models.RouteResult;
import models.RoutingDataset;
import models.TestCase;
import java.util.List;

public class Validator {

    public static boolean validate(RouteResult result, TestCase testCase, RoutingDataset dataset) {

        if ("Impossible".equals(result.status)) {
            return result.ids_path == null || result.ids_path.isEmpty();
        }

        List<Integer> path = result.ids_path;

        if (path == null || path.size() < 2) return false;

        if (path.get(0) != testCase.startNode) return false;
        if (path.get(path.size() - 1) != testCase.schoolNode) return false;

        List<Integer> visitedStudents = path.subList(1, path.size() - 1);
        if (visitedStudents.size() != testCase.studentNodes.size()) return false;
        for (int student : testCase.studentNodes) {
            if (!visitedStudents.contains(student)) return false;
        }

        double calculatedCost = 0.0;
        double[][] matrix = dataset.timeMatrix;
        for (int i = 0; i < path.size() - 1; i++) {
            calculatedCost += matrix[path.get(i)][path.get(i + 1)];
        }

        if (Math.abs(calculatedCost - result.mins_cost_optimal) > 0.0001) return false;
        if (calculatedCost > testCase.timeLimit + 1e-9) return false;

        return true;
    }
}
