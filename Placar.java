import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Comparator;

public class Placar {
    private static final String NOME_ARQUIVO = "placar.dat"; // Arquivo binário para salvar objetos
    private List<Jogador> jogadores;

    public Placar() {
        this.jogadores = carregarPlacar();
    }

    // Carrega a lista de jogadores do arquivo placar.dat
    private List<Jogador> carregarPlacar() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(NOME_ARQUIVO))) {
            // Tenta ler a lista de objetos do arquivo
            return (List<Jogador>) ois.readObject();
        } catch (FileNotFoundException e) {
            // Ocorre na primeira execução: o arquivo não existe
            return new ArrayList<>();
        } catch (IOException | ClassNotFoundException e) {
            // Erro na leitura ou incompatibilidade de classe
            System.err.println("Erro ao carregar placar. Criando um novo placar. Detalhe: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // Salva a lista de jogadores no arquivo placar.dat
    public void salvarPlacar() {
        // try-with-resources garante que o ObjectOutputStream seja fechado
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(NOME_ARQUIVO))) {
            // Escreve o objeto (a lista completa) no arquivo
            oos.writeObject(jogadores);
        } catch (IOException e) {
            System.err.println("Erro ao salvar placar: " + e.getMessage());
        }
    }

    // Busca um jogador pelo nome (ignora caixa alta/baixa). Se não existe, o cria.
    public Jogador buscarOuCriarJogador(String nome) {
        for (Jogador j : jogadores) {
            if (j.getNome().equalsIgnoreCase(nome)) {
                return j;
            }
        }
        // Se não encontrou, cria um novo jogador com 0 pontos
        Jogador novoJogador = new Jogador(nome, 0);
        jogadores.add(novoJogador);
        return novoJogador;
    }

    public void exibirPlacar() {
        System.out.println("\n--- PLACAR GERAL (Top 5) ---");
        // Uso de Streams e Lambdas para ordenar e limitar a exibição
        jogadores.stream()
                .sorted((j1, j2) -> Integer.compare(j2.getPontuacao(), j1.getPontuacao())) // Ordena do maior para o menor
                .limit(5)
                .forEach(System.out::println);
        System.out.println("----------------------------");
    }
}