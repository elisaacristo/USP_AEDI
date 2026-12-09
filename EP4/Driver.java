import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;

public class Driver {
  private static class Segment {
    final int id;
    final int x1, x2;           // x1 <= x2
    final int y1, y2;           // y1 <= y2
    boolean active;

    Segment(int id, int x1, int y1, int x2, int y2) {
      this.id = id;
      this.x1 = Math.min(x1, x2);
      this.x2 = Math.max(x1, x2);
      this.y1 = Math.min(y1, y2);
      this.y2 = Math.max(y1, y2);
      this.active = false;
    }

    public boolean horizontal() {
      return y1 == y2;
    }
  }

  // tipos de eventos
  private static final int START = 0; // esquerda de seg. horizontal
  private static final int QUERY = 1; // coord x  de seg. vertical
  private static final int END = 2;   // direita  de seg. horizontal

  private static final class Event implements Comparable<Event> {
    final int x;                // coordenada x
    final int kind;             // START, QUERY ou END
    final Segment segment;

    Event(int x, int kind, Segment segment) {
      this.x = x;
      this.kind = kind;
      this.segment = segment;
    }

    public int compareTo(Event other) {
      // Processar eventos da esquerda para a direita.
      int c;
      if ((c = Integer.compare(x, other.x)) != 0) return c;

      /*
       * Em caso de empate na coordenada x, ordenar pelo tipo
       * do evento: START < QUERY < END.
       *
       * Segmentos horizontais devem ser inseridos antes das consultas
       * (segmentos verticais) e removidos somente depois delas.
       */
      return Integer.compare(kind, other.kind);
    }
  }

  private static ArrayList<Segment> readSegments() {
    ArrayList<Segment> segments = new ArrayList<Segment>();

    while (!StdIn.isEmpty()) {
      String type = StdIn.readString();
      int x1, y1, x2, y2;
      int id = segments.size() + 1;
      if (type.equals("h")) {
        x1 = StdIn.readInt();
        x2 = StdIn.readInt();
        y1 = StdIn.readInt();
        y2 = y1;
        segments.add(new Segment(id, x1, y1, x2, y2));
      } else {
        x1 = StdIn.readInt();
        x2 = x1;
        y1 = StdIn.readInt();
        y2 = StdIn.readInt();
        segments.add(new Segment(id, x1, y1, x2, y2));
      }
    }

    return segments;
  }

  private static ArrayList<Event> makeEvents(ArrayList<Segment> segments) {
    ArrayList<Event> events = new ArrayList<Event>();
    for (Segment s : segments) {
      if (s.horizontal()) {
        events.add(new Event(s.x1, START, s));
        events.add(new Event(s.x2, END,   s));
      } else {
        events.add(new Event(s.x1, QUERY, s));
      }
    }
    Collections.sort(events);
    return events;
  }

  public static void main(String[] args) {
    boolean draw = false;       // sem GUI por padrão
    boolean useTreap = false;   // inicialmente não há Treap implementado
    for (String arg : args) {
      if (arg.equals("--draw")) draw = true;
      else if (arg.equals("--treap")) useTreap = true;
    }

    ArrayList<Segment> segments = readSegments();
    ArrayList<Event> events = makeEvents(segments);
    RangeIntSet active = useTreap ? new Treap() : new ArrayRangeIntSet();

    Viewer viewer = draw ? new Viewer(segments) : null;
    if (viewer != null) viewer.show(null);

    long total = 0;

    if (viewer == null) {       // processar rapidamente!
      for (Event event : events) {
        Segment s = event.segment;

        if (event.kind == START)
          active.insert(s.y1);
        else if (event.kind == END)
          active.delete(s.y1);
        else {
          int count = active.count(s.y1, s.y2);
          // System.out.println("segment " + s.id + ": " + count);
          total += count;
        }
      }
    } else {               // igual, mas com visualização (mais lerdo)
      for (Event event : events) {
        waitKey();
        Segment s = event.segment;

        if (event.kind == START) {
          active.insert(s.y1);
          s.active = true;
        } else if (event.kind == END) {
          active.delete(s.y1);
          s.active = false;
        } else {
          int count = active.count(s.y1, s.y2);
          System.out.println("segment " + s.id + ": " + count);
          total += count;
        }
        viewer.show(event);
      }
    }

    System.out.println("total: " + total);
    if (viewer != null) {
      waitKey();
      System.exit(0);           // fecha a janela/GUI
    }
  }

  public static void waitKey() {
    while (!StdDraw.hasNextKeyTyped()) ;
    StdDraw.nextKeyTyped();
  }

  private static class Viewer {
    private static final Color CURRENT_COLOR  = Color.RED;
    private static final Color ACTIVE_COLOR   = Color.BLUE;
    private static final Color INACTIVE_COLOR = Color.LIGHT_GRAY;
    private static final Color SWEEP_COLOR    = Color.DARK_GRAY;

    private final ArrayList<Segment> segments;
    private double xmin, xmax, ymin, ymax, r;

    Viewer(ArrayList<Segment> segments) {
      this.segments = segments;
      xmin = segments.get(0).x1;
      xmax = segments.get(0).x2;
      ymin = segments.get(0).y1;
      ymax = segments.get(0).y2;

      for (Segment s : segments) {
        xmin = Math.min(xmin, s.x1);
        xmax = Math.max(xmax, s.x2);
        ymin = Math.min(ymin, s.y1);
        ymax = Math.max(ymax, s.y2);
      }

      double dx = Math.max(1, xmax - xmin);
      double dy = Math.max(1, ymax - ymin);

      xmin -= .12 * dx;
      xmax += .12 * dx;
      ymin -= .12 * dy;
      ymax += .12 * dy;
      r = .008 * Math.min(dx, dy);
      StdDraw.setCanvasSize(850, 600);
      StdDraw.setXscale(xmin, xmax);
      StdDraw.setYscale(ymin, ymax);
      StdDraw.enableDoubleBuffering();
    }

    void show(Event event) {
      StdDraw.clear(Color.WHITE);
      StdDraw.setPenRadius(.0025);
      if (event != null) {      // desenha linha de varredura
        StdDraw.setPenColor(SWEEP_COLOR);
        StdDraw.setPenRadius(.0015);
        StdDraw.line(event.x, ymin, event.x, ymax);
      }
      for (Segment s : segments) {
        if (event != null && s.id == event.segment.id) {
          StdDraw.setPenColor(CURRENT_COLOR);
          StdDraw.setPenRadius(.005);
        } else {
          StdDraw.setPenColor(s.active ? ACTIVE_COLOR : INACTIVE_COLOR);
          StdDraw.setPenRadius(.0025);
        }
        StdDraw.line(s.x1, s.y1, s.x2, s.y2);
      }
      StdDraw.setPenColor(Color.BLACK);
      StdDraw.show();
    }
  }
}
