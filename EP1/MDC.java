/******************************************************************************
 *
 * MAC0121 ALGORITMOS E ESTRUTURAS DE DADOS I
 * Aluno: Elisa Araujo Cristo
 * Numero USP: 15043587
 * Tarefa: EP1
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
public class MDC{
    public static Bezout mdcRec(long a, long b){
        if (b == 0) return new Bezout(a);

        return mdcRec(b, (a%b));
    }

    public static Bezout mdcIter(long a, long b){
        if (b == 0) return new Bezout(a);

        while (b != 0){
            long resto = a%b;
            a = b;
            b = resto;
        }

        return new Bezout(a);
    }

    public static Bezout mdcClsRec(long a, long b){
        if (b == 0) return new Bezout(a, 1, 0);

        else{
            Bezout resu = mdcClsRec(b, (a%b));
            long q = a/b;
            long x = resu.y;
            long y = resu.x-q * resu.y;
            return new Bezout(resu.d, x, y);
        }
    }

    public static Bezout mdcClsIter(long a, long b){
        if (b == 0) return new Bezout(a, 1, 0);

        long r0=a, x0=1, y0=0;
        long r1=b, x1=0, y1=1;

        while (r1 != 0){
            long q = r0/r1;
            long resto = r0%r1;
            long x = x0 - q * x1;
            long y = y0 - q * y1;

            //Atualizando valores
            r0 = r1;
            r1 = resto;
            x0 = x1;
            x1 = x;
            y0 = y1;
            y1 = y;
        }

        return new Bezout(r0, x0, y0);
    }

    public static Bezout mdcBinRec(long a, long b){
        if (b == 0) return new Bezout(a, 1, 0);
        if (a == 0) return new Bezout(b, 0, 1);

        // B1
        else if (((a | b) & 1) == 0){
            Bezout resu = mdcBinRec(a >> 1, b >> 1); 
            return new Bezout((resu.d * 2), resu.x, resu.y);
        }
        // B2
        else if (((a & 1) != 0) && ((b & 1) == 0)){
            Bezout resu = mdcBinRec(a, b >> 1); 
            return resu.liftB2(a, b >> 1);
        }
        // B3
        else if ((((a | b) & 1) != 0) && a <= b){
            Bezout resu = mdcBinRec(a, b-a);
            return new Bezout(resu.d, (resu.x - resu.y), resu.y);
        }
        // B4
        else{
            return mdcBinRec(b, a).flip();
        }
    }

    public static Bezout mdcBinIter(long a, long b){
        if (b == 0) return new Bezout(a, 1, 0);
        if (a == 0) return new Bezout(b, 0, 1);

        //Passo 0
        int k=0;

        while (((a | b) & 1) == 0){
            a >>= 1;
            b >>= 1;
            k++;
        }

        long barA = a;
        long barB = b;

        //Passo 1
        boolean troca = false;
        if ((barA & 1) == 0){
            long aux = barA; 
            barA = barB; 
            barB = aux;
            troca = true;
        }

        //Passo 2
        long r0 = barA, x0 = 1, y0 = 0;
        long r1 = barB, x1 = 0, y1 = 1;

        long constA = barA;
        long constB = barB;

        while (r1 != 0){
            while ((r1 & 1) == 0){
                r1 >>= 1;
                if ((x1 & 1) != 0 || (y1 & 1) != 0){
                    x1 += constB;
                    y1 -= constA;
                }
                x1 >>= 1;
                y1 >>= 1;
            }

            if (r0 <= r1){
                r1 -= r0;
                x1 -= x0;
                y1 -= y0;
            }
            else{
                long tr = r0;
                r0 = r1;
                r1 = tr;
                long tx = x0;
                x0 = x1;
                x1 = tx;
                long ty = y0;
                y0 = y1;
                y1 = ty;
            }
        }

        long dFim = r0 << k;
        Bezout resu = new Bezout(dFim, x0, y0);
        
        if (troca){
            return resu.flip();
        }
        return resu;
    }

    public static void main(String[] args){
        Scanner in = new Scanner(System.in);

        long a, b;

        while (in.hasNextLong()){
            a = in.nextLong();
            b = in.nextLong();
            Bezout resu = mdcBinRec(a, b);
            if (!resu.verify(a, b)){
                System.out.println(resu.d + " Erro em: " + a + ", " + b);
            } 
            else{
                System.out.println(resu.d);
            }
        }
    }
}
