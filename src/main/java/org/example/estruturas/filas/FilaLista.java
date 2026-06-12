package org.example.estruturas.filas;

import org.example.estruturas.lista.ListaEncadeada;

public class FilaLista<T> implements Fila<T> {

    private ListaEncadeada<T> lista;

    public FilaLista(){
        lista = new ListaEncadeada<>();
    }

    @Override
    public void inserir(T valor) {
        lista.inserirNoFinal(valor);
    }

    @Override
    public boolean estaVazia() {
        return lista.getPrimeiro() == null;
    }

    @Override
    public T peek() {
        if(estaVazia()){
            throw  new FilaVaziaException("A fila está vazia");
        }
        return lista.getPrimeiro().getInfo();
    }

    @Override
    public T retirar() {

        T valor = lista.getPrimeiro().getInfo();

        lista.retirar(valor);

        return valor;
    }

    @Override
    public void liberar() {
        lista.setPrimeiro(null);
    }

    @Override
    public String toString(){
        return lista.toString();
    }

    public ListaEncadeada<T> getLista() {
        return lista;
    }

    public void setLista(ListaEncadeada<T> lista) {
        this.lista = lista;
    }
}

