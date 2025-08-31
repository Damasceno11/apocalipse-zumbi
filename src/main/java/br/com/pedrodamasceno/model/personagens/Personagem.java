package br.com.pedrodamasceno.model.personagens;

import br.com.pedrodamasceno.model.itens.Arma;
import br.com.pedrodamasceno.model.itens.Inventario;
import br.com.pedrodamasceno.model.itens.Item;
import br.com.pedrodamasceno.model.status.StatusEffect;
import br.com.pedrodamasceno.model.status.EfeitoStatus;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public abstract class Personagem {
    protected String nome;
    protected int saude;
    protected int saudeMaxima;
    protected int forca;
    protected int destreza;
    protected int inteligencia;
    protected int constituicao;
    protected int diasSobrevividos;
    protected int moral;
    protected Inventario inventario;
    protected int cargasHab1;
    protected int cargasHab2;
    protected Arma armaEquipada; // Mudado para Arma específica
    protected final List<StatusEffect> efeitos = new ArrayList<>();

    public Personagem(String nome, int forca, int destreza, int inteligencia, int constituicao, int moralInicial) {
        this.nome = nome;
        this.forca = forca;
        this.destreza = destreza;
        this.inteligencia = inteligencia;
        this.constituicao = constituicao;
        this.saudeMaxima = 100 + (constituicao * 5);
        this.saude = saudeMaxima;
        this.inventario = new Inventario(5 + Math.max(0, constituicao));
        this.diasSobrevividos = 0;
        this.moral = Math.max(0, moralInicial);
        this.cargasHab1 = 2;
        this.cargasHab2 = 1;
    }

    // Métodos abstratos
    public abstract void usarHabilidadeEspecial1();
    public abstract void usarHabilidadeEspecial2();
    public abstract String getDescricaoHabilidade1();
    public abstract String getDescricaoHabilidade2();

    // Métodos de arma CORRIGIDOS
    public Arma getArmaEquipada() {
        return armaEquipada;
    }

    public void equiparArma(Arma arma) {
        if (arma != null && !arma.estaQuebrada()) {
            this.armaEquipada = arma;
        }
    }

    public void desequiparArma() {
        this.armaEquipada = null;
    }

    public boolean temArmaEquipada() {
        return armaEquipada != null && !armaEquipada.estaQuebrada();
    }

    // Resto dos métodos permanecem iguais...
    public int getCargasHabilidade1() { return cargasHab1; }
    public void setCargasHabilidade1(int cargas) { this.cargasHab1 = cargas; }
    public int getCargasHabilidade2() { return cargasHab2; }
    public void setCargasHabilidade2(int cargas) { this.cargasHab2 = cargas; }

    public List<String> aplicarEfeitosInicioTurnoComLogs() {
        List<String> logs = new ArrayList<>();
        Iterator<StatusEffect> it = efeitos.iterator();
        while (it.hasNext()) {
            StatusEffect eff = it.next();
            switch (eff.getTipo()) {
                case VENENO:
                    int danoV = eff.getValor();
                    receberDano(danoV);
                    logs.add(nome + " sofreu " + danoV + " de VENENO (" + (eff.getDuracao()-1) + " turnos restantes).");
                    break;
                case SANGRAMENTO:
                    int danoS = eff.getValor();
                    receberDano(danoS);
                    logs.add(nome + " sangrou e perdeu " + danoS + " HP (" + (eff.getDuracao()-1) + ").");
                    break;
                case CANSACO:
                    logs.add(nome + " está cansado (redução temporária de desempenho).");
                    break;
                case MEDO:
                    logs.add(nome + " está amedrontado (moral reduzida).");
                    break;
                default:
                    break;
            }
            eff.tick();
            if (eff.expirou()) it.remove();
        }
        return logs;
    }

    public int getBuff(EfeitoStatus tipo) {
        return efeitos.stream()
                .filter(e -> e.getTipo() == tipo)
                .mapToInt(StatusEffect::getValor)
                .sum();
    }

    public int getBuffResistencia() {
        return getBuff(EfeitoStatus.RESISTENCIA);
    }

    public void adicionarEfeito(StatusEffect e) {
        if (e != null) efeitos.add(e);
    }

    public void removerEfeito(EfeitoStatus tipo) {
        efeitos.removeIf(s -> s.getTipo() == tipo);
    }

    public boolean temEfeito(EfeitoStatus tipo) {
        return efeitos.stream().anyMatch(e -> e.getTipo() == tipo);
    }

    public void aplicarEfeitosInicioTurno() {
        Iterator<StatusEffect> it = efeitos.iterator();
        while (it.hasNext()) {
            StatusEffect eff = it.next();
            eff.tick();
            if (eff.expirou()) {
                it.remove();
            }
        }
    }

    public void aplicarEfeitosFimTurno() {
        // Pode ser deixado vazio
    }

    public void receberDano(int dano) {
        if (dano < 0) {
            curar(-dano);
            return;
        }
        int danoFinal = dano;
        if (temEfeito(EfeitoStatus.RESISTENCIA)) danoFinal = Math.max(0, danoFinal - 2);
        saude -= danoFinal;
        if (saude < 0) saude = 0;
    }

    public void curar(int quantidade) {
        this.saude = Math.min(this.saude + quantidade, this.saudeMaxima);
    }

    public boolean estaVivo() { return saude > 0; }

    public boolean adicionarItem(Item item) { return inventario.adicionarItem(item); }
    public void removerItem(Item item) { inventario.removerItem(item); }

    public int getMoral() { return moral; }
    public void setMoral(int moral) { this.moral = moral; }
    public void aumentarMoral(int q) { moral += q; }
    public void reduzirMoral(int q) { moral = Math.max(0, moral - q); }

    public int calcularChanceEsquiva() {
        return Math.min(60, destreza * 2 + (moral / 2));
    }

    public int calcularChanceCritico() {
        return Math.min(40, (int)Math.round((forca * 1.5) + (moral / 3)));
    }

    // Getters/Setters
    public String getNome() { return nome; }
    public int getSaude() { return saude; }
    public void setSaude(int saude) { this.saude = saude; }
    public int getSaudeMaxima() { return saudeMaxima; }
    public void setSaudeMaxima(int saudeMaxima) { this.saudeMaxima = saudeMaxima; }
    public int getForca() { return forca; }
    public void setForca(int forca) { this.forca = forca; }
    public int getDestreza() { return destreza; }
    public void setDestreza(int destreza) { this.destreza = destreza; }
    public int getInteligencia() { return inteligencia; }
    public void setInteligencia(int inteligencia) { this.inteligencia = inteligencia; }
    public int getConstituicao() { return constituicao; }
    public void setConstituicao(int constituicao) { this.constituicao = constituicao; }
    public int getDiasSobrevividos() { return diasSobrevividos; }
    public void aumentarDia() { diasSobrevividos++; }
    public Inventario getInventario() { return inventario; }
    public List<StatusEffect> getEfeitosAtivos() { return new ArrayList<>(efeitos); }
}