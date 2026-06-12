package org.example.classes;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ThreadLocalRandom;

public class RegistroAtendimento implements Comparable<RegistroAtendimento> {

    private int idCliente;
    private LocalTime horaEntrada;
    private int tempoAtendimento;
    private LocalTime horaInicioAtendimento;
    private int guicheAtendido;
    private TipoCliente tipoAtendimento;
    //Necessario para dizer qual ordenacao fazer
    public static boolean ordenarPorCronologia = false;

    public RegistroAtendimento( int idCliente, LocalTime horaEntrada){
        setCliente(idCliente);
        setHoraEntrada(horaEntrada);
    }

    public long getTempoEspera() {
        if (horaEntrada != null && horaInicioAtendimento != null) {
            return ChronoUnit.MINUTES.between(horaEntrada, horaInicioAtendimento);
        }
        return 0;
    }

    public void iniciarAtendimento(LocalTime horaAtual, int guicheAtendido, TipoCliente tipoAtendimento){
        this.guicheAtendido = guicheAtendido;
        this.horaInicioAtendimento = horaAtual;
        this.tipoAtendimento = tipoAtendimento;
        this.tempoAtendimento = ThreadLocalRandom.current().nextInt(2,31);
    }

    @Override
    public int compareTo(RegistroAtendimento outro) {
        if (ordenarPorCronologia) {
            // Compara pela hora do início do atendimento
            if (this.horaInicioAtendimento == null || outro.horaInicioAtendimento == null) return 0;
            return this.horaInicioAtendimento.compareTo(outro.horaInicioAtendimento);
        } else {
            // Compara pelo tempo de espera
            return Long.compare(this.getTempoEspera(), outro.getTempoEspera());
        }
    }

    public int getCliente() {
        return idCliente;
    }

    public void setCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public LocalTime getHoraEntrada() {
        return horaEntrada;
    }

    public void setHoraEntrada(LocalTime horaEntrada) {
        this.horaEntrada = horaEntrada;
    }

    public int getTempoAtendimento() {
        return tempoAtendimento;
    }

    public void setTempoAtendimento(int tempoAtendimento) {
        this.tempoAtendimento = tempoAtendimento;
    }

    public LocalTime getHoraInicioAtendimento() {
        return horaInicioAtendimento;
    }

    public void setHoraInicioAtendimento(LocalTime horaInicioAtendimento) {
        this.horaInicioAtendimento = horaInicioAtendimento;
    }

    public int getGuicheAtendido() {
        return guicheAtendido;
    }

    public void setGuicheAtendido(int guicheAtendido) {
        this.guicheAtendido = guicheAtendido;
    }

    public TipoCliente getTipoAtendimento() {
        return tipoAtendimento;
    }

    public void setTipoAtendimento(TipoCliente tipoAtendimento) {
        this.tipoAtendimento = tipoAtendimento;
    }
}
