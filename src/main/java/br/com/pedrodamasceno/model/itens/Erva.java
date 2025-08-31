package br.com.pedrodamasceno.model.itens;

import br.com.pedrodamasceno.model.personagens.Personagem;
import br.com.pedrodamasceno.model.status.EfeitoStatus;

public class Erva extends Item {
    public Erva(String nome, String descricao) {
        super(nome, descricao, TipoItem.ERVA, 0);
    }

    public void usarCurarStatus(Personagem p) {
        // remove VENENO e SANGRAMENTO (exemplo)
        p.removerEfeito(EfeitoStatus.VENENO);
        p.removerEfeito(EfeitoStatus.SANGRAMENTO);
        p.setMoral(p.getMoral() + 1);
    }
}