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

import javax.swing.table.AbstractTableModel;

/**
 *
 * @author martin
 */
public class AdjacencyListTableModel extends AbstractTableModel {

    private final AdjacencyList adjacencyList;
    private final String[] heading = {"Node 1", "X1", "Y1", "Node 2", "X2", "Y2",
        "Edge", "Enge length", "Bidirectional"
    };

    public AdjacencyListTableModel(AdjacencyList data) {
        adjacencyList = data;
    }

    @Override
    public int getRowCount() {
        return adjacencyList.edges.size();
    }

    @Override
    public String getColumnName(int index) {
        return heading[index];
    }

    @Override
    public int getColumnCount() {
        return 9;
    }
    
        @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        switch (columnIndex) {
            case 0:
                return adjacencyList.edges.get(rowIndex).node1.name;
            case 1:
                return adjacencyList.edges.get(rowIndex).node1.point.getX();
            case 2:
                return adjacencyList.edges.get(rowIndex).node1.point.getY();
            case 3:
                return adjacencyList.edges.get(rowIndex).node2.name;
            case 4:
                return adjacencyList.edges.get(rowIndex).node2.point.getX();
            case 5:
                return adjacencyList.edges.get(rowIndex).node2.point.getY();
            case 6:
                return adjacencyList.edges.get(rowIndex).comment;
            case 7:
                return adjacencyList.edges.get(rowIndex).length;
            case 8:
                return adjacencyList.edges.get(rowIndex).bidirectional;                
        }
        return null;
    }

    @Override
    public void setValueAt(Object value, int rowIndex, int columnIndex) {
        switch (columnIndex) {
            case 0:
                adjacencyList.edges.get(rowIndex).node1.name = value.toString();
                break;
            case 1:
                Double x1 = (Double) value;
                adjacencyList.edges.get(rowIndex).node1.point.setLocation(x1, 
                      adjacencyList.edges.get(rowIndex).node1.point.getY());
                break;
            case 2:
                Double y1 = (Double) value;
                adjacencyList.edges.get(rowIndex).node1.point.setLocation(
                      adjacencyList.edges.get(rowIndex).node1.point.getX(), y1);
                break;
            case 3:
                adjacencyList.edges.get(rowIndex).node2.name = value.toString();
                break;
            case 4:
                Double x2 = (Double) value;
                adjacencyList.edges.get(rowIndex).node2.point.setLocation(x2, 
                      adjacencyList.edges.get(rowIndex).node2.point.getY());
                break;
            case 5:
                Double y2 = (Double) value;
                adjacencyList.edges.get(rowIndex).node2.point.setLocation(
                      adjacencyList.edges.get(rowIndex).node2.point.getX(), y2);
                break;
            case 6:
                adjacencyList.edges.get(rowIndex).comment = value.toString();
                break;
            case 7:
                Double length = (Double) value;
                adjacencyList.edges.get(rowIndex).length = length;
                break;
            case 8:
                Boolean bidi = (Boolean) value;
                adjacencyList.edges.get(rowIndex).bidirectional = bidi;   
                break;
        }
        adjacencyList.fireEdgeAtIndexChanged(rowIndex);
    }

    @Override
    public Class getColumnClass(int columnIndex) {
        switch (columnIndex) {
            case 0:
                return String.class;
            case 1:
                return Double.class;
            case 2:
                return Double.class;
            case 3:
                return String.class;
            case 4:
                return Double.class;
            case 5:
                return Double.class;
            case 6:
                return String.class;
            case 7:
                return Double.class;
            case 8:
                return Boolean.class;
        }
        return null;
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return true;
    }

    public void removeEdge(int rowIndex) {
        adjacencyList.removeEdge(rowIndex);
        fireTableRowsDeleted(rowIndex, rowIndex);
    }
}
