// =========================================================================
// UNIDAD 2 (VERSIÓN PIZARRÓN):
// Clases Abstractas (con constructor, concreto y abstracto), Interfaces
// (múltiples), Herencia simple, super() y this(), Object/toString(),
// Polimorfismo con interfaz, Excepciones Checked (throw, throws, try-catch-finally).
// =========================================================================

// 1. EXCEPCIÓN PROPIA CHECKED (Comprobada):
// Hereda de 'Exception' (NO de RuntimeException), por lo que el compilador
// OBLIGA a capturarla con try-catch o propagarla con throws.
class SinCombustibleException extends Exception {
    public SinCombustibleException(String mensaje) {
        super(mensaje); // Guarda el mensaje en la superclase Exception/Throwable
    }
}

// 2. INTERFACES (Contratos: definen QUÉ hacer, no CÓMO):
// - Todos sus métodos son implícitamente 'public abstract'.
// - Todos sus atributos son implícitamente 'public static final' (constantes).
// - NO tienen constructores ni atributos de instancia.
interface Encendible {
    int MINIMO_NAFTA = 1; // Implícitamente public static final

    void encender() throws SinCombustibleException;
}

interface Revisable {
    boolean estaEnCondiciones();
}

// 3. CLASE ABSTRACTA ("es un" - plantilla base de la jerarquía):
// - NO se puede instanciar con 'new Vehiculo(...)'.
// - SÍ conviene que tenga constructor cuando tiene atributos propios, para
//   que las subclases los inicialicen con super(...).
// - Combina atributos, métodos concretos (heredados) y métodos abstractos.
abstract class Vehiculo {
    // 'protected': visible en el mismo paquete y en todas las subclases.
    protected String marca;

    // Al definir un constructor con parámetros, se PIERDE el constructor vacío por defecto.
    public Vehiculo(String marca) {
        this.marca = marca; // 'this' desambigua el atributo del parámetro
    }

    // Método concreto: las subclases lo heredan listo para usar.
    public String getMarca() {
        return this.marca;
    }

    // Método abstracto: obliga a toda subclase concreta a implementarlo.
    public abstract String tipoCombustible();
}

// 4. SINTAXIS CLAVE DE FINAL:
// Herencia SIMPLE de clases (solo 1 'extends') + MÚLTIPLES interfaces ('implements' con coma).
class Auto extends Vehiculo implements Encendible, Revisable {
    private int nafta;

    public Auto(String marca, int nafta) {
        super(marca); // OBLIGATORIO en la 1ª línea porque Vehiculo no tiene constructor vacío.
        this.nafta = nafta;
    }

    // Sobrecarga de constructor (polimorfismo estático) usando this(...):
    public Auto(String marca) {
        this(marca, 0); // Llama al otro constructor de Auto (siempre en la 1ª línea)
    }

    @Override
    public String tipoCombustible() {
        return "Nafta";
    }

    // 'throws' (con S) en la firma: avisa que este método NO maneja el error, lo PROPAGA.
    @Override
    public void encender() throws SinCombustibleException {
        if (this.nafta < MINIMO_NAFTA) {
            // 'throw' (sin S): LANZA manualmente el objeto excepción y corta el método.
            throw new SinCombustibleException("Tanque vacío en el auto " + this.marca);
        }
        System.out.println("Motor de " + this.marca + " encendido.");
    }

    @Override
    public boolean estaEnCondiciones() {
        return this.nafta >= MINIMO_NAFTA;
    }

    // Redefinición de método heredado implícitamente de la clase raíz 'Object'
    @Override
    public String toString() {
        return "Auto [marca=" + marca + ", nafta=" + nafta + "]";
    }
}

// En compiladores online del navegador, renombrá 'MainUnidad2' a 'Main' (o sacale 'public').
public class MainUnidad2 {
    public static void main(String[] args) {
        Auto miAuto = new Auto("Toyota"); // Usa constructor sobrecargado -> nafta = 0
        System.out.println(miAuto); // Llama automáticamente a toString()
        System.out.println("¿En condiciones?: " + miAuto.estaEnCondiciones()); // false

        // Variable polimórfica con INTERFAZ (Tipo estático: Encendible | Dinámico: Auto)
        Encendible e = miAuto;

        // 'try-catch-finally': CAPTURA y maneja la excepción propagada por encender()
        try {
            e.encender(); // Enlace dinámico -> ejecuta Auto.encender()
            System.out.println("Esta línea NO se ejecuta si saltó la excepción.");
        } catch (SinCombustibleException ex) {
            // getMessage() es heredado de Throwable
            System.out.println("Error capturado: " + ex.getMessage());
        } finally {
            // Se ejecuta SIEMPRE, haya saltado excepción o no (ideal para liberar recursos)
            System.out.println("Fin del intento de arranque.");
        }
    }
}

/*
 * =========================================================================
 * GUÍA RÁPIDA Y PREGUNTAS TRAMPA DE TRIBUNAL (UNIDAD 2)
 * =========================================================================
 *
 * ORDEN PARA ESCRIBIR EN EL PIZARRÓN SIN TRABARTE:
 *   1) SinCombustibleException (3 líneas: Checked porque hereda de Exception).
 *   2) Interfaces Encendible y Revisable (contratos + constante implícita).
 *   3) Clase abstracta Vehiculo (atributo protected + constructor + concreto + abstracto).
 *   4) Clase Auto (extends + implements múltiple + super() + this() + throw/throws + toString).
 *   5) Main (polimorfismo con Encendible + try-catch-finally).
 *
 * PREGUNTAS TRAMPA QUE TE PUEDEN HACER SOBRE ESTE CÓDIGO:
 *
 * 1) ¿Qué pasa si borro super(marca); del constructor de Auto?
 *    Error de compilación. Como Vehiculo ya definió un constructor con parámetros,
 *    Java dejó de generarle el constructor vacío por defecto; Auto está obligado
 *    a llamar explícitamente a super(marca) en su primera línea.
 *
 * 2) ¿Puedo poner super(marca); y this(marca, 0); en el mismo constructor?
 *    NO, error de compilación. Ambos exigen estar en la PRIMERA línea del
 *    constructor, así que son mutuamente excluyentes. (En Auto(String marca),
 *    this(marca, 0) delega en el otro constructor, que es quien llama a super(marca)).
 *
 * 3) ¿Es obligatorio que una clase abstracta tenga métodos abstractos?
 *    NO. Una clase puede declararse abstract sin tener ningún método abstracto
 *    (solo para impedir que se haga new). Pero al revés SÍ es obligatorio: si
 *    tiene al menos un método abstract, la clase SÍ o SÍ debe ser abstract.
 *
 * 4) ¿Qué cambia si SinCombustibleException hereda de RuntimeException en lugar de Exception?
 *    Pasa a ser Unchecked (no comprobada): el código compila aunque borres el
 *    'throws' de la firma y aunque borres el 'try-catch' del main (pero si explota
 *    en ejecución, el programa se corta).
 *
 * 5) ¿Por qué encender() en Auto tiene que ser 'public' si en Encendible no puse 'public'?
 *    Porque en una interfaz todos los métodos son implícitamente 'public abstract',
 *    y al sobreescribir un método en Java NUNCA se puede reducir su visibilidad
 *    (si le ponés private, protected o sin modificador, no compila).
 *
 * 6) ¿De qué clase hereda Vehiculo si no tiene 'extends'?
 *    Hereda implícitamente de java.lang.Object, la clase raíz de toda la jerarquía
 *    en Java (por eso Auto puede sobreescribir toString()). Métodos 'final' de
 *    Object como getClass(), wait() o notify() NO se pueden sobreescribir.
 *
 * 7) ¿Por qué Vehiculo es clase abstracta y Encendible es interfaz?
 *    Porque Auto ES UN Vehiculo (comparten jerarquía y estado 'marca'), mientras
 *    que Encendible es un contrato ("puede encenderse") que podrían implementar
 *    clases sin relación de herencia, como GeneradorElectrico o Lancha.
 *
 * 8) ¿Qué pasa con el bloque 'finally' si NO salta ninguna excepción?
 *    Se ejecuta igual. El bloque 'finally' corre SIEMPRE (haya error o no),
 *    por eso se usa para cerrar archivos, conexiones o liberar recursos.
 *
 * 9) ¿Puedo llamar a e.estaEnCondiciones() o e.getMarca() en el main?
 *    NO, error de compilación. Aunque en memoria 'e' apunta a un Auto, su tipo
 *    estático es Encendible, y la interfaz Encendible solo declara encender().
 */
