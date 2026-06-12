package org.example.estruturas.lista;

public class ListaEncadeada<T> {

    private NoLista<T> primeiro;
    private NoLista<T> ultimo;

    public ListaEncadeada(){
        primeiro = null;
        ultimo = null;
    }

    public void inserir(T valor){
        NoLista<T> novoNo = new NoLista<>();
        novoNo.setInfo(valor);
        if(this.getPrimeiro() == null){
            this.setPrimeiro(novoNo);
        }else{
            novoNo.setProx(this.primeiro);
            this.setPrimeiro(novoNo);
        }
    }

    public boolean estaVazia(){
        if(this.getPrimeiro() == null){
            return true;
        }else{
            return false;
        }
    }

    public NoLista<T> buscar(T valor){
        NoLista<T> p = getPrimeiro();
        while(p != null){
            if(p.getInfo() == valor){
                return p;
            }
            p = p.getProx();
        }
        return null;
    }

    public void retirar(T valor){
        NoLista<T> p = getPrimeiro();
        if(valor == p.getInfo()){
            this.setPrimeiro(p.getProx());
        }else{
            NoLista<T> anterior = p;
            while(p != null){
                if(p.getInfo() == valor){
                    anterior.setProx(p.getProx());
                    break;
                }
                p = p.getProx();
            }
        }
    }

    public int obterComprimento(){
        int contador = 0;
        boolean chegouFinal = false;
        if(this.getPrimeiro() == null){
            return contador;
        }
        NoLista<T> i = getPrimeiro();
        while(!chegouFinal){
            contador++;
            if(i.getProx() != null){
                i = i.getProx();
            }else{
                chegouFinal = true;
            }
        }
        return contador;
    }

    public NoLista<T> obterNo(int valor){
        int contador = 0;
        boolean chegouFinal = false;
        int tamanho = obterComprimento();
        System.out.println("O tamanho: " + tamanho);
        if(this.getPrimeiro() == null){
            throw new IndexOutOfBoundsException("Primeiro está null");
        }else if(tamanho < valor){
            throw new IndexOutOfBoundsException("Elemento maior que o tamanho da lista");
        }
        NoLista<T> i = getPrimeiro();
        while(contador != valor){
            contador++;
            i = i.getProx();
        }
        return i;
    }

    public void inserirNoFinal(T valor){
        NoLista<T> novo = new NoLista<>();
        novo.setInfo(valor);
        novo.setProx(null);
        if(estaVazia()){
            primeiro = novo;
        }else{
            this.ultimo.setProx(novo);
        }

        ultimo = novo;
    }

    public void setPrimeiro(NoLista<T> primeiro) {
        this.primeiro = primeiro;
    }
    public NoLista<T> getPrimeiro(){
        return this.primeiro;
    }

    public String toString(){
        StringBuilder sb = new StringBuilder();
        NoLista<T> p = getPrimeiro();
        while(p != null){
            sb.append(p.getInfo());
            if(p.getProx() != null){
                sb.append(", ");
            }
            p = p.getProx();
        }
        return sb.toString();

    }
}
