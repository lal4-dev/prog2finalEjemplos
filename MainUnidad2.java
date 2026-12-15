class SinNaftaException extends Exception {
  SinNaftaException(String msg) {
    super(msg);
  }
}

interface Encendible {
  void encender() throws SinNaftaException;
}

interface Revisable {
  boolean ok();
}

abstract class Vehiculo {
  protected String marca;

  Vehiculo(String marca) {
    this.marca = marca;
  }
}

class Auto extends Vehiculo implements Encendible, Revisable {
  private int nafta;

  Auto(String m, int n) {
    super(m);
    this.nafta = n;
  }

  @Override
  public void encender() throws SinNaftaException {
    if (nafta <= 0)
      throw new SinNaftaException("Sin nafta en " + marca);
  }

  @Override
  public boolean ok() {
    return nafta > 0;
  }
}

public class MainUnidad2 {
  public static void main(String[] args) {
    Encendible e = new Auto("Toyota", 0);
    try {
      e.encender();
    } catch (SinNaftaException ex) {
      System.out.println(ex.getMessage());
    }
  }
}

/*
===============================================================================
UNIDAD 2 — EXPLICACIÓN PASO A PASO Y TEORÍA CONECTADA
===============================================================================

1) class SinNaftaException extends Exception
   - EXCEPCIÓN PROPIA CHECKED (Comprobada): al heredar de Exception (y NO de
     RuntimeException), el compilador OBLIGA a capturarla con try-catch o
     propagarla con throws.
   - super(msg) guarda el mensaje en Exception/Throwable para recuperarlo luego
     con ex.getMessage().
   - Jerarquía: Throwable -> Error (graves/JVM, no se capturan) y Exception
     (Checked) -> RuntimeException (Unchecked, errores de lógica como NPE).

2) interface Encendible / interface Revisable
   - Una interfaz NO es una clase: es un CONTRATO ("puede / sabe hacer").
   - Todos sus métodos son implícitamente 'public abstract'.
   - No tiene constructores ni atributos de instancia; si define atributos, son
     implícitamente constantes 'public static final'.
   - encender() declara 'throws SinNaftaException' en la interfaz porque toda
     clase que la implemente y lance esa Checked debe respetar la firma.

3) abstract class Vehiculo
   - Modela jerarquía ("es un") con estado compartido (protected String marca).
   - 'protected': visible en el mismo paquete y en subclases (aunque estén en
     otro paquete), por eso Auto accede directo a 'marca'.
   - NO tiene ningún método abstracto: esto demuestra que una clase puede ser
     abstracta SIN tener métodos abstractos (solo para evitar 'new Vehiculo()').
     Al revés sí es obligatorio: si tiene 1 método abstract, la clase DEBE serlo.
   - CONSTRUCTOR EN CLASE ABSTRACTA: Sí se puede y conviene cuando tiene
     atributos propios, para que las subclases los inicialicen con super().
   - Al definir Vehiculo(String marca), se PIERDE el constructor vacío por defecto.

4) class Auto extends Vehiculo implements Encendible, Revisable
   - SINTAXIS EXACTA DE FINAL: herencia SIMPLE de clases (solo 1 extends) +
     MÚLTIPLES interfaces (implements separadas por coma).
   - super(m): OBLIGATORIO en la 1ª línea porque Vehiculo no tiene constructor
     vacío.
   - LAS 3 FORMAS DE TRABAJAR CON EXCEPCIONES:
     1. throws (en la firma): PROPAGA la excepción al método llamador.
     2. throw new ... (dentro del if): LANZA manualmente el objeto excepción.
     3. try-catch (en el main): CAPTURA y maneja el fallo.
   - @Override public void encender(): lleva 'public' obligatorio porque en la
     interfaz era 'public abstract' y nunca se puede reducir la visibilidad.

5) En el main
   - Encendible e = new Auto("Toyota", 0);
     * Polimorfismo usando una INTERFAZ (Tipo estático: Encendible | Dinámico: Auto).
   - try { e.encender(); } catch (...) { ... }
     * Por enlace dinámico corre Auto.encender(), como nafta <= 0 dispara
       SinNaftaException, salta al catch e imprime "Sin nafta en Toyota".

6) EXTRAS DE UNIDAD 2 PARA DECIR DE PALABRA (si preguntan Colecciones / SOLID)
   - Comparable vs. Comparator: Comparable (compareTo) va DENTRO de la clase
     para el orden natural; Comparator (compare) va en clases EXTERNAS para
     órdenes alternativos.
   - Iterator: para borrar mientras recorrés una colección, la única forma
     segura es it.remove() (llamando a it.next() una sola vez por vuelta).
   - Map NO hereda de Collection (son pares clave -> valor, claves únicas).
   - SOLID (DIP): depender de interfaces (como 'Encendible e') en vez de clases
     concretas baja el acoplamiento y permite cambiar implementaciones sin
     tocar el código que las usa.

===============================================================================
PREGUNTAS TRAMPA DE TRIBUNAL (UNIDAD 2)
===============================================================================
- ¿Qué pasa si borro super(m); del constructor de Auto?
  Error de compilación, porque Vehiculo perdió su constructor vacío al definir
  Vehiculo(String marca).

- ¿Qué cambia si SinNaftaException hereda de RuntimeException?
  Pasa a ser UNCHECKED (no comprobada): compila aunque saques el 'throws' y el
  'try-catch', pero si ocurre en ejecución aborta el programa.

- ¿Puedo llamar a e.ok() en el main?
  NO, error de compilación. Aunque en RAM 'e' es un Auto, su tipo estático es
  Encendible y esa interfaz solo conoce encender().

- ¿De qué clase hereda Vehiculo si no tiene extends?
  Implícitamente de java.lang.Object (raíz de todas las clases en Java). Se
  pueden sobreescribir toString(), equals() y hashCode(), pero NO los métodos
  final de Object (getClass, wait, notify, notifyAll).

- ¿Qué pasa si tengo dos constructores con parámetros exactamente iguales?
  Error de compilación: el compilador no puede distinguir cuál invocar.
*/