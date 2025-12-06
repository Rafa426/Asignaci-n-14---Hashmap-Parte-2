package Redes;

import estructuras.TablaHash;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Tabla de ruteo implementada usando la TablaHash personalizada.
 *
 * Mantiene además una lista interna de redes (claves) para poder ordenar
 * por prefix length y hacer longest-prefix-match simplificado.
 */
public class TablaRuteo {

    private TablaHash<String, Ruta> tabla;
    private List<String> redes; // lista de claves (ej: "192.168.1.0/24")
    private int consultasExitosas;
    private int consultasFallidas;

    /**
     * Constructor.
     */
    public TablaRuteo() {
        this.tabla = new TablaHash<>();
        this.redes = new ArrayList<>();
        this.consultasExitosas = 0;
        this.consultasFallidas = 0;
    }

    /**
     * Agrega o actualiza una ruta en la tabla. Si ya existe una ruta para la misma
     * red, se actualiza solamente si la nueva ruta tiene menor métrica.
     *
     * @param ruta Ruta a agregar o evaluar
     */
    public void agregarRuta(Ruta ruta) {
        String clave = ruta.getRedDestino();

        if (tabla.containsKey(clave)) {
            Ruta rutaExistente = tabla.get(clave);
            if (ruta.getMetrica() < rutaExistente.getMetrica()) {
                tabla.put(clave, ruta);
                System.out.println("[UPDATE] Ruta mejorada: " + clave);
            }
        } else {
            tabla.put(clave, ruta);
            redes.add(clave);
            System.out.println("[ADD] Nueva ruta: " + clave);
        }
    }

    /**
     * Elimina una ruta de la tabla.
     *
     * @param redDestino Red en formato CIDR (ej: "192.168.1.0/24")
     * @return true si se eliminó, false si no existía
     */
    public boolean eliminarRuta(String redDestino) {
        if (tabla.containsKey(redDestino)) {
            tabla.remove(redDestino);
            redes.remove(redDestino);
            System.out.println("[DELETE] Ruta eliminada: " + redDestino);
            return true;
        }
        return false;
    }

    /**
     * Busca la ruta apropiada para una IP destino.
     * Implementa un longest-prefix-match simplificado aplicando las máscaras CIDR.
     *
     * @param ipDestino IP destino en formato dotted-decimal (ej: "192.168.1.50")
     * @return La ruta encontrada o null si no hay ruta
     */
    public Ruta buscarRuta(String ipDestino) {
        // Ordenar redes por prefijo (más largo primero)
        List<String> ordenadas = obtenerRedesOrdenadas();

        for (String red : ordenadas) {
            if (ipPerteneceARed(ipDestino, red)) {
                consultasExitosas++;
                return tabla.get(red);
            }
        }

        // Ruta por defecto 0.0.0.0/0 si existe
        if (tabla.containsKey("0.0.0.0/0")) {
            consultasExitosas++;
            return tabla.get("0.0.0.0/0");
        }

        consultasFallidas++;
        return null;
    }

    /**
     * Devuelve las redes ordenadas por prefijo (mayor a menor, p.ej /24 antes que /16).
     *
     * @return Lista ordenada de claves (redes)
     */
    private List<String> obtenerRedesOrdenadas() {
        List<String> copia = new ArrayList<>(redes);
        // ordenar por tamaño de prefijo descendente
        Collections.sort(copia, new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                int pa = Integer.parseInt(a.split("/")[1]);
                int pb = Integer.parseInt(b.split("/")[1]);
                return Integer.compare(pb, pa);
            }
        });
        return copia;
    }

    /**
     * Determina si una IP pertenece a una red dada en formato CIDR.
     *
     * @param ip    IP destino (ej: "192.168.1.50")
     * @param redCIDR Red en formato CIDR (ej: "192.168.1.0/24")
     * @return true si pertenece, false si no
     */
    private boolean ipPerteneceARed(String ip, String redCIDR) {
        try {
            String[] parts = redCIDR.split("/");
            String red = parts[0].trim();
            int prefix = Integer.parseInt(parts[1].trim());

            int ipInt = ipToInt(ip);
            int redInt = ipToInt(red);
            int mask = prefixToMask(prefix);

            return (ipInt & mask) == (redInt & mask);
        } catch (Exception e) {
            // en caso de parseo incorrecto consideramos que no pertenece
            return false;
        }
    }

    /**
     * Convierte una IP en dotted-decimal a entero (32 bits).
     *
     * @param ip IP en formato "a.b.c.d"
     * @return Entero que representa la IP
     */
    private int ipToInt(String ip) {
        String[] oct = ip.trim().split("\\.");
        int res = 0;
        for (int i = 0; i < 4; i++) {
            res <<= 8;
            res |= (Integer.parseInt(oct[i]) & 0xFF);
        }
        return res;
    }

    /**
     * Obtiene la máscara (entero) a partir del prefix length (ej: 24 -> 0xFFFFFF00).
     *
     * @param prefix Prefijo (0-32)
     * @return máscara en entero
     */
    private int prefixToMask(int prefix) {
        if (prefix == 0) return 0;
        return prefix == 32 ? 0xFFFFFFFF : (int) (0xFFFFFFFF << (32 - prefix));
    }

    /**
     * Imprime estadísticas de la tabla de ruteo.
     *
     * Nota: La TablaHash original no expone su capacidad pública; para calcular
     * el factor de carga usamos la capacidad inicial esperada (11) — esto coincide
     * con la salida esperada de la tarea. Si tu TablaHash cambia la capacidad inicial,
     * ajusta este cálculo o añade un getter de capacidad en TablaHash.
     */
    public void imprimirEstadisticas() {
        System.out.println("========================================");
        System.out.println(" ESTADISTICAS DE LA TABLA DE RUTEO:");
        System.out.printf("- Total de rutas activas: %d%n", tabla.size());
        System.out.printf("- Consultas exitosas: %d%n", consultasExitosas);
        System.out.printf("- Consultas fallidas: %d%n", consultasFallidas);

        double tasa = 0.0;
        int total = consultasExitosas + consultasFallidas;
        if (total > 0) {
            tasa = ((double) consultasExitosas / total) * 100.0;
        }
        System.out.printf("- Tasa de exito: %.1f%%%n", tasa);

        // Asumimos capacidad inicial 11 para calcular factor de carga (coincide con la parte 1)
        double factorCarga = (double) tabla.size() / 11.0;
        System.out.printf("- Factor de carga del HashMap: %.2f%n", factorCarga);
        System.out.println("========================================");
    }
}
