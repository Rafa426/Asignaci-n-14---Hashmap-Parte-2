
package Redes;

/**
 * Representa una ruta en la tabla de ruteo.
 *
 * Ejemplo de redDestino: "192.168.1.0/24"
 * mascaraSubred por simplicidad se guarda como string (ej: "255.255.255.0")
 *
 * @author RafaelPacheco
 */
public class Ruta {

    private String redDestino;     // ej: "192.168.1.0/24"
    private String mascaraSubred;  // ej: "255.255.255.0"
    private String nextHop;        // ip del siguiente salto
    private String interfaz;       // interfaz de salida (eth0, eth1)
    private int metrica;           // costo administrativo
    private String protocolo;      // STATIC, OSPF, BGP, CONNECTED, etc.

    /**
     * Construye una ruta.
     *
     * @param redDestino   Red destino en formato CIDR (ej: "192.168.1.0/24")
     * @param mascaraSubred Mascara en notación decimal (ej: "255.255.255.0")
     * @param nextHop      IP del siguiente salto (o "0.0.0.0" si directly connected)
     * @param interfaz     Interfaz de salida (ej: "eth0")
     * @param metrica      Métrica / costo de la ruta
     * @param protocolo    Protocolo que aprendió la ruta (ej: "STATIC", "OSPF")
     */
    public Ruta(String redDestino, String mascaraSubred,
                String nextHop, String interfaz, int metrica, String protocolo) {
        this.redDestino = redDestino;
        this.mascaraSubred = mascaraSubred;
        this.nextHop = nextHop;
        this.interfaz = interfaz;
        this.metrica = metrica;
        this.protocolo = protocolo;
    }

    public String getRedDestino() {
        return redDestino;
    }

    public String getMascaraSubred() {
        return mascaraSubred;
    }

    public String getNextHop() {
        return nextHop;
    }

    public String getInterfaz() {
        return interfaz;
    }

    public int getMetrica() {
        return metrica;
    }

    public String getProtocolo() {
        return protocolo;
    }

    @Override
    public String toString() {
        return redDestino + " via " + nextHop + " dev " + interfaz + " proto " + protocolo + " metric " + metrica;
    }
}
