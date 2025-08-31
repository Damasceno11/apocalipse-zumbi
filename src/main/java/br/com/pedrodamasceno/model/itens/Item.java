package br.com.pedrodamasceno.model.itens;

public class Item {
    protected String nome;
    protected String descricao;
    protected TipoItem tipo;
    protected int valor;

    public Item(String nome, String descricao, TipoItem tipo, int valor) {
        this.nome = nome;
        this.descricao = descricao;
        this.tipo = tipo;
        this.valor = valor;
    }

    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public TipoItem getTipo() { return tipo; }
    public int getValor() { return valor; }
}