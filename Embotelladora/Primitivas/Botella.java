package Embotelladora.Primitivas;

public class Botella {
    private static int nextId = 1;
    private final int id;
    private final Sabor sabor;

    public Botella(Sabor sabor) {
        this.id = nextId++;
        this.sabor = sabor;
    }

    public Sabor getSabor() {
        return sabor;
    }

    @Override
    public String toString() {
        return "Botella-" + id + " (" + sabor + ")";
    }
}