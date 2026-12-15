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

===============================================================================
PREGUNTAS REALES DE FINAL (UNIDAD 2)
===============================================================================
1) "¿Qué es una clase abstracta y para qué sirve?"
   - Representa un concepto general dentro de una jerarquía de clases que sirve
     como base para sus subclases, pero NO puede instanciarse directamente con
     new. Sirve para agrupar atributos y comportamientos comunes en un solo
     lugar, evitando repetir código. Puede tener métodos concretos y métodos
     abstractos (sin cuerpo, que obligan por contrato a las subclases a
     implementarlos). No es obligatorio que tenga métodos abstractos para ser
     abstract, pero si tiene al menos uno, sí o sí la clase debe serlo.

2) "¿Se puede y es recomendable hacer un constructor en una clase abstracta?"
   - Sí, se puede y es muy recomendable siempre que la clase abstracta tenga
     atributos propios. Aunque nunca hagamos new Vehiculo(...) directamente, ese
     constructor sí se ejecuta cuando se instancia una subclase: la clase hija
     lo invoca en su primera línea mediante super(...) para inicializar los
     atributos heredados sin duplicar lógica.

3) "¿Qué es una interfaz y cuándo conviene usarla en lugar de una clase abstracta?"
   - No es una clase, sino un contrato que define QUÉ debe saber hacer un objeto
     sin especificar CÓMO (sus métodos son implícitamente public y abstract, y
     solo puede declarar constantes public static final).
   - Conviene usarla cuando necesitás dar un comportamiento común a clases sin
     relación de herencia directa ("puede hacer", no "es un"), o cuando una
     clase necesita cumplir múltiples roles (como Java no tiene herencia
     múltiple de clases, las interfaces resuelven esa limitación).

4) "¿Cuántas clases se pueden heredar en Java? Sintaxis herencia + interfaces:"
   - La herencia de clases es simple: una subclase hereda de UNA sola superclase
     directa (normal o abstracta), pero puede implementar TODAS las interfaces
     que necesite, separadas por coma:
     public class MiClase extends SuperClase implements Interfaz1, Interfaz2 {}

5) "¿Toda clase posee un constructor?"
   - Sí. Si no escribís ningún constructor, el compilador genera automáticamente
     un constructor vacío por defecto. En cuanto definís al menos un constructor
     con parámetros, Java deja de proveer el vacío (si lo necesitás, tenés que
     escribirlo a mano).

6) "¿Qué es la sobrecarga de métodos y constructores? ¿Qué pasa si pongo dos
   constructores con parámetros exactamente iguales?"
   - Consiste en definir dos o más métodos o constructores con el mismo nombre
     dentro de una clase, diferenciándolos por cantidad, tipo u orden de
     parámetros (polimorfismo estático, se resuelve en compilación).
   - Si declarás dos constructores con parámetros exactamente iguales, da ERROR
     DE COMPILACIÓN porque el compilador no tiene forma de distinguirlos.

7) "¿Cuáles son las tres formas de trabajar con excepciones en Java?"
   - try-catch (captura y manejo): encierra el código que puede fallar y atrapa
     la excepción en el catch para resolverla.
   - throw (lanzamiento manual): dispara explícitamente una instancia de
     excepción dentro de un método (throw new MiException("...");).
   - throws (propagación): va en la firma del método para avisar que no maneja
     la excepción y se la delega al método llamador.

8) "¿Qué diferencia hay entre Exception y RuntimeException?"
   - Exception (Checked / Comprobadas): situaciones previsibles o recuperables
     (IOException, excepciones propias que heredan de Exception). El compilador
     OBLIGA a capturarlas con try-catch o propagarlas con throws; si no, no
     compila.
   - RuntimeException (Unchecked / No comprobadas): errores de programación o
     lógica en ejecución (NullPointerException, ArithmeticException,
     ArrayIndexOutOfBoundsException). El compilador NO obliga a usar try-catch.
*/