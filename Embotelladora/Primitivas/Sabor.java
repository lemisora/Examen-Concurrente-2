package Embotelladora.Primitivas;

import java.util.Random;

public enum Sabor {
    COLA, NARANJA, LIMON, UVA;

    private static final Random RND = new Random();

    public static Sabor getSaborAleatorio() {
        return values()[RND.nextInt(values().length)];
    }
}