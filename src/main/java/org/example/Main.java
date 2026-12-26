package org.example;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import models.RouteResult;
import models.RoutingDataset;
import models.TestCase;
import solvers.BacktrackingSolver;
import solvers.BranchAndBoundSolver;
import utils.TestCaseOutput;
import utils.Validator;
import utils.MapVisualizer;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) throws IOException {
        Gson gson = new Gson();
        Gson prettyGson = new GsonBuilder().setPrettyPrinting().create();

        String datasetPath = "src/main/resources/data/tehran_routing_dataset.json";
        String testCasesPath = "src/main/resources/data/test_cases.json";

        File mapsDir = new File("maps_output");
        if (!mapsDir.exists()) {
            mapsDir.mkdir();
        }

        List<TestCaseOutput> evaluationResults = new ArrayList<>();

        try (
                Reader datasetReader = new FileReader(datasetPath, java.nio.charset.StandardCharsets.UTF_8);
                Reader testCasesReader = new FileReader(testCasesPath, java.nio.charset.StandardCharsets.UTF_8)
        ) {
            RoutingDataset dataset = gson.fromJson(datasetReader, RoutingDataset.class);
            Type listType = new TypeToken<ArrayList<TestCase>>(){}.getType();
            List<TestCase> testCases = gson.fromJson(testCasesReader, listType);

            System.out.println("Dataset Loaded: " + dataset.scenario);
            System.out.println("Total Test Cases: " + testCases.size());
            System.out.println("==================================================");

            BacktrackingSolver btSolver = new BacktrackingSolver();
            BranchAndBoundSolver bbSolver = new BranchAndBoundSolver();

            for (TestCase tc : testCases) {
                System.out.println("Running Test Case ID: " + tc.id + " | " + tc.description);

                long startTimeBT = System.nanoTime();
                RouteResult resultBT = btSolver.solve(tc, dataset);
                long endTimeBT = System.nanoTime();
                boolean isValidBT = Validator.validate(resultBT, tc, dataset);
                double timeBT_ms = (endTimeBT - startTimeBT) / 1_000_000.0;

                long startTimeBB = System.nanoTime();
                RouteResult resultBB = bbSolver.solve(tc, dataset);
                long endTimeBB = System.nanoTime();
                boolean isValidBB = Validator.validate(resultBB, tc, dataset);
                double timeBB_ms = (endTimeBB - startTimeBB) / 1_000_000.0;

                System.out.printf("  [BT] Status: %-10s | Cost: %-7.2f | Expanded: %-6d | Time: %-7.3f ms | Valid: %b\n",
                        resultBT.status, resultBT.mins_cost_optimal, resultBT.expanded_nodes, timeBT_ms, isValidBT);

                System.out.printf("  [BB] Status: %-10s | Cost: %-7.2f | Expanded: %-6d | Time: %-7.3f ms | Valid: %b\n",
                        resultBB.status, resultBB.mins_cost_optimal, resultBB.expanded_nodes, timeBB_ms, isValidBB);

                if (!isValidBT || !isValidBB || !resultBT.status.equals(resultBB.status)
                        || Math.abs(resultBT.mins_cost_optimal - resultBB.mins_cost_optimal) > 1e-8) {
                    throw new IllegalStateException("Route verification failed for scenario " + tc.id);
                }

                Double finalCost = resultBB.status.equals("Possible") ? resultBB.mins_cost_optimal : null;
                List<Integer> finalPath = resultBB.status.equals("Possible") ? resultBB.ids_path : new ArrayList<>();

                TestCaseOutput outputRecord = new TestCaseOutput(
                        String.valueOf(tc.id),
                        resultBB.status,
                        finalCost,
                        finalPath,
                        resultBT.expanded_nodes,
                        resultBB.expanded_nodes
                );
                evaluationResults.add(outputRecord);

                if (resultBB.status.equals("Possible")) {
                    System.out.println("  Optimal Path: " + resultBB.ids_path);
                    String mapFilename = "maps_output/map_scenario_" + tc.id + ".html";
                    MapVisualizer.generateHtmlMap(resultBB, dataset, mapFilename);
                }
                System.out.println("--------------------------------------------------");
            }

            try (FileWriter writer = new FileWriter("evaluation_results.json", java.nio.charset.StandardCharsets.UTF_8)) {
                prettyGson.toJson(evaluationResults, writer);
                System.out.println("\n[SUCCESS] Final evaluation document saved to 'evaluation_results.json'");
            }

        }
    }
}