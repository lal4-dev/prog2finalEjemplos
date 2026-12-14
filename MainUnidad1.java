// =========================================================================
// UNIDAD 1 (VERSIÓN PIZARRÓN):
// Abstracción, Encapsulación, Ocultamiento, Clase/Objeto (Estado,
// Comportamiento, Identidad), Herencia, Polimorfismo Estático y Dinámico, UML.
// =========================================================================

// 1. ABSTRACCIÓN (molde general: solo lo esencial de cualquier figura)
abstract class Figura {
    public abstract double calcularArea();
}

// 2. HERENCIA ("es un": Circulo ES UNA Figura)
class Circulo extends Figura {
    // ENCAPSULACIÓN (dato + métodos juntos) + OCULTAMIENTO (private)
    private double radio;

    public Circulo(double radio) {
        // Protege invariante: no permite radios negativos ni cero
        this.radio = (radio > 0) ? radio : 1.0;
    }

    // Interfaz pública controlada: valida antes de modificar el estado
    public void setRadio(double nuevoRadio) {
        if (nuevoRadio > 0) {
            this.radio = nuevoRadio;
        }
    }

    public double getRadio() {
        return this.radio;
    }

    // POLIMORFISMO DINÁMICO (Sobreescritura / Overriding) -> Late binding
    @Override
    public double calcularArea() {
        return Math.PI * this.radio * this.radio;
    }
}

class Rectangulo extends Figura {
    private double base;
    private double altura;

    // POLIMORFISMO ESTÁTICO (Sobrecarga / Overloading de constructores)
    // Se resuelve en TIEMPO DE COMPILACIÓN (Early binding)
    public Rectangulo(double base, double altura) {
        this.base = (base > 0) ? base : 1.0;
        this.altura = (altura > 0) ? altura : 1.0;
    }

    // Sobrecarga para crear un cuadrado con 1 solo parámetro
    public Rectangulo(double lado) {
        this(lado, lado); // Reutiliza el constructor de 2 parámetros
    }

    @Override
    public double calcularArea() {
        return this.base * this.altura;
    }
}

// En el pizarrón y en compiladores online usar siempre PascalCase: Main.
// (Si lo compilás local con javac en unidad1.java, sacale 'public' o renombrá a
// Main.java)
public class MainUnidad1 {

    // MÉTODO POLIMÓRFICO: recibe el tipo superclase y confía en el enlace dinámico
    public static void imprimirArea(Figura f) {
        System.out.println("Área: " + f.calcularArea());
    }

    public static void main(String[] args) {
        // ASIGNACIÓN POLIMÓRFICA:
        // Tipo estático: Figura | Tipo dinámico: Circulo (distintos -> SÍ es
        // polimórfica)
        Figura f1 = new Circulo(5);

        // Tipo estático: Figura | Tipo dinámico: Rectangulo (distintos -> SÍ es
        // polimórfica)
        Figura f2 = new Rectangulo(4, 3);

        // Tipo estático: Rectangulo | Tipo dinámico: Rectangulo (coinciden -> NO es
        // polimórfica)
        Rectangulo r = new Rectangulo(4); // Usa constructor sobrecargado (polimorfismo estático)

        // ENLACE DINÁMICO: en ejecución la JVM mira el objeto real en memoria
        imprimirArea(f1); // Circulo.calcularArea() -> 78.53...
        imprimirArea(f2); // Rectangulo.calcularArea() -> 12.0
        imprimirArea(r); // Rectangulo.calcularArea() -> 16.0

        // ESTADO, COMPORTAMIENTO E IDENTIDAD:
        Circulo c1 = new Circulo(5);
        Circulo c2 = new Circulo(5);

        // Mismo estado inicial (radio 5), distinta identidad (2 referencias en RAM)
        System.out.println("¿Mismo objeto en RAM?: " + (c1 == c2)); // false

        // Ocultamiento + cambio de estado independiente:
        c1.setRadio(-50); // Ignorado: el ocultamiento protege el invariante
        c1.setRadio(10); // Cambia el estado de c1; c2 sigue intacto en 5
        System.out.println("c1=" + c1.getRadio() + " | c2=" + c2.getRadio()); // c1=10.0 | c2=5.0
    }
}

// =========================================================================
// 1) MINI DIAGRAMA UML (dibujalo en una esquina para enganchar el punto 1.8)
// =========================================================================
//
//                 +--------------------------+
//                 |   <<abstract>> Figura    |
//                 +--------------------------+
//                 | + calcularArea(): double |
//                 +--------------------------+
//                              /\
//                             /__\  (Generalización / Herencia: triángulo vacío)
//                              |
//              +---------------+---------------+
//              |                               |
// +--------------------------+    +--------------------------+
// |         Circulo          |    |        Rectangulo        |
// +--------------------------+    +--------------------------+
// | - radio: double          |    | - base: double           |
// |                          |    | - altura: double         |
// +--------------------------+    +--------------------------+
// | + setRadio(double)       |    | + Rectangulo(dbl, dbl)   |
// | + getRadio(): double     |    | + Rectangulo(double)     |
// | + calcularArea(): double |    | + calcularArea(): double |
// +--------------------------+    +--------------------------+
//
// (Visibilidad UML:  + public  |  - private  |  # protected)

/*
 * =========================================================================
 * GUÍA RÁPIDA PARA EL PIZARRÓN (UNIDAD 1)
 * =========================================================================
 *
 * 2) ORDEN PARA EXPONER SIN TRABARTE:
 * Paso 1 -> Dibujá el UML (abstracción + jerarquía "es un").
 * Paso 2 -> Escribí Figura y Circulo (encapsulación + ocultamiento con
 * private/setRadio).
 * Paso 3 -> Escribí Rectangulo (sobrecarga = polimorfismo estático).
 * Paso 4 -> Escribí Main (variable/asignación/método polimórfico, enlace
 * dinámico,
 * y el cierre con c1 vs c2 para estado e identidad).
 *
 * 3) PREGUNTAS TRAMPA DE TRIBUNAL:
 * - ¿Puedo escribir f1.getRadio() en el main?
 * NO, error de compilación. Aunque en memoria f1 es un Circulo, su tipo
 * estático es Figura y el compilador solo acepta métodos de Figura.
 * (Habría que castear: ((Circulo) f1).getRadio()).
 *
 * - ¿Puedo hacer Figura f = new Figura();?
 * NO, porque Figura es abstracta y no se puede instanciar con new.
 *
 * - ¿Por qué Rectangulo r = new Rectangulo(4); NO es asignación polimórfica?
 * Porque su tipo estático y su tipo dinámico coinciden (Rectangulo).
 *
 * - ¿Diferencia entre sobrecarga y sobreescritura en este código?
 * Sobrecarga (estático, compilación): los dos constructores de Rectangulo
 * (mismo nombre, distinta cantidad de parámetros).
 * Sobreescritura (dinámico, ejecución): calcularArea() redefinido con
 * 
 * @Override en Circulo y Rectangulo con la misma firma.
 *
 * - ¿Por qué c1 == c2 da false si los dos tienen radio 5?
 * Porque == compara referencias en memoria (identidad), no el estado.
 * Para comparar estado lógico hay que sobreescribir equals().
 */
