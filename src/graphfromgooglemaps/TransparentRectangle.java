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

import java.awt.Color;
import java.awt.Point;
import java.awt.event.MouseEvent;
import javax.swing.JLabel;

/**
 *
 * @author martin
 */
class TransparentRectangle extends JLabel {

    private Point startingPoint;
    public Color backgroundColor;

    public TransparentRectangle() {
        backgroundColor = new Color(100, 100, 100, 100);
        setOpaque(true);
        setVisible(false);
    }

    public void mouseEvent(MouseEvent ev) {
        setNewBounds(ev);
    }

    public void showRectangle(Point startingPoint) {
        setBackground(backgroundColor);
        setStartingPoint(startingPoint);
        setVisible(true);
    }

    public void hideRectangle() {
        setVisible(false);
    }

    private void setStartingPoint(Point p) {
        startingPoint = p;
        setLocation(p);
        setSize(0,0);
    }

    private void setNewBounds(MouseEvent ev) {
        int left = Math.min(startingPoint.x, ev.getX());
        int top = Math.min(startingPoint.y, ev.getY());
        int right = Math.max(startingPoint.x, ev.getX());
        int bottom = Math.max(startingPoint.y, ev.getY());
        // x, y, width, height
        setBounds(left, top, right - left, bottom - top);
    }
}
