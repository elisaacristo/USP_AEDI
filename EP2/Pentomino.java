/******************************************************************************
 *
 * MAC0121 ALGORITMOS E ESTRUTURAS DE DADOS I
 * Aluno: Elisa Araujo Cristo
 * Numero USP: 15043587
 * Tarefa: EP2
 * Data: 05/10/2026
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

import java.util.*;
public class Pentomino{

    //Guardar configurações de cada peça
    static ArrayList<ArrayList<int[][]>> pecas = new ArrayList<>();

    static{
        prepararPecas();
    }

    //
    private static void prepararPecas(){
        for (int p=0; p<12; p++){
            char[][] matrizBase = PentominoPieces.PIECES[p];
            ArrayList<int[][]> configuracoes = new ArrayList<>();

            //Faz o teste das 8 transformações possíveis (4 rotações x 2 reflexões)
            char[][] atual = matrizBase;
            for (int ref=0; ref<2; ref++){
                for (int rot=0; rot<4; rot++){
                    int[][] coord = pegarCoordenadas(atual);
                    if (!temConfiguracao(configuracoes, coord)){
                        configuracoes.add(coord);
                    }
                    atual = rotacionar(atual);
                }
                atual = refletir(atual);
            }
            pecas.add(configuracoes);
        }
    }

    //
    private static char[][] rotacionar(char[][] p){
        char[][] rot = new char[5][5];
        for (int i=0; i<5; i++){
            for (int j=0; j<5; j++){
                rot[j][4-i] = p[i][j]; //90 graus
            }
        }
        return rot;
    }

    //
    private static char[][] refletir(char[][] p){
        char[][] ref = new char[5][5];
        for (int i=0; i<5; i++){
            for (int j=0; j<5; j++){
                ref[i][4-j] = p[i][j]; //Espelha horizontal
            }
        }
        return ref;
    }

    //
    private static int[][] pegarCoordenadas(char[][] p){
        int[][] coord = new int[5][2];
        int conta = 0;
        int refI = -1, refJ = -1;

        //Percorre a matriz de cima para baixo e da esquerda para a direita
        for (int i=0; i<5; i++){
            for (int j=0; j<5; j++){
                if (p[i][j] != 0){
                    if (refI == -1){ 
                        refI = i;
                        refJ = j;
                    }
                    coord[conta][0] = i - refI;
                    coord[conta][1] = j - refJ;
                    conta++;
                }
            }
        }
        return coord;
    }

    //
    private static boolean temConfiguracao(ArrayList<int[][]> lista, int[][] coord){
        for (int[][] existe : lista){
            if (Arrays.deepEquals(existe, coord)) return true;
        }
        return false;
    }

    //
    static char[] letras = {'F', 'I', 'L', 'P', 'N', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z'};

    //
    private static boolean resolver(char[][] tabuleiro, boolean[] usada){
        int linhas = tabuleiro.length;
        int colunas = tabuleiro[0].length;
        int linhaVazia = -1;
        int colunaVazia = -1;

        for (int i=0; i<linhas; i++){
            for (int j=0; j<colunas; j++){
                if (tabuleiro[i][j] == '\0'){
                    linhaVazia = i;
                    colunaVazia = j;
                    break;
                }
            }
            if (linhaVazia != -1) break;
        }

        if (linhaVazia == -1){
            return true;
        }

        for (int p=0; p<12; p++){
            if (!usada[p]){
                for (int[][] config : pecas.get(p)){
                    if (encaixa(tabuleiro, config, linhaVazia, colunaVazia)){
                        
                        colocarPeca(tabuleiro, config, linhaVazia, colunaVazia, letras[p]);
                        usada[p] = true;

                        if (!podar(tabuleiro)) {
                            if (resolver(tabuleiro, usada)){
                                return true;
                            }
                        }

                        colocarPeca(tabuleiro, config, linhaVazia, colunaVazia, '\0');
                        usada[p] = false;
                    }
                }
            }
        }

        return false;
    }

    //
    private static boolean encaixa(char[][] tabuleiro, int[][] config, int l, int c){
        int linhas = tabuleiro.length;
        int colunas = tabuleiro[0].length;

        for (int k=0; k<5; k++){
            int novaL = l + config[k][0];
            int novaC = c + config[k][1];

            if (novaL < 0 || novaL >= linhas || novaC < 0 || novaC >= colunas){
                return false;
            }
            //Vê se bate em outra peça/obstáculo
            if (tabuleiro[novaL][novaC] != '\0'){
                return false;
            }
        }
        return true;
    }

    //
    private static void colocarPeca(char[][] tabuleiro, int[][] config, int l, int c, char letra){
        for (int k=0; k<5; k++){
            tabuleiro[l + config[k][0]][c + config[k][1]] = letra;
        }
    }

    //cima, baixo, esquerda, direita
    static int vizinhos = 4;
    static int[] di = {-1, 1, 0, 0};
    static int[] dj = {0, 0, -1, 1};

    //Procura componentes conexas de casas vazias
    private static boolean podar(char[][] tabuleiro){
        int linhas = tabuleiro.length;
        int colunas = tabuleiro[0].length;
        boolean[][] visitado = new boolean[linhas][colunas];

        for (int i=0; i<linhas; i++){
            for (int j=0; j<colunas; j++){
                //Achou uma casa livre e !visitado? conta o tamanho
                if (tabuleiro[i][j] == '\0' && !visitado[i][j]){
                    int tamanhoComponente = contarComponente(tabuleiro, visitado, i, j);
                    
                    if (tamanhoComponente % 5 != 0){
                        return true; //Poda
                    }
                }
            }
        }
        return false;
    }

    //DFS
    private static int contarComponente(char[][] tabuleiro, boolean[][] visitado, int l, int c){
        int linhas = tabuleiro.length;
        int colunas = tabuleiro[0].length;
        
        if (l < 0 || l >= linhas || c < 0 || c >= colunas) return 0;
        
        if (tabuleiro[l][c] != '\0' || visitado[l][c]) return 0;

        visitado[l][c] = true;
        int cont = 1;

        for (int k=0; k<vizinhos; k++){
            cont += contarComponente(tabuleiro, visitado, l + di[k], c + dj[k]);
        }
        
        return cont;
    }
    
    //
    public static boolean solve(char[][] tabuleiro){
        boolean[] usada = new boolean[12]; //Vê quais peças estão no tabuleiro
        return resolver(tabuleiro, usada);
    }

    //
    public static void main(String[] args){
        Scanner in = new Scanner(System.in);
        if (!in.hasNextInt()) return;

        int m = in.nextInt();
        int n = in.nextInt();
        int b = in.nextInt();

        char[][] tabuleiro = new char[m][n];
        
        //Obstáculos no tabuleiro
        for (int k = 0; k < b; k++){
            int i = in.nextInt();
            int j = in.nextInt();
            tabuleiro[i][j] = 'B';
        }

        System.out.println("Procurando solução " + m + "x" + n);
        
        long inicio = System.currentTimeMillis();
        boolean temSolucao = solve(tabuleiro);
        long fim = System.currentTimeMillis();

        if (temSolucao){
            System.out.println("Solução encontrada em " + (fim - inicio) + "ms");
            for (int i=0; i<m; i++){
                for (int j=0; j<n; j++){
                    System.out.print(tabuleiro[i][j] == '\0' ? '.' : tabuleiro[i][j]);
                }
                System.out.println();
            }
        } else{
            System.out.println("Sem solução (Tempo: " + (fim - inicio) + "ms).");
        }
    }
}