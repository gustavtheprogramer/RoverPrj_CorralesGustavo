import java.util.ArrayList;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;
 
public class Rover {
 
    // ========== ATRIBUTOS DE INSTANCIA ==========
    private double potenciaInicial;
    private String nombre;
    private int posicionX = 0;
    private int posicionY = 0;
    private double potenciaDisponible;
    private String codigo = "RV-";
    private int cantidadDetecciones = 0;
    private int cantidadRecargas = 0;
    private ArrayList<ArrayList<String>> mandatosExitosos = new ArrayList<>();
    private ArrayList<ArrayList<String>> mandatosFallidos = new ArrayList<>();
 
    // ========== ATRIBUTOS DE CLASE (static) ==========
    private static final double CONSUMO_POTENCIA = 0.5;   // costo de moverse
    private static final double CONSUMO_FUGA = 0.25;      // costo de detectar fuga
    private static final int MAXIMO_RECARGAS = 5;         // maximo de recargas permitidas
    private static int cantidadRovers = 0;                // cuantos Rovers han sido creados
    private static ArrayList<Rover> listaRovers = new ArrayList<>(); // lista de todos los Rovers
 
 
    // ========== CONSTRUCTORES ==========
 
    // Constructor con solo nombre, potencia por defecto 100
    public Rover(String pNombre) {
        this(pNombre, 100);
    }
 
    // Constructor con nombre y potencia inicial
    public Rover(String pNombre, double pPotenciaInicial) {
        this.nombre = pNombre;
        potenciaInicial = pPotenciaInicial;      // potencia con la que nace el Rover
        potenciaDisponible = pPotenciaInicial;   // potencia disponible arranca igual
        cantidadRovers++;                        // se incrementa cada vez que se crea un Rover
        codigo = "RV-" + cantidadRovers;         // codigo unico por Rover: RV-1, RV-2, etc.
        listaRovers.add(this);                   // se agrega este Rover a la lista global
    }
 
 
    // ========== METODOS PRIVADOS (auxiliares) ==========
 
    // Detecta si hay fuga de calor (genera numero aleatorio, si >= 0.5 hay fuga)
    private boolean detectarFuga() {
        cantidadDetecciones++;                   // cuenta cada vez que se intenta detectar
        potenciaDisponible -= CONSUMO_FUGA;      // detectar fuga consume potencia
        Random random = new Random();
        return random.nextDouble() >= 0.5;       // true = hay fuga, false = no hay fuga
    }
 
    // Verifica si hay potencia suficiente para moverse (movimiento + deteccion)
    public boolean verificarPotencia() {
        double costoMinimo = CONSUMO_POTENCIA + CONSUMO_FUGA; // costo total de un movimiento
        return potenciaDisponible >= costoMinimo;
    }
 
    // Registra un mandato (exitoso o fallido) con fecha, tipo y estatus
    private void registrarMandato(String pTipoMandato, String pEstatusMandato) {
        ArrayList<String> mandato = new ArrayList<>();
        mandato.add(obtenerFechaHora());         // fecha y hora del mandato
        mandato.add(pTipoMandato);               // tipo: "Mover Adelante", "Recarga", etc.
        mandato.add(pEstatusMandato);            // estatus: "Exitoso" o "No posible"
 
        if (pEstatusMandato.equals("Exitoso")) {
            mandatosExitosos.add(mandato);
        } else {
            mandatosFallidos.add(mandato);
        }
    }
 
    // Obtiene la fecha y hora actual del sistema
    private String obtenerFechaHora() {
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        return formato.format(new Date());
    }
 
 
    // ========== METODOS DE MOVIMIENTO ==========
 
    public void moverAdelante() {
        if (verificarPotencia()) {
            if (!detectarFuga()) {
                posicionY++;
                potenciaDisponible -= CONSUMO_POTENCIA;
                registrarMandato("Mover Adelante", "Exitoso");
            } else {
                registrarMandato("Mover Adelante", "No posible: fuga detectada");
            }
        } else {
            registrarMandato("Mover Adelante", "No posible: potencia insuficiente");
        }
    }
 
    public void moverAtras() {
        if (verificarPotencia()) {
            if (!detectarFuga()) {
                posicionY--;
                potenciaDisponible -= CONSUMO_POTENCIA;
                registrarMandato("Mover Atras", "Exitoso");
            } else {
                registrarMandato("Mover Atras", "No posible: fuga detectada");
            }
        } else {
            registrarMandato("Mover Atras", "No posible: potencia insuficiente");
        }
    }
 
    public void moverDerecha() {
        if (verificarPotencia()) {
            if (!detectarFuga()) {
                posicionX++;
                potenciaDisponible -= CONSUMO_POTENCIA;
                registrarMandato("Mover Derecha", "Exitoso");
            } else {
                registrarMandato("Mover Derecha", "No posible: fuga detectada");
            }
        } else {
            registrarMandato("Mover Derecha", "No posible: potencia insuficiente");
        }
    }
 
    public void moverIzquierda() {
        if (verificarPotencia()) {
            if (!detectarFuga()) {
                posicionX--;
                potenciaDisponible -= CONSUMO_POTENCIA;
                registrarMandato("Mover Izquierda", "Exitoso");
            } else {
                registrarMandato("Mover Izquierda", "No posible: fuga detectada");
            }
        } else {
            registrarMandato("Mover Izquierda", "No posible: potencia insuficiente");
        }
    }
 
 
    // ========== METODO DE RECARGA ==========
 
    public void recargaRovers(double pUnidades) {
        if (cantidadRecargas < MAXIMO_RECARGAS) {
            potenciaDisponible += pUnidades;
            cantidadRecargas++;
            registrarMandato("Recarga (" + pUnidades + " unidades)", "Exitoso");
        } else {
            registrarMandato("Recarga (" + pUnidades + " unidades)", "No posible: recargas agotadas");
        }
    }
 
 
    // ========== GETTERS ==========
 
    public int getPosicionX() {
        return posicionX;
    }
 
    public int getPosicionY() {
        return posicionY;
    }
 
    public double getPotenciaDisponible() {
        return potenciaDisponible;
    }
 
    public static int getCantidadRovers() {
        return cantidadRovers;
    }
 
    public static ArrayList<Rover> getListaRovers() {
        return listaRovers;
    }
 
 
    // ========== GETESTADO ==========
 
    // Devuelve toda la informacion del Rover en un String
    public String getEstado() {
        String estado = "";
        estado += "========== Estado del Rover ==========\n";
        estado += "Codigo:               " + codigo + "\n";
        estado += "Nombre:               " + nombre + "\n";
        estado += "Potencia inicial:     " + potenciaInicial + "\n";
        estado += "Potencia disponible:  " + potenciaDisponible + "\n";
        estado += "Recargas realizadas:  " + cantidadRecargas + "/" + MAXIMO_RECARGAS + "\n";
        estado += "Detecciones de fuga:  " + cantidadDetecciones + "\n";
        estado += "Posicion inicial:     (0, 0)\n";
        estado += "Posicion actual:      (" + posicionX + ", " + posicionY + ")\n";
 
        estado += "\n--- Mandatos Exitosos (" + mandatosExitosos.size() + ") ---\n";
        for (int i = 0; i < mandatosExitosos.size(); i++) {
            ArrayList<String> m = mandatosExitosos.get(i);
            estado += (i + 1) + ". [" + m.get(0) + "] " + m.get(1) + " - " + m.get(2) + "\n";
        }
        if (mandatosExitosos.isEmpty()) {
            estado += "(sin registros)\n";
        }
 
        estado += "\n--- Mandatos Fallidos (" + mandatosFallidos.size() + ") ---\n";
        for (int i = 0; i < mandatosFallidos.size(); i++) {
            ArrayList<String> m = mandatosFallidos.get(i);
            estado += (i + 1) + ". [" + m.get(0) + "] " + m.get(1) + " - " + m.get(2) + "\n";
        }
        if (mandatosFallidos.isEmpty()) {
            estado += "(sin registros)\n";
        }
 
        estado += "======================================\n";
        return estado;
    }
}