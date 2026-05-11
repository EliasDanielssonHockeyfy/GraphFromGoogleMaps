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
public class AdjacencyListExporter {

    public static void export(File file, ProjectData data) throws FileNotFoundException {
        // prefix preamble / meta with #
        try (PrintWriter out = new PrintWriter(file)) {
            // prefix preamble / meta with #
            final String PRE = "#";
            out.println(PRE + " Name: " + data.name);
            int edges = 0;
            for(Edge e:data.adjacencyList.edges){
                if(e.bidirectional)
                    edges += 2;
                else
                    edges += 1;
            }
            out.println(PRE + " Directional edges: " + edges);

            out.println(PRE + " M indicates Meta data");
            out.println(PRE + " Vertex ID:Name");
            final String META = "M";
            for (Node node : data.adjacencyList.nodes) {
                out.println(META + " " + node.id + " " + node.name);
            }

            out.println(PRE + " VertexID VertexID Length [Description]");
            double scale = data.mapScale.getWorldLength(1.0);
            for (Edge e : data.adjacencyList.edges) {
                writeEdge(out, e, scale);
            }
        }
    }

    private static void writeEdge(PrintWriter out, Edge e, double scale) {
        DecimalFormat df = new DecimalFormat("0.00");
        String comment = e.getComment();
        String suffix = (comment == null || comment.isEmpty()) ? "" : " [" + comment + "]";
        out.println(e.node1.id + " " + e.node2.id + " " + df.format(e.length * scale) + suffix);
        if (e.bidirectional) {
            out.println(e.node2.id + " " + e.node1.id + " " + df.format(e.length * scale) + suffix);
        }
    }
}
