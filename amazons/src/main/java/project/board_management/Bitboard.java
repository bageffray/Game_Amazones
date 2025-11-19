package project.board_management;

/**
 * Represents a two-dimensional board using a compact bitwise representation.
 * A square is represented as a single bit inside an array of long integers.
 */
public class Bitboard implements Cloneable {
  /** The size of the board (number of rows and columns) */
  private int size;
  /** Array of long integers representing the board state */
  private long[] bitboards;
  /** Out of bitboard bounds error message */
  private static final String OUT_OF_BOUNDS = "Coordinates out of bounds";
  /** The size of a long integer */
  private static final int LONG_INT_SIZE = 64;

  /**
   * Constructor for the Bitboard class.
   * Initializes a bitboard of the given size.
   *
   * @param size The dimension of the board (size x size).
   *             Must be a positive integer.
   */
  public Bitboard(final int size) {
    if (size <= 0) {
      throw new IllegalArgumentException("Illegal bitboard size " + size);
    }
    this.size = size;
    final int numLongs =
            (size * size + LONG_INT_SIZE - 1) /
                    LONG_INT_SIZE; // Determine how many long we need to stock the bitboard
    this.bitboards = new long[numLongs];
  }

  /**
   * Get the size of the bitboard.
   *
   * @return The size of the board.
   */
  public int getSize() { return this.size; }

  /**
   * Return the value inside the square
   *
   * @param xCoordinate of the demanded square
   * @param yCoordinate of the demanded square
   * @return a 0 or a 1 in int
   */
  public int getSquare(final int xCoordinate, final int yCoordinate) {
    if (!isValid(xCoordinate, yCoordinate)) {
      throw new IllegalArgumentException(OUT_OF_BOUNDS);
    }
    final int index = yCoordinate * size + xCoordinate;
    final int longIndex = index / LONG_INT_SIZE;
    final int bitIndex = index % LONG_INT_SIZE;
    return (bitboards[longIndex] & (1L << bitIndex)) == 0 ? 0 : 1;
  }

  /**
   * Change the demanded square from a zero to a one or from a one to a zero
   *
   * @param xCoordinate of the demanded square
   * @param yCoordinate of the demanded square
   */
  public void toggleSquare(final int xCoordinate, final int yCoordinate) {
    if (!isValid(xCoordinate, yCoordinate)) {
      throw new IllegalArgumentException(OUT_OF_BOUNDS);
    }
    final int index = yCoordinate * size + xCoordinate;
    final int longIndex = index / LONG_INT_SIZE;
    final int bitIndex = index % LONG_INT_SIZE;
    bitboards[longIndex] ^= (1L << bitIndex); // byte inversion
  }

  /**
   * Make the demanded square at zero
   *
   * @param xCoordinate of the demanded square
   * @param yCoordinate of the demanded square
   */
  public void clearSquare(final int xCoordinate, final int yCoordinate) {
    if (!isValid(xCoordinate, yCoordinate)) {
      throw new IllegalArgumentException(OUT_OF_BOUNDS);
    }
    final int index = yCoordinate * size + xCoordinate;
    final int longIndex = index / LONG_INT_SIZE;
    final int bitIndex = index % LONG_INT_SIZE;
    bitboards[longIndex] &= ~(1L << bitIndex); // Set byte to 0
  }

  /**
   * Checks if the provided coordinates are within the valid board boundaries.
   *
   * @param xCoordinate The x-coordinate to check.
   * @param yCoordinate The y-coordinate to check.
   * @return true if the coordinates are valid, false otherwise.
   */
  private boolean isValid(final int xCoordinate, final int yCoordinate) {
    return xCoordinate >= 0 && xCoordinate < size && yCoordinate >= 0 &&
            yCoordinate < size;
  }

  /**
   * Check if the square is completely empty (bit not activated).
   *
   * @return true if the square is empty, false otherwise.
   */
  public boolean isSquareEmpty(final int xCoordinate, final int yCoordinate) {
    if (!isValid(xCoordinate, yCoordinate)) {
      throw new IllegalArgumentException(OUT_OF_BOUNDS);
    }
    final int index = yCoordinate * size + xCoordinate;
    final int longIndex = index / LONG_INT_SIZE;
    final int bitIndex = index % LONG_INT_SIZE;
    return (bitboards[longIndex] & (1L << bitIndex)) == 0;
  }

  /**
   * Check if the square is 1 (bit activated).
   *
   * @return true if the square is 1, false otherwise.
   */
  public boolean isSquareOne(final int xCoordinate, final int yCoordinate) {
    return !isSquareEmpty(xCoordinate, yCoordinate);
  }

  /** Copy into this bits from other */
  public void copyFrom(final Bitboard other) {
    if (this.size != other.size) {
      throw new IllegalArgumentException("Bitboard sizes do not match.");
    }
    for (int i = 0; i < bitboards.length; i++) {
      this.bitboards[i] = other.bitboards[i];
    }
  }

  @Override
  public boolean equals(final Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }

    final Bitboard bitboard = (Bitboard)obj;

    return size == bitboard.size &&
            java.util.Arrays.equals(bitboards, bitboard.bitboards);
  }

  @Override
  public int hashCode() {
    int result = Integer.hashCode(size);
    result = 31 * result + java.util.Arrays.hashCode(bitboards);
    return result;
  }

  /**
   * Clones bitboard to create a deep copy.
   *
   * @return A new Bitboard object with copied data.
   * @throws CloneNotSupportedException if cloning is not supported.
   */
  @Override
  public Bitboard clone() throws CloneNotSupportedException {
    final Bitboard clonedBitboard = (Bitboard)super.clone();
    clonedBitboard.size = this.size;
    clonedBitboard.bitboards = this.bitboards.clone();
    return clonedBitboard;
  }
}
