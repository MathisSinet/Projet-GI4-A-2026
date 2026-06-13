package fr.flowly.geometry;

import javafx.geometry.Point2D;

/**
 * Holds the representation of a 2D point or vector
 * 
 * This class is a wrapper around the {@link javafx.geometry.Point2D} class
 */
public class Point {
    /**
     * Inner Point2D javafx object
     */
    private Point2D inner;

    /**
     * Returns the x coordinate of the point
     * @return the x coordinate of the point
     */
    public double getX() {
        return inner.getX();
    }

    /**
     * Returns the y coordinate of the point
     * @return the y coordinate of the point
     */
    public double getY() {
        return inner.getY();
    }

    /**
     * Sets the x coordinate of the point
     * @param x new x coordinate
     */
    public void setX(double x) {
        inner = new Point2D(x, getY());
    }

    /**
     * Sets the y coordinate of the point
     * @param y new y coordinate
     */
    public void setY(double y) {
        inner = new Point2D(getX(), y);
    }

    /**
     * Computes magnitude (length) of the relative magnitude vector represented
     * by this instance.
     * @return magnitude of the vector
     */
    public double magnitude() {
        return inner.magnitude();
    }

    /**
     * Returns a point with the coordinates of the specified point added to the
     * coordinates of this point.
     * @param p2 the point whose coordinates are to be added
     * @return the point with added coordinates
     */
    public Point add(Point p2) {
        return new Point(inner.add(p2.inner));
    }

    /**
     * Returns a point with the coordinates of the specified point subtracted
     * from the coordinates of this point.
     * @param p2 the point whose coordinates are to be subtracted
     * @return the point with subtracted coordinates
     */
    public Point subtract(Point p2) {
        return new Point(inner.subtract(p2.inner));
    }

    /**
     * Returns a point with the coordinates of this point multiplied
     * by the specified factor
     * @param factor the factor multiplying the coordinates
     * @return the point with multiplied coordinates
     */
    public Point multiply(double factor) {
        return new Point(inner.multiply(factor));
    }

    /**
     * Returns a point which lies in the middle between this point and the
     * specified point.
     * @param p2 the other endpoint
     * @return the point in the middle
     */
    public Point midpoint(Point p2) {
        return new Point(inner.midpoint(p2.inner));
    }

    /**
     * Computes dot (scalar) product of the vector represented by this instance
     * and the specified vector.
     * @param p2 the other vector
     * @return the dot product of the two vectors
     */
    public double dotProduct(Point p2) {
        return inner.dotProduct(p2.inner);
    }

    /**
     * Computes the angle (in degrees) between the three points with this point
     * as a vertex.
     * @param p2 one point
     * @param p3 other point
     * @return angle between the vectors (this, p2) and (this, p3) measured
     *         in degrees, {@code NaN} if the three points are not different
     *         from one another
     */
    public double angle(Point p2, Point p3) {
        return inner.angle(p2.inner, p3.inner);
    }


    /**
     * Computes the signed angle (in degrees) between the three points with this point
     * as a vertex. Result between 0 and 360.
     * @param p2 one point
     * @param p3 other point
     * @return angle between the vectors (this, p2) and (this, p3)
     */
    public double angle2(Point p2, Point p3) {
        final Point va = p2.subtract(this);
        final Point vb = p3.subtract(this);

        final double a1 = Math.toDegrees(Math.atan2(va.getY(), va.getX())) + 180;
        final double a2 = Math.toDegrees(Math.atan2(vb.getY(), vb.getX())) + 180;

        return (a2 - a1 + 360) % 360;
    }

    /**
     * Computes the distance between this point and the specified {@code point}.
     *
     * @param point the other point
     * @return the distance between this point and the specified {@code point}.
     */
    public double distance(Point point) {
        return inner.distance(point.inner);
    }

    /**
     * Computes the area of the triangle formed by the three points
     * @param p2 second vertex
     * @param p3 third vertex
     * @return area of the triangle
     */
    public double area(Point p2, Point p3) {
        return 0.5 * Math.abs(
            this.getX() * (p2.getY() - p3.getY()) +
            p2.getX() * (p3.getY() - this.getY()) +
            p3.getX() * (this.getY() - p2.getY())
        );
    }

    /**
     * Approximate the triangle area on the Earth surface using an equirectangular projection.<br>
     * x is longitude, y is latitude. Output is in km^2.
     * @param p2 second vertex
     * @param p3 third vertex
     * @return area of the triangle in km^2
     */
    public double areaMap(Point p2, Point p3) {
        final double earthRadiusKm = 6371.0;

        double lat0 = Math.toRadians((this.getY() + p2.getY() + p3.getY()) / 3.0);

        double x0 = Math.toRadians(this.getX()) * earthRadiusKm * Math.cos(lat0);
        double y0 = Math.toRadians(this.getY()) * earthRadiusKm;
        double x1 = Math.toRadians(p2.getX()) * earthRadiusKm * Math.cos(lat0);
        double y1 = Math.toRadians(p2.getY()) * earthRadiusKm;
        double x2 = Math.toRadians(p3.getX()) * earthRadiusKm * Math.cos(lat0);
        double y2 = Math.toRadians(p3.getY()) * earthRadiusKm;

        return 0.5 * Math.abs(
            x0 * (y1 - y2) +
            x1 * (y2 - y0) +
            x2 * (y0 - y1)
        );
    }

    /**
     * Approximate the distance between two points on the Earth surface using an
     * equirectangular approximation.
     * <p>
     * Coordinates are interpreted as longitude (x) and latitude (y). This method
     * is suitable for distances under about 100 km and away from the poles.
     * </p>
     * @param point the other point with longitude and latitude coordinates
     * @return approximate distance between the two points in kilometers
     */
    public double distanceMap(Point point) {
        final double earthRadiusKm = 6371.0;

        double lat0 = Math.toRadians(this.getY());
        double lat1 = Math.toRadians(point.getY());
        double lon0 = Math.toRadians(this.getX());
        double lon1 = Math.toRadians(point.getX());

        double x = (lon1 - lon0) * Math.cos((lat0 + lat1) / 2.0);
        double y = lat1 - lat0;

        return earthRadiusKm * Math.sqrt(x * x + y * y);
    }

    /**
     * Builds a point from a given {@link javafx.geometry.Point2D} point
     * @param point
     */
    private Point(Point2D point) {
        inner = point;
    }

    /**
     * Builds a point from the given coordinates.
     * @param x the x coordinate of the point
     * @param y the y coordinate of the point
     */
    public Point(double x, double y) {
        this(new Point2D(x, y));
    }

    @Override
    public String toString() {
        return inner.toString();
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof Point point) {
            return inner.equals(point.inner);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return inner.hashCode();
    }
}
