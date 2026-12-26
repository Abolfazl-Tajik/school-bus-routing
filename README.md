# School Bus Routing · Tehran

**Eight pickups, one school, 40,320 possible orders.** In scenario 20, both Java solvers find the same minimum travel time of **38.1 minutes**. Backtracking visits 71,699 search states. Branch and bound examines 1,622.

```mermaid
flowchart LR
    A([Eskandari]) --> B[Palestine] --> C[Laleh Park] --> D[Keshavarz Blvd] --> E[Jamalzadeh]
    E --> F[Nosrat] --> G[Amir Abad] --> H[Jahad] --> I[Hafez] --> J([Iranshahr])
    style A fill:#05665b,color:#fff,stroke:#05665b
    style J fill:#963d27,color:#fff,stroke:#963d27
```

*Scenario 20 · Pickup order from the bundled District 6 travel-time matrix. The first and last stops are fixed.*

## Run it

Use **JDK 17+** and **Maven 3.8+**. The first build downloads dependencies from Maven Central.

```sh
git clone https://github.com/Abolfazl-Tajik/school-bus-routing.git
cd school-bus-routing
mvn compile exec:java
```

Open **`maps_output/map_scenario_20.html`** in a browser. Select a marker to see its Persian place name and node ID. Green marks the driver, blue marks pickups, and red marks the school. Dashed lines connect consecutive stops directly. Map display needs internet access for Leaflet and OpenStreetMap tiles.

The console shows both searches side by side. **`evaluation_results.json`** records feasibility, the chosen route, travel time in minutes where feasible, and both state counts.

## What changes when we prune?

| Scenario | Minimum time | Backtracking | Branch and bound |
|:--|--:|--:|--:|
| 1 | 23.1 min | 16 | 11 |
| 4 | 49.7 min | 49,632 | 377 |
| 16 | 28.9 min | 46,548 | 129 |
| 20 | 38.1 min | 71,699 | 1,622 |
| **All 23** | **19 feasible · 4 infeasible** | **186,466** | **4,179** |

[Backtracking](src/main/java/solvers/BacktrackingSolver.java) tries the next pickup depth-first and cuts off a partial route once its cost exceeds the deadline or cannot improve the best known route.

[Branch and bound](src/main/java/solvers/BranchAndBoundSolver.java) also estimates the remaining cost. Every unfinished stop needs an outgoing edge. Adding the cheapest eligible edge at each stop gives an optimistic estimate because those edges need not form a single route. A priority queue explores the lowest estimates first.

Counts include recursive calls and priority-queue removals respectively, even when immediately pruned. Queue operations and bound calculations cost time, so the count reduction alone cannot predict runtime. Both searches can grow rapidly with more pickups.

## Check the results

The Java run fails if a route fails validation or the solvers disagree on feasibility or cost. For an independent check, run the following from the repository root after the Java run with Python 3.9+.

```sh
python verify.py
```

The [verifier](verify.py) uses subset dynamic programming to compute the minimum travel time **before** applying each deadline. It checks all 23 answers, including the four infeasible cases, and counts the markers in each generated map.

## Try a different deadline

In [test_cases.json](src/main/resources/data/test_cases.json), change scenario 1 from 45 minutes to 23 and rerun Maven. Its fastest route takes 23.1 minutes, so the scenario becomes infeasible. Restore 45 before running the bundled regression check. Previously generated maps remain on disk between runs.

The [dataset](src/main/resources/data/tehran_routing_dataset.json) contains 24 locations and a fixed travel-time matrix. This project models one vehicle with a shared deadline. It assumes distinct pickup IDs and uses no live traffic data.
