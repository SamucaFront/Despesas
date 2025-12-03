package app.model;

import jakarta.persistence.*; // Importa todas as anotações JPA
import java.time.LocalDate;

@Entity // Marca esta classe como uma Entidade JPA
@Table(name = "despesas") // Mapeia esta entidade para a tabela 'despesas' no banco
public class Despesa {

    @Id // Define 'id' como a chave primária
    @GeneratedValue(strategy = GenerationType.IDENTITY) // O PostgreSQL gera o ID (SERIAL)
    private int id;

    private String descricao;

    private double valor;

    @Column(name = "data_despesa") // Opcional: define um nome de coluna explícito
    private LocalDate data;

    private String categoria;

    // 1. CONSTRUTOR VAZIO (OBRIGATÓRIO PELO JPA)
    public Despesa() {
    }

    // 2. CONSTRUTOR COMPLETO
    public Despesa(int id, String descricao, double valor, LocalDate data, String categoria) {
        this.id = id;
        this.descricao = descricao;
        this.valor = valor;
        this.data = data;
        this.categoria = categoria;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getValor() {
        return valor;
    }

    public LocalDate getData() {
        return data;
    }

    public String getCategoria() {
        return categoria;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    // O método toCsvString() foi removido pois a persistência agora é gerenciada pelo JPA.
}