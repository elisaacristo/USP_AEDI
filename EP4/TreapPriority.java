import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;

/* Gerador de prioridades aleatórias para o Treap.
 * Prioridades sempre distintas e salvas para serem reproduzidas.
 */
public final class TreapPriority {
  private static final long SEED = 12345678L;
  private static Random random = new Random(SEED);
  private static final HashSet<Integer> used = new HashSet<Integer>();
  private static final ArrayList<Integer> history = new ArrayList<Integer>();

  private TreapPriority() { }

  public static int next() {
    int p;
    do { // sorteia até encontrar valor não utilizado
      p = random.nextInt();
    } while (!used.add(p));
    history.add(p);
    return p;
  }
}
