import java.io.Serializable;

public class Jogador implements Serializable {
    // ID de versão para garantir a compatibilidade na serialização
    private static final long serialVersionUID = 1L;

    private String nome;
    private int pontuacao;

    public Jogador(String nome, int pontuacao) {
        this.nome = nome;
        this.pontuacao = pontuacao;
    }

    // Getters
    public String getNome() {
        return nome;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    // Setter para adicionar pontuação
    public void adicionarPontuacao(int pontos) {
        this.pontuacao += pontos;
    }

    // Método para exibir no placar
    @Override
    public String toString() {
        return nome + " - Pontuação: " + pontuacao;
    }
}