package csc305.ass2;

/**
 * @author Christian Moran
 * @version 1.0
 * Square class that represents a square.
 */
public final class Square {
    private final String fileName;
    private final int lineCount;
    private final int controlFlowCount;
    private final int dependencyCount;
    private final double instability;
    private final int abstractness;
    private final float opacity;
    private final double averageLineCount;

    public Square(String fileName, int lineCount, int controlFlowCount, int dependencyCount, double instability, int abstractness, float opacity, double averageLineCount) {
        this.fileName = fileName;
        this.lineCount = lineCount;
        this.controlFlowCount = controlFlowCount;
        this.dependencyCount = dependencyCount;
        this.instability = instability;
        this.abstractness = abstractness;
        this.opacity = opacity;
        this.averageLineCount = averageLineCount;
    }

    public String getFileName() {
        return fileName;
    }

    public int getLineCount() {
        return lineCount;
    }

    public int getControlFlowCount() {
        return controlFlowCount;
    }

    public int getDependencyCount() {
        return dependencyCount;
    }

    public double getInstability() {
        return instability;
    }

    public int getAbstractness() {
        return abstractness;
    }

    public float getOpacity() {
        return opacity;
    }

    public double getAverageLineCount() {
        return averageLineCount;
    }
}