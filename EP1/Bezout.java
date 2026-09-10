import java.math.BigInteger;

public class Bezout {
  long d, x, y;

  public Bezout(long d) {
    this(d, 0, 0); // delega para o outro construtor
  }

  public Bezout(long d, long x, long y) {
    this.d = d;
    this.x = x;
    this.y = y;
  }

  public Bezout flip() {
    return new Bezout(d, y, x);
  }

  public Bezout liftB2(long a, long b) { // "hard" case
    // this is Bezout for (a,b)
    // return Bezout for (a,2*b)
    if ((y & 1L) == 0)
      return new Bezout(d, x, y >> 1);
    else
      return new Bezout(d, x + b / d, (y - a / d) >> 1);
  }

  boolean verify(long a, long b) {
    // sanity checks
    if (d <= 0 || a < 0 || b < 0 || (0 == a && 0 == b)) {
      return false;
    }

    if (a % d != 0 || b % d != 0) { // not divisor
      return false;
    }

    BigInteger aa = BigInteger.valueOf(a);
    BigInteger bb = BigInteger.valueOf(b);
    BigInteger dd = BigInteger.valueOf(d);
    BigInteger xx = BigInteger.valueOf(x);
    BigInteger yy = BigInteger.valueOf(y);

    return aa.multiply(xx).add(bb.multiply(yy)).equals(dd);
  }
}
