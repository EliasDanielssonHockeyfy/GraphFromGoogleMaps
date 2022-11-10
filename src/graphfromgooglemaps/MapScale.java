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

import java.awt.Dimension;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.io.Serializable;

/**
 * Maps from picture coordinates to coordinates used in adjacency list
 *
 * @author martin
 */
class MapScale implements Serializable {

    private double top;
    private double left;
    private double bottom;
    private double right;
    private Dimension sourceDimension;

    MapScale(double top, double left, double bottom, double right) {
        setScaling(top, left, bottom, right);
    }

    /**
     * Sets new scaling parameters.
     *
     * @param top y = 0 in image corresponds to this
     * @param left x = 0 in image corresponds to this
     * @param bottom
     * @param right
     * @return this for method chaining
     */
    MapScale setScaling(double top, double left, double bottom, double right) {
        this.top = top;
        this.left = left;
        this.bottom = bottom;
        this.right = right;
        return this;
    }

    /**
     * 
     * @param mapCoords
     * @param worldCoords
     * @return 
     */
    MapScale setScaling(Rectangle2D mapCoords, Rectangle2D worldCoords) {
        setSourceDimension(new Dimension((int)mapCoords.getWidth(), (int)mapCoords.getHeight()));
        
        this.top = worldCoords.getY();
        this.left = worldCoords.getX();
        this.bottom = worldCoords.getHeight() + top;
        this.right = worldCoords.getWidth() + left;
        return this;
    }
    /**
     * This needs to be set before scaling can be done properly
     *
     * @param dimension Coordinates are required to be 0, 0 -> width, height
     * @return
     */
    MapScale setSourceDimension(Dimension dimension) {
        sourceDimension = dimension;
        return this;
    }

    /**
     *
     * @param mapPoint pixel coordinate
     * @return world coordinate
     */
    public Point2D getCoordinate(Point2D mapPoint) {
        if (sourceDimension == null) {
            return null;
        }

        double xPerPixel = (right - left) / sourceDimension.width;
        double yPerPixel = (bottom - top) / sourceDimension.height;
        Point2D point = new Point2D.Double(mapPoint.getX() * xPerPixel,
                mapPoint.getY() * yPerPixel);

        return point;
    }

    /**
     * 
     * @param mapLength
     * @return world length
     */
    public double getWorldLength(double mapLength) {
        double xPerPixel = (right - left) / sourceDimension.width;
        double yPerPixel = (bottom - top) / sourceDimension.height;
        double avgScaling = (xPerPixel + yPerPixel) / 2;
        return avgScaling * mapLength;
    }
}
