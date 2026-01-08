import java.util.Scanner;
import java.util.Random;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.stream.Collectors;

public class JogoDaForcaCompleto {

    // --- A. MÉTODO PARA DESENHAR A FORCA ---
    public static void desenharForca(int erros) {
        // Implementação dos 7 estágios da forca
        String[] forca = new String[7];
        forca[0] = "  +---+\n  |   |\n      |\n      |\n      |\n      |\n=========";
        forca[1] = "  +---+\n  |   |\n  O   |\n      |\n      |\n      |\n=========";
        forca[2] = "  +---+\n  |   |\n  O   |\n  |   |\n      |\n      |\n=========";
        forca[3] = "  +---+\n  |   |\n  O   |\n /|   |\n      |\n      |\n=========";
        forca[4] = "  +---+\n  |   |\n  O   |\n /|\\  |\n      |\n      |\n=========";
        forca[5] = "  +---+\n  |   |\n  O   |\n /|\\  |\n /    |\n      |\n=========";
        forca[6] = "  +---+\n  |   |\n  O   |\n /|\\  |\n / \\  |\n      |\n=========";

        System.out.println(forca[erros]);
    }

    // --- B. MÉTODO PARA LER PALAVRAS DO ARQUIVO ---
    public static List<String> lerPalavrasDoArquivo(String nomeArquivo) {
        List<String> palavras = new ArrayList<>();

        try {
            File arquivo = new File(nomeArquivo);
            Scanner scannerArquivo = new Scanner(arquivo);

            if (scannerArquivo.hasNextLine()) {
                String linha = scannerArquivo.nextLine();

                palavras = Arrays.stream(linha.split(","))
                        .map(String::trim)
                        .filter(p -> !p.isEmpty())
                        .collect(Collectors.toList());
            }
            scannerArquivo.close();

        } catch (FileNotFoundException e) {
            System.err.println("ERRO: O arquivo de palavras '" + nomeArquivo + "' não foi encontrado.");
            System.err.println("Usando banco de palavras de EMERGÊNCIA.");
            return new ArrayList<>(Arrays.asList("COMPUTADOR", "TECNOLOGIA", "PROGRAMA"));
        }

        return palavras;
    }

    // --- C. MÉTODO PRINCIPAL (MAIN) ---
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Random random = new Random();

        // 1. Carregar Placar e Identificar Jogador
        Placar placar = new Placar();

        System.out.println("====== JOGO DA FORCA ======");
        System.out.print("Digite seu nome de jogador: ");
        // Lendo e limpando o nome do jogador
        String nomeJogador = scanner.nextLine().trim();

        Jogador jogadorAtual = placar.buscarOuCriarJogador(nomeJogador);

        System.out.println("\nOlá, " + jogadorAtual.getNome() + "! Sua pontuação atual é: " + jogadorAtual.getPontuacao());
        placar.exibirPlacar();

        // 2. Configuração do Jogo
        List<String> bancoDePalavras = lerPalavrasDoArquivo("palavras.txt");

        if (bancoDePalavras.isEmpty()) {
            System.out.println("ERRO FATAL: Banco de palavras vazio. O jogo não pode começar.");
            scanner.close();
            return;
        }

        String palavraSecreta = bancoDePalavras.get(random.nextInt(bancoDePalavras.size())).toUpperCase();

        final int MAX_TENTATIVAS = 6;
        int erros = 0;

        char[] palavraDisplay = new char[palavraSecreta.length()];
        Arrays.fill(palavraDisplay, '_');

        String letrasTentadas = "";
        boolean palavraAdivinhada = false;

        System.out.println("\n--- INÍCIO DA PARTIDA ---");
        System.out.println("A palavra tem " + palavraSecreta.length() + " letras. Você tem " + MAX_TENTATIVAS + " chances.");

        // --- 3. LOOP PRINCIPAL DO JOGO COM VALIDAÇÃO REFORÇADA ---
        while (erros < MAX_TENTATIVAS && !palavraAdivinhada) {

            desenharForca(erros);

            System.out.println("\nPalavra: " + String.valueOf(palavraDisplay));
            System.out.println("Erros: " + erros + "/" + MAX_TENTATIVAS);
            System.out.println("Letras Tentadas: " + (letrasTentadas.isEmpty() ? "Nenhuma" : letrasTentadas));

            System.out.print("Digite uma letra: ");
            String entrada = scanner.nextLine().toUpperCase().trim();

            // **1. VALIDAÇÃO DE TAMANHO/TIPO**
            if (entrada.length() != 1 || !Character.isLetter(entrada.charAt(0))) {
                System.out.println("⚠️ Entrada inválida! Digite exatamente uma letra (não números ou símbolos).");
                continue; // Volta ao início sem penalidade
            }

            char letraTentada = entrada.charAt(0);

            // **2. VALIDAÇÃO DE REPETIÇÃO**
            if (letrasTentadas.contains(String.valueOf(letraTentada))) {
                System.out.println("❌ Letra '" + letraTentada + "' já tentada. Tente outra.");
                continue; // Volta ao início sem penalidade
            }

            // Se passou das validações, a letra é registrada
            letrasTentadas += letraTentada;

            // Lógica de Acerto ou Erro
            boolean acerto = false;

            for (int i = 0; i < palavraSecreta.length(); i++) {
                if (palavraSecreta.charAt(i) == letraTentada) {
                    palavraDisplay[i] = letraTentada;
                    acerto = true;
                }
            }

            if (acerto) {
                System.out.println("✅ Acertou! A letra '" + letraTentada + "' está na palavra.");
                // Verifica condição de vitória
                if (String.valueOf(palavraDisplay).equals(palavraSecreta)) {
                    palavraAdivinhada = true;
                }
            } else {
                erros++; // Apenas conta o erro se a letra for válida e não estiver na palavra
                System.out.println("🛑 Errou! A letra '" + letraTentada + "' não está na palavra.");
            }
        }

        // --- 4. CONCLUSÃO DO JOGO E PONTUAÇÃO ---
        scanner.close();
        desenharForca(erros);

        System.out.println("\n==================================");
        if (palavraAdivinhada) {
            System.out.println("🎉 PARABÉNS! VOCÊ VENCEU!");

            // Pontuação: valor base (10) multiplicado pelas chances restantes
            int pontosGanhos = 10 * (MAX_TENTATIVAS - erros);
            jogadorAtual.adicionarPontuacao(pontosGanhos);

            System.out.println("Você ganhou " + pontosGanhos + " pontos!");
        } else {
            System.out.println("💀 FIM DE JOGO! VOCÊ FOI ENFORCADO.");
        }
        System.out.println("A palavra secreta era: " + palavraSecreta);
        System.out.println("Pontuação Total de " + jogadorAtual.getNome() + ": " + jogadorAtual.getPontuacao());
        System.out.println("==================================");

        // Salva o placar atualizado e exibe o ranking final
        placar.salvarPlacar();
        placar.exibirPlacar();
    }
}