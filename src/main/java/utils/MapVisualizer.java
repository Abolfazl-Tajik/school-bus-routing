package utils;

import models.RouteResult;
import models.RoutingDataset;
import models.NodeData;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class MapVisualizer {

    public static void generateHtmlMap(RouteResult result, RoutingDataset dataset, String filename) throws IOException {
        if (!result.status.equals("Possible")) {
            return;
        }

        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>\n<html>\n<head><meta charset='utf-8'>\n")
                .append("    <title>Routing Scenario ").append(result.id_scenario).append("</title>\n")
                .append("    <link rel=\"stylesheet\" href=\"https://unpkg.com/leaflet@1.9.4/dist/leaflet.css\"/>\n")
                .append("    <script src=\"https://unpkg.com/leaflet@1.9.4/dist/leaflet.js\"></script>\n")
                .append("    <style>body { margin: 0; } #map { height: 100vh; width: 100%; }</style>\n")
                .append("</head>\n<body>\n")
                .append("    <div id=\"map\"></div>\n")
                .append("    <script>\n")
                .append("        var map = L.map('map').setView([35.72, 51.40], 13);\n")
                .append("        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {\n")
                .append("            attribution: '&copy; OpenStreetMap'\n")
                .append("        }).addTo(map);\n\n");

        List<Integer> path = result.ids_path;
        StringBuilder latlngs = new StringBuilder("        var latlngs = [\n");

        for (int i = 0; i < path.size(); i++) {
            int nodeId = path.get(i);
            NodeData loc = dataset.nodes.get(nodeId);

            latlngs.append("            [").append(loc.lat).append(", ").append(loc.lng).append("],\n");

            String color = (i == 0) ? "green" : (i == path.size() - 1) ? "red" : "blue";

            String label = (i == 0) ? "Driver (Start)" : (i == path.size() - 1) ? "School (Dest)" : "Student " + i;

            html.append("        L.circleMarker([").append(loc.lat).append(", ").append(loc.lng)
                    .append("], {color: '").append(color).append("', radius: 8, fillOpacity: 0.9})")
                    .append(".bindPopup('<b>").append(label).append("</b><br>").append(loc.name).append(" (Node ").append(nodeId).append(")')")
                    .append(".addTo(map);\n");
        }
        latlngs.append("        ];\n");

        html.append(latlngs)
                .append("        var polyline = L.polyline(latlngs, {color: 'purple', weight: 4, dashArray: '10, 10'}).addTo(map);\n")
                .append("        map.fitBounds(polyline.getBounds());\n")
                .append("    </script>\n</body>\n</html>");

        try (FileWriter file = new FileWriter(filename, java.nio.charset.StandardCharsets.UTF_8)) {
            file.write(html.toString());
            System.out.println("  [Map] Map generated successfully: " + filename);
        }
    }
}
