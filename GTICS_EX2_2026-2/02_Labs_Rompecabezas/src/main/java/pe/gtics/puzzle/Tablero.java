package pe.gtics.puzzle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

final class Tablero {
    private Tablero() {}

    static int[] mezclar(int lado) {
        int[] celdas = new int[lado * lado];
        for (int i = 0; i < celdas.length - 1; i++) {
            celdas[i] = i + 1;
        }
        int blanco = celdas.length - 1;
        int anterior = -1;
        // Salimos del estado resuelto aplicando únicamente movimientos legales.
        for (int i = 0; i < lado * lado * 2; i++) {
            List<Integer> opciones = vecinos(blanco, lado);
            opciones.remove(Integer.valueOf(anterior));
            int destino = opciones.get(ThreadLocalRandom.current().nextInt(opciones.size()));
            mover(celdas, destino, blanco);
            anterior = blanco;
            blanco = destino;
        }
        if (resuelto(celdas)) {
            mover(celdas, vecinos(blanco, lado).get(0), blanco);
        }
        return celdas;
    }

    static boolean adyacentes(int a, int b, int lado) {
        int filas = Math.abs(a / lado - b / lado);
        int columnas = Math.abs(a % lado - b % lado);
        return filas + columnas == 1;
    }

    private static List<Integer> vecinos(int i, int lado) {
        List<Integer> vecinos = new ArrayList<>(4);
        if (i / lado > 0) vecinos.add(i - lado);
        if (i / lado < lado - 1) vecinos.add(i + lado);
        if (i % lado > 0) vecinos.add(i - 1);
        if (i % lado < lado - 1) vecinos.add(i + 1);
        return vecinos;
    }

    static void mover(int[] celdas, int origen, int blanco) {
        celdas[blanco] = celdas[origen];
        celdas[origen] = 0;
    }

    static int blanco(int[] celdas) {
        for (int i = 0; i < celdas.length; i++) {
            if (celdas[i] == 0) return i;
        }
        throw new IllegalStateException("El tablero debe contener un espacio vacío");
    }

    static boolean resuelto(int[] celdas) {
        for (int i = 0; i < celdas.length - 1; i++) {
            if (celdas[i] != i + 1) return false;
        }
        return celdas[celdas.length - 1] == 0;
    }

    static String codificar(int[] celdas) {
        return Arrays.stream(celdas).mapToObj(Integer::toString).collect(Collectors.joining(","));
    }

    static int[] leer(String tablero) {
        return Arrays.stream(tablero.split(",")).mapToInt(Integer::parseInt).toArray();
    }
}
