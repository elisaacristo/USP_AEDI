import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class TestaArquivo {
  public static void main(String[] args) throws FileNotFoundException {
    if (args.length < 1) {
      System.out.println("Uso: java TestaArquivo <arquivo.in>");
      return;
    }

    RangeIntSet conj = new Treap();
    int totalInseridos = 0;

    long inicio = System.nanoTime();

    Scanner sc = new Scanner(new File(args[0]));
    while (sc.hasNext()) {
      String token = sc.next();
      if (sc.hasNextInt()) {
        // Quando o token for v ou h, o próximo elemento é um número inteiro
        int valor = sc.nextInt();
        conj.insert(valor);
        totalInseridos++;
      }
    }
    sc.close();

    long fim = System.nanoTime();
    double tempoMs = (fim - inicio) / 1_000_000.0;

    System.out.println("Arquivo: " + args[0]);
    System.out.println("Valores lidos/inseridos: " + totalInseridos);
    System.out.printf("Tempo de insercao: %.2f ms%n", tempoMs);
    System.out.println("Count [0, 100]: " + conj.count(0, 100));
    System.out.println("Count [100, 1000]: " + conj.count(100, 1000));
    System.out.println("Count [1000, 1000000]: " + conj.count(1000, 1000000));
  }
}