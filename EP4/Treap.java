/******************************************************************************
 *
 * MAC0121 ALGORITMOS E ESTRUTURAS DE DADOS I
 * Aluna: Elisa Araujo Cristo
 * Numero USP: 15043587
 * Tarefa: EP4
 * Data: 02/12/2026
 *
 * DECLARO QUE SOU O ÚNICO AUTOR E RESPONSÁVEL POR ESTE PROGRAMA.  TODAS AS 
 * PARTES DO PROGRAMA, EXCETO AS QUE SÃO BASEADAS EM MATERIAL FORNECIDO  
 * PELO PROFESSOR OU COPIADAS DO LIVRO OU DAS BIBLIOTECAS DE SEDGEWICK & WAYNE, 
 * FORAM DESENVOLVIDAS POR MIM.  EM PARTICULAR, NÃO ESTOU ENTREGANDO CÓDIGO OU
 * PARTES DE CÓDIGO GERADO POR IA. 
 *
 * DECLARO TAMBÉM QUE SOU RESPONSÁVEL POR TODAS AS CÓPIAS DESTE PROGRAMA E
 * QUE NÃO DISTRIBUÍ NEM FACILITEI A DISTRIBUIÇÃO DE CÓPIAS DESTE PROGRAMA.
 *
 ******************************************************************************/

public class Treap implements RangeIntSet {
  private static class Node {
    int key;
    int priority;
    Node left, right;

    // As duas primeiras linhas deste construtor NÃO PODEM SER MUDADAS
    Node(int key) {
      this.key = key;
      this.priority = TreapPriority.next();
    }
  }

  private Node root;

  //Rotação na direita em torno de h
  private static Node rotateRight(Node h) {
    Node x = h.left;
    h.left = x.right;
    x.right = h;
    return x;
  }

  // Rotação na esquerda em torno de h
  private static Node rotateLeft(Node h) {
    Node x = h.right;
    h.right = x.left;
    x.left = h;
    return x;
  }

  public void insert(int key) {
    root = insert(root, key);
  }

  private static Node insert(Node t, int key) {
    if (t == null) return new Node(key);

    if (key < t.key) {
      t.left = insert(t.left, key);
      if (t.left != null && t.left.priority > t.priority) {
        t = rotateRight(t);
      }
    }
    else if (key > t.key) {
      t.right = insert(t.right, key);
      if (t.right != null && t.right.priority > t.priority) {
        t = rotateLeft(t);
      }
    }

    return t;
  }

  // Não precisa modificar, a não ser que requeira correções devido a
  // mudanças que você implemente em Node
  public void delete(int key) {
    root = delete(root, key);
  }

  private static Node delete(Node t, int key) {
    if (t == null) {
      return null;
    }
    if (key < t.key) {
      t.left = delete(t.left, key);
    }
    else if (key > t.key) {
      t.right = delete(t.right, key);
    }
    else {
      return merge(t.left, t.right);
    }
    return t;
  }

  // toda chave em a deve ser menor que toda chave em b;
  // "em a" acima quer dizer "na árvore enraizada em a"
  //e similarmente para b
  private static Node merge(Node a, Node b) {
    if (a == null) return b;
    if (b == null) return a;
    if (a.priority > b.priority) {
      a.right = merge(a.right, b);
      return a;
    }
    else {
      b.left = merge(a, b.left);
      return b;
    }
  }

  public int count(int lo, int hi) {
    if (lo > hi) {
      return 0;
    }
    return count(root, lo, hi);
  }

  private static int count(Node t, int lo, int hi) {
    if (t == null) {
      return 0;
    }
    if (t.key < lo) {
      return count(t.right, lo, hi);
    }
    if (t.key > hi) {
      return count(t.left, lo, hi);
    }
    return 1 + count(t.left, lo, hi) + count(t.right, lo, hi);
  }
}