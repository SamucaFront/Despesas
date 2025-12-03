package app.model;

import java.time.LocalDate;

public class Despesa {
    private int id;
    private String descricao;
    private double valor;
    private LocalDate data;
    private String categoria;

    // Construtor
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

    // Método utilitário para formatar a despesa para o CSV
    public String toCsvString() {
        // Formato: id,descricao,valor,data,categoria
        return String.format("%d,%s,%.2f,%s,%s",
                id, descricao, valor, data.toString(), categoria);
    }
}