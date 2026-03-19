import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;


public class Rover {

  // ----------------------------- Atributos de instancia
  private String nombrePropio;
  private double potenciaInicial;
  private double potenciaDisponible;
  private int posicionInicialX;
  private int posicionInicialY;
  private int posicionActualX;
  private int posicionActualY;
  private int cantidadRecargasRealizadas;
  private int contadorDeteccionesFuga;
  private List<List<String>> mandatosExitosos;
  private List<List<String>> mandatosFallidos;
  private double costoMovimiento;
  private double costoDeteccion;
  private int recargasMaximas;
  private String codigoRover;

  // ----------------------------- Atributos de clase
  private static int totalRoversCreados = 0;
  private static final ArrayList<Rover> todosLosRovers = new ArrayList<>();

  // ----------------------------- Constructores
  public Rover(String nombrePropioP) {
    this(nombrePropioP, 100.0);
  }

  public Rover(String nombrePropioP, double potencia) {
    this.nombrePropio = nombrePropioP;
    potenciaInicial = potencia;
    potenciaDisponible = potencia;
    posicionInicialX = 0;
    posicionInicialY = 0;
    posicionActualX = posicionInicialX;
    posicionActualY = posicionInicialY;
    cantidadRecargasRealizadas = 0;
    contadorDeteccionesFuga = 0;
    mandatosExitosos = new ArrayList<>();
    mandatosFallidos = new ArrayList<>();
    costoMovimiento = 0.50;
    costoDeteccion = 0.25;
    recargasMaximas = 5;
    codigoRover = "RVR-" + System.currentTimeMillis() % 100000;

    totalRoversCreados++;
    todosLosRovers.add(this);
  }

  // ----------------------------- Métodos públicos
  public void moverIzquierda() {
    if (validarPotenciaActual()) {
      if (!detectarFuga()) {
        posicionActualX -= 1;
        potenciaDisponible -= costoMovimiento;
        registrarMandato("Desplazamiento Izquierda", "Posible");
      } else {
        registrarMandato("Desplazamiento Izquierda", "No posible: fuga detectada");
      }
    } else {
      registrarMandato("Desplazamiento Izquierda", "No posible: potencia insuficiente");
    }
  }

  public void moverDerecha() {
    if (validarPotenciaActual()) {
      if (!detectarFuga()) {
        posicionActualX += 1;
        potenciaDisponible -= costoMovimiento;
        registrarMandato("Desplazamiento Derecha", "Posible");
      } else {
        registrarMandato("Desplazamiento Derecha", "No posible: fuga detectada");
      }
    } else {
      registrarMandato("Desplazamiento Derecha", "No posible: potencia insuficiente");
    }
  }

  public void moverArriba() {
    if (validarPotenciaActual()) {
      if (!detectarFuga()) {
        posicionActualY += 1;
        potenciaDisponible -= costoMovimiento;
        registrarMandato("Desplazamiento Arriba", "Posible");
      } else {
        registrarMandato("Desplazamiento Arriba", "No posible: fuga detectada");
      }
    } else {
      registrarMandato("Desplazamiento Arriba", "No posible: potencia insuficiente");
    }
  }

  public void moverAbajo() {
    if (validarPotenciaActual()) {
      if (!detectarFuga()) {
        posicionActualY -= 1;
        potenciaDisponible -= costoMovimiento;
        registrarMandato("Desplazamiento Abajo", "Posible");
      } else {
        registrarMandato("Desplazamiento Abajo", "No posible: fuga detectada");
      }
    } else {
      registrarMandato("Desplazamiento Abajo", "No posible: potencia insuficiente");
    }
  }

  public String consultarPosicionActual() {
    return "Posición actual (x,y): " + posicionActualX + ", " + posicionActualY;
  }

  public double getPotenciaDisponible() {
    return potenciaDisponible;
  }

  public void recargarUnidadesPotencia(double potencia) {
    if (validarRecarga()) {
      potenciaDisponible += potencia;
      cantidadRecargasRealizadas++;
      registrarMandato("Recarga (" + potencia + ")", "Posible");
    } else {
      registrarMandato("Recarga (" + potencia + ")", "No posible: recargas agotadas");
    }
  }

  public String toString() {
    String msg = "";

    msg += "========== Ficha del Rover ==========\n";
    msg += "Código: " + codigoRover + "\n";
    msg += "Nombre: " + nombrePropio + "\n";
    msg += "Potencia inicial: " + potenciaInicial + "\n";
    msg += "Potencia disponible: " + String.format("%.2f", potenciaDisponible) + "\n";
    msg += "Recargas realizadas/máximas: " + cantidadRecargasRealizadas + "/" + recargasMaximas + "\n";
    msg += "Detecciones de calor realizadas: " + contadorDeteccionesFuga + "\n";
    msg += "Posición inicial: (" + posicionInicialX + "," + posicionInicialY + ")\n";
    msg += "Posición actual: (" + posicionActualX + "," + posicionActualY + ")\n";
    msg += "=====================================\n\n";

    msg += "---- Mandatos EXITOSOS ----\n";
    msg += String.format(" %-4s %-17s %-30s %-20s%n", "N°", "Fecha", "Mandato", "Estado");
    for (int i = 0; i < mandatosExitosos.size(); i++) {
      List<String> m = mandatosExitosos.get(i);
      String tipo = (m.size() > 0) ? m.get(0) : "";
      String estado = (m.size() > 1) ? m.get(1) : "";
      String fecha = (m.size() > 2) ? m.get(2) : "";
      msg += String.format(" %-4d %-17s %-30s %-20s%n", (i + 1), fecha, tipo, estado);
    }
    if (mandatosExitosos.isEmpty()) {
      msg += " (sin registros)\n";
    }

    msg += "\n---- Mandatos FALLIDOS ----\n";
    msg += String.format(" %-4s %-17s %-30s %-20s%n", "N°", "Fecha", "Mandato", "Estado");
    for (int i = 0; i < mandatosFallidos.size(); i++) {
      List<String> m = mandatosFallidos.get(i);
      String tipo = (m.size() > 0) ? m.get(0) : "";
      String estado = (m.size() > 1) ? m.get(1) : "";
      String fecha = (m.size() > 2) ? m.get(2) : "";
      msg += String.format(" %-4d %-17s %-30s %-20s%n", (i + 1), fecha, tipo, estado);
    }
    if (mandatosFallidos.isEmpty()) {
      msg += " (sin registros)\n";
    }

    return msg;
  }

  // ----------------------------- Métodos de clase (estáticos)
  public static int getTotalRoversCreados() {
    return totalRoversCreados;
  }

  public static String getInfoTodosLosRovers() {
    String info = "===== Todos los Rovers creados (" + totalRoversCreados + ") =====\n";
    for (Rover r : todosLosRovers) {
      info += r.toString() + "\n";
    }
    return info;
  }

  // ----------------------------- Métodos privados
  private boolean detectarFuga() {
    contadorDeteccionesFuga++;
    potenciaDisponible -= costoDeteccion;
    Random random = new Random();
    return random.nextDouble() >= 0.5;
  }

  private boolean validarRecarga() {
    return cantidadRecargasRealizadas < recargasMaximas;
  }

  private boolean validarPotenciaActual() {
    double costoMinimo = costoMovimiento + costoDeteccion;
    return potenciaDisponible >= costoMinimo;
  }

  private String determinarFechaHoraActual() {
    Date fecha = new Date(System.currentTimeMillis());
    DateFormat formatoFecha = new SimpleDateFormat("dd/MM/yy HH:mm:ss");
    return formatoFecha.format(fecha);
  }

  private void registrarMandato(String tipoMandato, String estatusMandato) {
    ArrayList<String> mandato = new ArrayList<>();
    mandato.add(tipoMandato);
    mandato.add(estatusMandato);
    mandato.add(determinarFechaHoraActual());
    if ("Posible".compareTo(estatusMandato) == 0) {
      mandatosExitosos.add(mandato);
    } else {
      mandatosFallidos.add(mandato);
    }
  }
}