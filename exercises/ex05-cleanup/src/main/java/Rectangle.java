/** A mutable rectangle whose size is described by its width and height. */
public class Rectangle {
  private double width;
  private double height;

  /**
   * Creates a rectangle with the given dimensions.
   *
   * @param width the initial horizontal dimension
   * @param height the initial vertical dimension
   */
  public Rectangle(double width, double height) {
    this.width = width;
    this.height = height;
  }

  /**
   * Returns the product of the rectangle's current dimensions.
   *
   * @return the rectangle's area
   */
  public double area() {
    return width * height;
  }

  /**
   * Multiplies both dimensions by the given factor.
   *
   * @param factor the multiplier applied to the width and height
   */
  public void scale(double factor) {
    width = width * factor;
    height = height * factor;
  }

  /**
   * Compares this rectangle's area with another rectangle's area.
   *
   * @param other the rectangle whose area is compared with this rectangle's area
   * @return whether this rectangle's area is strictly greater than the other's
   */
  public boolean isLargerThan(Rectangle other) {
    return area() > other.area();
  }
}
