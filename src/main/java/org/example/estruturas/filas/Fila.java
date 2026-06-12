package org.example.estruturas.filas;

public interface Fila<T> {

    void inserir(T valor);

    boolean estaVazia();

    T peek();

    T retirar();

    void liberar();
}
