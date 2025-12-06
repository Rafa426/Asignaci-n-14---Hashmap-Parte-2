package Redes;

/**
 * Simulador de router que inicializa rutas y procesa paquetes
 * mostrando el comportamiento de forwarding o drop.
 */
public class SimuladorRouter {

    private TablaRuteo tablaRuteo;

    public SimuladorRouter() {
        this.tablaRuteo = new TablaRuteo();
        inicializarRutas();
    }

    /**
     * Inicializa la tabla con rutas típicas.
     */
    private void inicializarRutas() {
        // Ruta por defecto (default gateway)
        tablaRuteo.agregarRuta(new Ruta(
                "0.0.0.0/0", "0.0.0.0",
                "200.100.50.1", "eth0", 10, "STATIC"
        ));

        // Red local directamente conectada
        tablaRuteo.agregarRuta(new Ruta(
                "192.168.1.0/24", "255.255.255.0",
                "0.0.0.0", "eth1", 0, "CONNECTED"
        ));

        // Red remota aprendida por OSPF
        tablaRuteo.agregarRuta(new Ruta(
                "10.0.0.0/8", "255.0.0.0",
                "192.168.1.254", "eth1", 20, "OSPF"
        ));

        // Red DMZ
        tablaRuteo.agregarRuta(new Ruta(
                "172.16.0.0/16", "255.255.0.0",
                "192.168.1.253", "eth2", 5, "STATIC"
        ));
    }

    /**
     * Procesa una lista de paquetes (IPs destino) y muestra la acción tomada.
     */
    public void procesarPaquetes() {
        String[] paquetesEntrantes = {
                "192.168.1.50", // Red local
                "10.5.3.2",     // Red OSPF
                "172.16.10.5",  // DMZ
                "8.8.8.8",      // Internet (default gateway)
                "192.168.2.1",  // No hay ruta específica -> debe usar default
                "10.0.0.1"      // Red OSPF
        };

        System.out.println("========================================");
        System.out.println(" SIMULADOR DE ROUTER - FORWARDING");
        System.out.println("========================================\n");

        for (String ipDestino : paquetesEntrantes) {
            Ruta ruta = tablaRuteo.buscarRuta(ipDestino);

            if (ruta != null) {
                System.out.printf("Paquete-> %s%n", ipDestino);
                System.out.printf(" Ruta encontrada: %s%n", ruta.getRedDestino());
                System.out.printf(" Next Hop: %s%n", ruta.getNextHop());
                System.out.printf(" Interfaz salida: %s%n", ruta.getInterfaz());
                System.out.printf(" Protocolo: %s (metrica: %d)%n",
                        ruta.getProtocolo(), ruta.getMetrica());
                System.out.printf(" ACCION: FORWARD%n%n");
            } else {
                System.out.printf("Paquete-> %s%n", ipDestino);
                System.out.printf(" ACCION: DROP (No route to host)%n%n");
            }
        }

        tablaRuteo.imprimirEstadisticas();
    }
}
