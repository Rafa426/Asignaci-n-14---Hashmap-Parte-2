package Redes;

/**
 * Punto de entrada para ejecutar el simulador.
 */
public class Main {
    public static void main(String[] args) {
        SimuladorRouter sim = new SimuladorRouter();
        sim.procesarPaquetes();
    }
}