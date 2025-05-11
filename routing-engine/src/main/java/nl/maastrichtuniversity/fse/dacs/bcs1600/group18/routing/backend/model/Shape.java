package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model;

import java.util.Objects;

public class Shape {
    private final String shapeId;
    private final double shapePtLat;
    private final double shapePtLon;
    private final int shapePtSequence;
    private final double shapeDistTraveled;

    public Shape(String shapeId, double shapePtLat, double shapePtLon, int shapePtSequence, double shapeDistTraveled) {
        this.shapeId = shapeId;
        this.shapePtLat = shapePtLat;
        this.shapePtLon = shapePtLon;
        this.shapePtSequence = shapePtSequence;
        this.shapeDistTraveled = shapeDistTraveled;
    }

    public String getShapeId() {
        return shapeId;
    }

    public double getShapePtLat() {
        return shapePtLat;
    }

    public double getShapePtLon() {
        return shapePtLon;
    }

    public int getShapePtSequence() {
        return shapePtSequence;
    }

    public double getShapeDistTraveled() {
        return shapeDistTraveled;
    }

    @Override
    public String toString() {
        return "Shape{" +
                "shapeId='" + shapeId + '\'' +
                ", shapePtLat=" + shapePtLat +
                ", shapePtLon=" + shapePtLon +
                ", shapePtSequence=" + shapePtSequence +
                ", shapeDistTraveled=" + shapeDistTraveled +
                '}';
    }

    // This class represents the composite key for a Shape
    public static class ShapeId {
        private final String shapeId;
        private final int shapePtSequence;

        public ShapeId(String shapeId, int shapePtSequence) {
            this.shapeId = shapeId;
            this.shapePtSequence = shapePtSequence;
        }

        public String getShapeId() {
            return shapeId;
        }

        public int getShapePtSequence() {
            return shapePtSequence;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            ShapeId shapeId1 = (ShapeId) o;
            return shapePtSequence == shapeId1.shapePtSequence &&
                    Objects.equals(shapeId, shapeId1.shapeId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(shapeId, shapePtSequence);
        }

        @Override
        public String toString() {
            return "ShapeId{" +
                    "shapeId='" + shapeId + '\'' +
                    ", shapePtSequence=" + shapePtSequence +
                    '}';
        }
    }
}