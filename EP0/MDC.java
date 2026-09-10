/******************************************************************************
 *
 * MAC0121 ALGORITMOS E ESTRUTURAS DE DADOS I
 * Aluno: Elisa Araujo Cristo
 * Numero USP: 15043587
 * Tarefa: EP0
 * Data: 03/09/2026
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

import java.util.Scanner;
public class MDC {
    public static Bezout mdcRec(long a, long b) {
        if (b == 0){
            long d = a;
            return new Bezout(d);
        }
        return mdcRec(b, (a%b));
    }

    public static Bezout mdcIter(long a, long b) {
        if (b == 0){
            return new Bezout(a);
        }
        while (b != 0) {
            long resto = a%b;
            a = b;
            b = resto;
        }
        long d = a;
        return new Bezout(d);
    }

    public static void main(String[] args){
        Scanner in = new Scanner(System.in);

        long a, b;

        while (in.hasNextLong()) {
            a = in.nextLong();
            b = in.nextLong();
            Bezout resu = mdcIter(a, b);
            System.out.println(resu.d);
        }
    }
}
