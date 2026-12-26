package utils;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TestCaseOutput {

    @SerializedName("ID_Scenario")
    private String idScenario;

    @SerializedName("Status")
    private String status;

    @SerializedName("Mins_Cost_Optimal")
    private Double minsCostOptimal;

    @SerializedName("IDs_Path")
    private List<Integer> idsPath;

    @SerializedName("Expanded_Nodes_BT")
    private long expandedNodesBT;

    @SerializedName("Expanded_Nodes_BB")
    private long expandedNodesBB;

    public TestCaseOutput(String idScenario, String status, Double minsCostOptimal,
                          List<Integer> idsPath, long expandedNodesBT, long expandedNodesBB) {
        this.idScenario = idScenario;
        this.status = status;
        this.minsCostOptimal = minsCostOptimal != null ? Math.round(minsCostOptimal * 10.0) / 10.0 : null;
        this.idsPath = idsPath;
        this.expandedNodesBT = expandedNodesBT;
        this.expandedNodesBB = expandedNodesBB;
    }
}
