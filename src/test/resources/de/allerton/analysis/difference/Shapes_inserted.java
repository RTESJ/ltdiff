package demo.shapes;

public class Shapes
{
  private int width;
  private int height;

  public Shapes(int width, int height)
  {
    this.width = width;
    this.height = height;
  }

  public int area()
  {
    return width * height;
  }

  public int diagonalSquared()
  {
    return width * width + height * height;
  }

  public int perimeter()
  {
    return 2 * (width + height);
  }

  public boolean isSquare()
  {
    return width == height;
  }
}
