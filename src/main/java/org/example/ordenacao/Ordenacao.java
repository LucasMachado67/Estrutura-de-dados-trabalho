package org.example.ordenacao;

public abstract class Ordenacao<T extends Comparable<T>> {

    private T[] info;

    public T[] getInfo() {
        return info;
    }

    public void setInfo(T[] info) {
        this.info = info;
    }

    public void trocar(int a, int b) {
        if (info != null && a >= 0 && a < info.length && b >= 0 && b < info.length) {
            T temp = info[a];
            info[a] = info[b];
            info[b] = temp;
        }
    }

    public abstract void ordenar();
}
