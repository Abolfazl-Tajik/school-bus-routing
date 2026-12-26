"""Independent subset-DP check of the bundled scenarios. Run after Maven."""
import json
from functools import lru_cache
from pathlib import Path

data = Path("src/main/resources/data")
matrix = json.loads((data / "tehran_routing_dataset.json").read_text("utf8"))["time_matrix_minutes"]
cases = json.loads((data / "test_cases.json").read_text("utf8"))
results = json.loads(Path("evaluation_results.json").read_text("utf8"))
assert len(results) == len(cases) == 23
maps = set()


def check(case, row):
    start, end = case["start_node"], case["school_node"]
    stops = frozenset(case["student_nodes"])

    @lru_cache(None)
    def minutes(node, remaining):
        if not remaining:
            return matrix[node][end]
        return min(matrix[node][s] + minutes(s, remaining - {s}) for s in remaining)

    cost = minutes(start, stops)
    path = row["IDs_Path"]
    assert str(case["id"]) == row["ID_Scenario"]
    if cost > case["time_limit"] + 1e-9:
        assert row["Status"] == "Impossible" and not path
        return
    assert row["Status"] == "Possible"
    assert (path[0], path[-1]) == (start, end)
    assert sorted(path[1:-1]) == sorted(stops)
    assert abs(sum(matrix[a][b] for a, b in zip(path, path[1:])) - cost) < 1e-8
    assert abs(row["Mins_Cost_Optimal"] - cost) < 1e-8
    html = Path(f"maps_output/map_scenario_{case['id']}.html")
    assert html.read_text("utf8").count("L.circleMarker(") == len(path)
    maps.add(html)


for case, row in zip(cases, results):
    check(case, row)
assert len(maps) == 19
print("Verified 23 scenarios, 19 routes and 4 infeasible deadlines.")
