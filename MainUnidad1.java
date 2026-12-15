abstract class Figura {
  public abstract double area();
}

class Circulo extends Figura {
  private double r;

  Circulo(double r) {
    this.r = (r > 0) ? r : 1;
  }

  @Override
  public double area() {
    return Math.PI * r * r;
  }
}

class Rect extends Figura {
  private double b, h;

  Rect(double b, double h) {
    this.b = b;
    this.h = h;
  }

  Rect(double l) {
    this(l, l);
  }

  @Override
  public double area() {
    return b * h;
  }
}

public class MainUnidad1 {
  public static void main(String[] args) {
    Figura f = new Circulo(5);
    Rect r = new Rect(4);
    System.out.println(f.area());
    System.out.println(r.area());
  }
}

/*
===============================================================================
UNIDAD 1 — EXPLICACIÓN PASO A PASO Y TEORÍA CONECTADA
===============================================================================

1) abstract class Figura { public abstract double area(); }
  - ABSTRACCIÓN: De una figura real descartamos detalles irrelevantes (color,
    posición, borde) y nos quedamos solo con lo esencial para el problema:
    saber calcular su área.
  - Es 'abstract' porque no existe una fórmula para una "figura genérica".
    Al tener un método abstracto, la clase DEBE ser abstracta y NO se puede
    instanciar con 'new Figura()'. Obliga por contrato a sus subclases a
    implementar area().

2) class Circulo extends Figura
  - HERENCIA ("es una"): Circulo ES UNA Figura. Permite jerarquizar,
    reutilizar código y habilitar polimorfismo. En Java la herencia de clases
    es SIMPLE (una clase solo puede hacer 'extends' de una superclase).
  - ENCAPSULACIÓN vs. OCULTAMIENTO:
     * Encapsulación: agrupa en una misma unidad (la clase Circulo) el dato (r)
       y el comportamiento que opera sobre él (area()).
     * Ocultamiento: declara 'private double r' para impedir acceso directo
       desde afuera (nadie puede hacer c.r = -50). En el constructor valida
       (r > 0) ? r : 1 para proteger el estado interno (invariante de negocio).
   - POLIMORFISMO DINÁMICO (Sobreescritura / Overriding):
     * '@Override public double area()' redefine el método heredado manteniendo
       la misma firma. Se resuelve en TIEMPO DE EJECUCIÓN (Late binding / Enlace
       dinámico).

3) class Rect extends Figura
   - POLIMORFISMO ESTÁTICO (Sobrecarga / Overloading):
     * Tiene dos constructores con el MISMO nombre 'Rect', pero distinta
       cantidad de parámetros: Rect(b, h) y Rect(l).
     * Se resuelve en TIEMPO DE COMPILACIÓN (Early binding).
     * 'this(l, l);' llama al otro constructor de la misma clase (debe ir en la
       primera línea) para crear un cuadrado sin repetir código.

4) En el main (Memoria, Polimorfismo, Estado e Identidad)
   - Figura f = new Circulo(5);
     * Declaración + Instanciación ('new' reserva RAM, corre constructor y
       devuelve la dirección de memoria).
     * Variable y Asignación POLIMÓRFICA:
       - Tipo Estático: Figura (define qué métodos acepta el compilador).
       - Tipo Dinámico: Circulo (objeto real en RAM; define qué código corre).
   - Rect r = new Rect(4);
     * NO es asignación polimórfica porque tipo estático y dinámico coinciden
       (ambos son Rect). El compilador elige el constructor de 1 parámetro.
   - f.area();
     * ENLACE DINÁMICO: el compilador verifica que Figura tenga area(), pero en
       ejecución la JVM mira el objeto real en RAM (Circulo) y corre PI * r * r.

5) EXTRAS DE UNIDAD 1 PARA DECIR DE PALABRA (sin escribirlos salvo que pidan)
   - Estado vs. Identidad: si hago Circulo c1 = new Circulo(5) y Circulo c2 =
     new Circulo(5), tienen el mismo ESTADO (r = 5), pero distinta IDENTIDAD
     (dos referencias en RAM). Por eso (c1 == c2) da FALSE.
   - Modularidad: Alta cohesión (cada clase tiene una responsabilidad clara) y
     Bajo acoplamiento (dependen lo mínimo entre sí).
   - UML (dibujar en una esquina si te piden 1.8):
     * Rectángulo de 3 compartimentos: Nombre | Atributos | Métodos (+ - #).
       (En Figura el compartimento del medio va vacío).
     * Herencia: flecha continua con triángulo vacío hacia Figura.
     * Si piden Asociación UML a Java:
       Persona 1 -- * Perro  ==>  Persona tiene ArrayList<Perro>; Perro tiene Persona.

===============================================================================
PREGUNTAS TRAMPA DE TRIBUNAL (UNIDAD 1)
===============================================================================
- ¿Puedo agregar getRadio() en Circulo y llamar f.getRadio() en el main?
  NO, error de compilación. El tipo estático de 'f' es Figura, y Figura no
  declara getRadio(). Habría que castear: ((Circulo) f).getRadio().

- ¿Puedo hacer Figura f = new Figura();?
  NO, una clase abstracta no se puede instanciar con new.

- ¿Por qué Rect r = new Rect(4); NO es asignación polimórfica?
  Porque su tipo estático y su tipo dinámico coinciden (Rect).

- ¿Diferencia entre sobrecarga y sobreescritura en este código?
  Sobrecarga = polimorfismo estático (compilación), los dos constructores de
  Rect con distinta firma. Sobreescritura = polimorfismo dinámico (ejecución),
  area() redefinido con @Override en Circulo y Rect con la misma firma.

- ¿Diferencia entre encapsulamiento y ocultamiento?
  Encapsulamiento = empaquetar atributos y métodos juntos en la clase.
  Ocultamiento = restringir el acceso directo (private) exponiendo solo una
  interfaz controlada para que nadie corrompa el estado interno.

===============================================================================
PREGUNTAS REALES DE FINAL (UNIDAD 1)
===============================================================================
1) "¿Qué es el encapsulamiento y qué es el ocultamiento?"
   - El encapsulamiento agrupa atributos y métodos en una sola unidad (la clase).
     El ocultamiento restringe el acceso directo al estado interno (mediante
     private, protected) para exponer solo una interfaz pública controlada,
     logrando que las clases externas usen el objeto sin conocer su
     implementación interna. (Enganchar enseguida con CuentaBancaria/extraer()
     o Circulo con private double r).

2) "¿Cuál es la diferencia entre sobrecarga y sobreescritura?"
   - La sobrecarga (overloading) es polimorfismo estático (se resuelve en
     compilación) y consiste en varios métodos o constructores con el mismo
     nombre pero distinta firma de parámetros dentro de una clase.
   - La sobreescritura (overriding) es polimorfismo dinámico (se resuelve en
     ejecución por enlace dinámico) y ocurre cuando una subclase redefine un
     método heredado de su superclase manteniendo la misma firma.
*/