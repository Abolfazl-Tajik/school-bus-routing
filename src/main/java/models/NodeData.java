package models;

import com.google.gson.annotations.SerializedName;

public class NodeData {
    public String name;
    @SerializedName("name_en")
    public String nameEn;
    public double lat;
    public double lng;
}
