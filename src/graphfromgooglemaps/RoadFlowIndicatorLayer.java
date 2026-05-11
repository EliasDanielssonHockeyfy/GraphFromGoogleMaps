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
import java.awt.Graphics;
import java.awt.Point;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import javax.swing.JPanel;

/**
 * Traces roads on maps
 *
 * The algorithm is roughly - If the color matches the road color, the path
 * follows the angle given by two mouse clicks (or mouse position).
 *
 * Every point returned is given in image coordinates.
 *
 *
 * @author martin
 */
class RoadFlowIndicatorLayer extends JPanel {

    private Point startingPoint;
    private Point endPoint;
    private static final int MAX_PATH_DISTANCE = 1000;
    private static final double ANGLE_CHANGE_THRESHOLD = 1.0;
    private static final double ANGLE_CORRECTION_STEP = 0.1;
    public static final double COLOR_EPSILON_LOW = 15;
    public static double COLOR_EPSILON = COLOR_EPSILON_LOW;
    public static final double TARGET_EPSILON = 2.0;
    private static final double STEP_DISTANCE = TARGET_EPSILON / 2;
    public static final double COLOR_EPSILON_MAX = 255;
    public static final double COLOR_MATCHING_NONE = 1000000;

    private double angleTo(Point2D origin, Point2D target) {
        return Math.atan2(target.getY() - origin.getY(), target.getX() - origin.getX());
    }

    private double colorDistance(int rgb1, int rgb2) {
        Color c1 = new Color(rgb1);
        Color c2 = new Color(rgb2);

        int dr = c1.getRed() - c2.getRed();
        int dg = c1.getGreen() - c2.getGreen();
        int db = c1.getBlue() - c2.getBlue();

        return Math.sqrt(dr * dr + dg * dg + db * db);
    }

    private boolean completed;

    private void computePath(RoadPoint roadPoint) {
        if (completed) {
            points.clear();
            System.err.println("This shouldn't happen.");
            return;
        }
        points.add(roadPoint);
        // check if target reached.
        if (roadPoint.point.distance(endPoint) < TARGET_EPSILON) {
            completed = true;
            return;
        }
        // DEBUG:
        if (points.size() > MAX_PATH_DISTANCE) {
            Logger.getLogger(RoadFlowIndicatorLayer.class.getName()).info("Target not found\n"
                    + "In RoadFlowIndicatorLayer.computePath.\nStopped at " + roadPoint.point);
            completed = false;
            return;
        }

        // Next point
        // straight line.
        double distance = STEP_DISTANCE;
        // align to target.
        double testAngle = roadPoint.angleFromPrevious;
        double angleToEnd = angleTo(roadPoint.point, endPoint);
        double change = (angleToEnd - testAngle) / 2;
        testAngle = testAngle + change;

        // Make sure colors match
        Point2D test = createNewPoint(roadPoint.point, distance, testAngle);

        double absAngleChange = ANGLE_CORRECTION_STEP;
        while (!isWithinColorThreshold(test)) {
            // positive angle change
            test = createNewPoint(roadPoint.point, distance, testAngle + absAngleChange);
            if (isWithinColorThreshold(test)) {
                break;
            }

            // negative angle change
            test = createNewPoint(roadPoint.point, distance, testAngle - absAngleChange);
            if (isWithinColorThreshold(test)) {
                break;
            }

            if (absAngleChange > ANGLE_CHANGE_THRESHOLD) {
                COLOR_EPSILON += 5;
                absAngleChange = 0;
            }
            if(COLOR_EPSILON > COLOR_EPSILON_MAX){
                COLOR_EPSILON = 15;                
                completed = false;

                return;
            }
            absAngleChange += ANGLE_CORRECTION_STEP;

        }
        RoadPoint next = new RoadPoint();
        next.fluff = roadPoint.fluff;
        next.point = test;
        next.angleFromPrevious = testAngle;
        next.rgb = roadPoint.rgb;
        
        // If color_epsilon is greater than max, matching is disabled.
        if(COLOR_EPSILON <= COLOR_EPSILON_MAX){
            COLOR_EPSILON = 15;
        }
        computePath(next);
    }

    /**
     * Creates next point in sequence
     *
     * @param from
     * @param distance
     * @param angleFromPrevious
     * @return
     */
    private Point2D createNewPoint(Point2D from, double distance, double angleFromPrevious) {
        double x = from.getX() + Math.cos(angleFromPrevious) * distance;
        double y = from.getY() + Math.sin(angleFromPrevious) * distance;
        Point2D to = new Point2D.Double(x, y);
        return to;
    }

    /**
     * Gets a rectangle whose diagonal topleft to bottomright forms a line
     * rp.point +- fluff(angle) The diagonal might be inverted + flipped
     *
     * @param rp
     * @return
     */
    public static Line2D getLineWithFluff(RoadPoint rp) {
        // turn angle 90 degs. PI / 2, rotation direction does matter
        double angle = rp.angleFromPrevious - Math.PI / 2;

        double deltaX = rp.fluff * Math.cos(angle);
        double deltaY = rp.fluff * Math.sin(angle);
        double left = rp.point.getX() - deltaX;
        double top = rp.point.getY() - deltaY;
        double right = rp.point.getX() + deltaX;
        double bottom = rp.point.getY() + deltaY;

        return new Line2D.Double(left, top, right, bottom);
    }

    private boolean isWithinColorThreshold(Point2D point) {
        int x = (int) point.getX();
        int y = (int) point.getY();
        Color c1 = getImagePixel(new Point(x, y));
        Color c2 = getImagePixel(startingPoint);
        return colorDistance(c1.getRGB(), c2.getRGB()) < COLOR_EPSILON;
    }

    Point2D getStartPoint() {
        return startingPoint;
    }

    Point2D getEndPoint() {
        return endPoint;
    }

    double getPathLength() {
        double length = 0;
        // include first pixel to first element?
        // include last element to end pixel?
        
        length += STEP_DISTANCE * points.size();
        return length;
    }

    List<RoadPoint> getPath() {
        return points;
    }

    /**
     * Sets up for a new flow procedure.
     * Releases ownership for the path list.
     */
    void clear() {
        completed = false;
        points = new ArrayList<>();
        invalidate();
    }

    // The first point in the search will start at 
    // angle start to finish, if not found it will attempt to fan out.
    // fanning distance 1 - path length (Ln+1 = Ln * 2)
    // fanning angle 0 - +-90.
    static class RoadPoint implements Serializable{

        double angleFromPrevious;
        Point2D point;
        double fluff;
        int rgb;
    }

    List<RoadPoint> points = new ArrayList<>();

    private BufferedImage baseImage = null;

    public RoadFlowIndicatorLayer() {
        setOpaque(false);
    }

    void setBaseImage(BufferedImage image) {
        baseImage = image;
    }

    /**
     * Sets the starting point in image coordinates.
     *
     * @param p
     */
    void setStartingPoint(Point p) {
        startingPoint = p;
    }

    void setEndPoint(Point target) {
        points.clear();
        if (startingPoint == null) {
            Logger.getLogger(RoadFlowIndicatorLayer.class.getName()).info(
                    "starting point is null\nIn RoadFlowIndicatorLayer.setEndPoint");
        }
        endPoint = target;
        completed = false;
        // extract to member getFirstPoint
        RoadPoint first = new RoadPoint();
        first.point = new Point2D.Double(startingPoint.x, startingPoint.y);
        first.rgb = baseImage.getRGB(startingPoint.x, startingPoint.y);

        Point2D last = new Point2D.Double(target.x, target.y);

        first.angleFromPrevious = angleTo(first.point, last);

        first.fluff = 1;

        computePath(first);
    }

    boolean isPathComplete() {
        return completed;
    }

    void fluffPath() {

    }

    Color getImagePixel(Point point) {
        int rgb = baseImage.getRGB(point.x, point.y);
        return new Color(rgb);
    }

    @Override
    protected void paintComponent(Graphics g) {
        //super.paintComponent(g);
        if (completed) {
            g.setColor(Color.blue);
        } else {
            g.setColor(Color.red);
        }
        
        for (RoadPoint p : points) {
            Line2D result = getLineWithFluff(p);
            g.drawLine((int) result.getX1(), (int) result.getY1(),
                    (int) result.getX2(), (int) result.getY2());
        }
    }

}
