package application.Modelo;

import java.util.List;

/** Edificios (naves) donde se ubican los espacios. */
public final class Edificios {
    private Edificios() { }

    public static final String CIVIL = "Nave de Ing. Civil";
    public static final String INDUSTRIAL = "Nave de Industrial";
    public static final List<String> TODOS = List.of(CIVIL, INDUSTRIAL);
}
