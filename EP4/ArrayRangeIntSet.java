import java.util.ArrayList;

public class ArrayRangeIntSet implements RangeIntSet {
  private ArrayList<Integer> keys = new ArrayList<Integer>();

  public void insert(int key) {
    keys.add(key);
  }

  public void delete(int key) {
    for (int i = 0; i < keys.size(); i++) {
      if (keys.get(i) == key) {
        keys.remove(i);
        return;
      }
    }
    throw new IllegalArgumentException("missing key: " + key);
  }

  public int count(int lo, int hi) {
    int c = 0;
    for (int key : keys) if (lo <= key && key <= hi) c++;
    return c;
  }
}
