package models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class RoutingDataset {
    public String scenario;
    @SerializedName("num_nodes")
    public int numNodes;
    public List<NodeData> nodes;

    @SerializedName("time_matrix_minutes")
    public double[][] timeMatrix;
}
