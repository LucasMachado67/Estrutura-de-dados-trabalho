package org.example.classes;

import org.example.estruturas.pilhas.PilhaLista;

import java.time.LocalTime;

public class Guiche {
    //Identificar qual o guiche que o cliente foi atendido
    private final int id;
    //Reutilizar o mesmo enum do cliente, pois não vai diferenciar tanto
    private TipoCliente tipo;
    private RegistroAtendimento atendimento;
    public Guiche(TipoCliente tipo, int id){
        setTipo(tipo);
        this.id = id;
    }

    public void atenderCliente(RegistroAtendimento atendimento, LocalTime horaAtual){
        this.atendimento = atendimento;
        this.atendimento.iniciarAtendimento(horaAtual, this.id, atendimento.getTipoAtendimento());
    }

    public void encerrarAtendimento(PilhaLista<RegistroAtendimento> registros){
        registros.push(this.atendimento);
    }

    public TipoCliente getTipo() {
        return tipo;
    }

    public void setTipo(TipoCliente tipo) {
        this.tipo = tipo;
    }

    public RegistroAtendimento getAtendimento() {
        return atendimento;
    }

    public void setAtendimento(RegistroAtendimento atendimento) {
        this.atendimento = atendimento;
    }
}
