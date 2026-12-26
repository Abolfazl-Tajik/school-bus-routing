package models;
import java.util.List;

// این کلاس برای نمایش نتیجه طبق فرمتی هست که داک گفته
public class RouteResult {
    public String id_scenario;
    public String status;
    public double mins_cost_optimal;
    public List<Integer> ids_path;
    public int expanded_nodes;

    public RouteResult(String id, String status, double cost, List<Integer> path, int expanded) {
        this.id_scenario = id;
        this.status = status;
        this.mins_cost_optimal = cost;
        this.ids_path = path;
        this.expanded_nodes = expanded;
    }
}
