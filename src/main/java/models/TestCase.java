package models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TestCase {
    public int id;
    public String description;

    @SerializedName("start_node")
    public int startNode;

    @SerializedName("school_node")
    public int schoolNode;

    @SerializedName("student_nodes")
    public List<Integer> studentNodes;

    @SerializedName("time_limit")
    public double timeLimit;
}
