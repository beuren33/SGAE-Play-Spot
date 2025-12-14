package model;

public class Quadra {
    private int id;
    private String nome;
    private TipoQuadra tipo;
    private double valorHora;
    private String descricao;
    private boolean disponivel;

    public enum TipoQuadra {
        BEACH_TENIS("Beach Tênis"),
        FUTEBOL_SOCIETY("Futebol Society"),
        VOLEI_AREIA("Vôlei de Areia");

        private final String descricao;

        TipoQuadra(String descricao) {
            this.descricao = descricao;
        }

        public String getDescricao() {
            return descricao;
        }
    }

    public Quadra() {}
    @Override
    public String toString() {
        return nome + " - " + tipo.getDescricao() + " (R$ " + valorHora + "/hora)";
    }

    public Quadra(String nome, TipoQuadra tipo, double valorHora, String descricao) {
        this.nome = nome;
        this.tipo = tipo;
        this.valorHora = valorHora;
        this.descricao = descricao;
        this.disponivel = true;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public TipoQuadra getTipo() { return tipo; }
    public void setTipo(TipoQuadra tipo) { this.tipo = tipo; }

    public double getValorHora() { return valorHora; }
    public void setValorHora(double valorHora) { this.valorHora = valorHora; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public boolean isDisponivel() { return disponivel; }
    public void setDisponivel(boolean disponivel) { this.disponivel = disponivel; }
}