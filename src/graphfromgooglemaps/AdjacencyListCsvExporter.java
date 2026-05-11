/*
 * Copyright 2019 martin.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package graphfromgooglemaps;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.text.DecimalFormat;

/**
 *
 * @author martin
 */
public class AdjacencyListCsvExporter {

    public static void export(File file, ProjectData data) throws FileNotFoundException {
        try (PrintWriter out = new PrintWriter(file)) {
            out.println("from,to,length,description");
            double scale = data.mapScale.getWorldLength(1.0);
            for (Edge e : data.adjacencyList.edges) {
                writeEdge(out, e, scale);
            }
        }
    }

    private static void writeEdge(PrintWriter out, Edge e, double scale) {
        DecimalFormat df = new DecimalFormat("0.00");
        String length = df.format(e.length * scale);
        String description = quoteIfNeeded(e.getComment());
        out.println(e.node1.id + "," + e.node2.id + "," + length + "," + description);
        if (e.bidirectional) {
            out.println(e.node2.id + "," + e.node1.id + "," + length + "," + description);
        }
    }

    private static String quoteIfNeeded(String value) {
        if (value == null) {
            return "";
        }
        if (value.indexOf(',') < 0 && value.indexOf('"') < 0 && value.indexOf('\n') < 0) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
