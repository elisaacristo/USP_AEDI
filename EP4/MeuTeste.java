public class MeuTeste {
  public static void main(String[] args) {
    RangeIntSet conj = new Treap();

    conj.insert(10);
    conj.insert(5);
    conj.insert(20);
    conj.insert(15);

    System.out.println("Entre 5 e 15: " + conj.count(5, 15)); // tem que dar 3 (5, 10, 15)
    System.out.println("Entre 12 e 25: " + conj.count(12, 25)); // tem que dar 2 (15, 20)

    conj.delete(10);
    System.out.println("Entre 5 e 15 apos tirar 10: " + conj.count(5, 15)); // tem que dar 2 (5, 15)
  }
}