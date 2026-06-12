package org.example.estruturas.pilhas;

import org.example.estruturas.lista.ListaEncadeada;

public class PilhaLista<T> implements Pilha<T> {

    private final ListaEncadeada<T> lista;

    public PilhaLista(){
        lista = new ListaEncadeada<>();
    }

    @Override
    public void push(T valor) {
        lista.inserir(valor);
    }

    @Override
    public T pop() {
        T valor = peek();

        lista.retirar(valor);

        return valor;
    }

    @Override
    public T peek() {
        if(estaVazia()){
            throw  new PilhaVaziaException("A pilha está vazia");
        }
        return lista.getPrimeiro().getInfo();
    }

    @Override
    public boolean estaVazia() {
        return lista.estaVazia();
    }

    @Override
    public void liberar() {
        lista.setPrimeiro(null);
    }

    @Override
    public String toString(){
        return "";
    }
}
