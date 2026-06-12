package org.example.estruturas.lista;

public class NoLista<T> {

    private T info;
    private NoLista<T> prox;

    public void setInfo(T info){
        this.info = info;
    }
    public T getInfo(){
        return this.info;
    }
    public void setProx(NoLista<T> prox){
        this.prox = prox;
    }
    public NoLista<T> getProx(){
        return this.prox;
    }
}
