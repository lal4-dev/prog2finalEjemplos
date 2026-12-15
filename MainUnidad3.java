import java.awt.*;
import java.awt.event.*;

public class MainUnidad3 extends Frame {
  public MainUnidad3() {
    setLayout(new BorderLayout());
    TextField txt = new TextField(15);
    Button btn = new Button("Ver");
    Label lbl = new Label("...");

    Panel p = new Panel(new FlowLayout());
    p.add(txt);
    p.add(btn);
    add(p, BorderLayout.NORTH);
    add(lbl, BorderLayout.CENTER);

    btn.addActionListener(e -> lbl.setText(txt.getText()));

    addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent e) {
        dispose();
        System.exit(0);
      }
    });
    pack();
    setVisible(true);
  }

  public static void main(String[] args) {
    new MainUnidad3();
  }
}

/*
===============================================================================
UNIDAD 3 — EXPLICACIÓN PASO A PASO Y TEORÍA CONECTADA
===============================================================================

1) import java.awt.*; / import java.awt.event.*;
   - java.awt: componentes gráficos originales (dependen del SO) y Layouts.
   - java.awt.event: clases de eventos (AWTEvent -> ActionEvent, WindowEvent),
     interfaces Listener y clases abstractas Adapter.

2) public class App extends Frame
   - COMPONENT vs. CONTAINER:
     * Component: control individual con el que interactúa el usuario
       (TextField, Button, Label).
     * Container: tipo especial de Component (hereda de él) capaz de agrupar y
       contener otros componentes o contenedores (Frame, Panel, Dialog).
   - Frame es la ventana principal (con barra de título y botón de cerrar).

3) Layouts y armado de la ventana
   - setLayout(new BorderLayout()): asigna un LayoutManager para no ubicar
     componentes píxel por píxel con setLayout(null) (que rompe portabilidad).
     * BorderLayout divide en 5 zonas (NORTH, SOUTH, EAST, WEST, CENTER). Es el
       layout por defecto de Frame y Dialog.
   - Panel p = new Panel(new FlowLayout()): Panel es un Container invisible que
     agrupa controles. FlowLayout (por defecto en Panel) acomoda en fila de
     izquierda a derecha.
   - Otros layouts: GridLayout (grilla n x m) y CardLayout (tarjetas apiladas).

4) btn.addActionListener(e -> lbl.setText(txt.getText()));
   - MODELO DE DELEGACIÓN (3 actores):
     1. Fuente (Source): btn (detecta el clic y avisa a los oyentes).
     2. Objeto Evento (EventObject): 'e' (ActionEvent creado en ejecución con
        los datos del suceso; tiene e.getSource()).
     3. Escuchador (Listener): la expresión Lambda registrada con addActionListener.
   - Se puede usar EXPRESIÓN LAMBDA (Java 8+) porque ActionListener es una
     interfaz con UN SOLO método abstracto: actionPerformed(ActionEvent e).

5) addWindowListener(new WindowAdapter() { ... });
   - CLASE INTERNA ANÓNIMA + ADAPTER:
     * Anónima: sin nombre, se define e instancia en la misma expresión con new.
     * WindowAdapter (clase abstracta) vs. WindowListener (interfaz):
       WindowListener tiene 7 métodos y te obligaría a escribir 6 vacíos.
       WindowAdapter ya los implementa vacíos para que solo sobreescribas
       windowClosing(WindowEvent e).
   - EFECTO ZOMBIE EN AWT: tocar la "X" no cierra el programa por defecto.
     * dispose(): libera los recursos gráficos de ESA ventana, pero la JVM
       sigue viva en RAM.
     * System.exit(0): termina el proceso de la JVM.

6) pack(); setVisible(true); y main
   - pack() ajusta el tamaño de la ventana al mínimo necesario para sus
     componentes; setVisible(true) la muestra y deja corriendo el bucle de
     eventos (main loop + cola de eventos), pasando de flujo secuencial a
     dirigido por eventos.

7) LAS 5 FORMAS DE IMPLEMENTAR MANEJADORES (por si te las enumeran)
   1. Clase externa (usa e.getSource() casteado).
   2. Clase interna miembro o static.
   3. Clase interna local (dentro de un método/constructor).
   4. Clase interna anónima (como en addWindowListener acá).
   5. Expresión Lambda (como en addActionListener acá).

===============================================================================
PREGUNTAS TRAMPA DE TRIBUNAL (UNIDAD 3)
===============================================================================
- ¿Por qué usaste Lambda en el botón, pero Clase Anónima + Adapter en el cierre?
  Porque Lambda solo funciona con interfaces de UN único método abstracto
  (ActionListener). WindowListener tiene 7 métodos, no admite Lambda, por eso
  se extiende WindowAdapter.

- ¿Por qué existen solo 7 clases Adapter (y no existe ActionAdapter)?
  Porque solo hay Adapter para los Listeners con más de un método:
  WindowAdapter, MouseAdapter, MouseMotionAdapter, KeyAdapter, FocusAdapter,
  ComponentAdapter y ContainerAdapter.

- ¿Por qué 'txt' y 'lbl' se pueden usar dentro de la Lambda si son variables
  locales del constructor?
  Porque las clases locales, anónimas y lambdas pueden acceder a variables
  locales siempre que sean 'final' o efectivamente finales (no se reasignen).

- Si el manejador fuera una clase externa, ¿cómo sabe qué botón se apretó?
  Con e.getSource(), que devuelve un Object con la referencia a la fuente, y
  casteándolo: Button b = (Button) e.getSource();.

- ¿Qué cambio para pasar esta app a Swing?
  Importar javax.swing.*, usar prefijo J (JFrame, JPanel, JButton, JTextField,
  JLabel) y agregar controles sobre getContentPane().add(...). El modelo de
  eventos (java.awt.event) es exactamente el mismo.

- ¿Qué hago si agrego un botón nuevo en tiempo de ejecución?
  Llamar a revalidate() y repaint() sobre el contenedor para recalcular el
  layout y redibujar la interfaz.

===============================================================================
PREGUNTAS REALES DE FINAL (UNIDAD 3)
===============================================================================
1) "¿Cuál es la diferencia entre un Component y un Container?"
   - Un Component (componente) es un elemento gráfico individual con el que el
     usuario interactúa en pantalla (Button, Label, TextField).
   - Un Container (contenedor) es un tipo especial de Component (hereda de él)
     que tiene la capacidad de agrupar y contener otros componentes e incluso
     otros contenedores en su interior (Frame, Panel, Dialog).

2) "¿Qué es un LayoutManager y para qué sirve?"
   - Es un administrador de diseño asociado a un contenedor que define
     automáticamente cómo se organizan, ubican y dimensionan los componentes que
     contiene. Sirve para evitar el posicionamiento absoluto píxel por píxel
     (setLayout(null)), logrando interfaces portables que se adaptan a distintos
     tamaños de ventana y sistemas operativos (FlowLayout, BorderLayout,
     GridLayout, CardLayout).

3) "¿Qué diferencia hay entre implementar un Listener y extender un Adapter?
   (Pregunta trampa)"
   - Los Listener (WindowListener, MouseListener) son INTERFACES: por contrato
     de Java te obligan a sobreescribir todos sus métodos aunque solo necesites
     uno, llenando la clase de métodos vacíos (ej. 6 vacíos en WindowListener).
   - Los Adapter (WindowAdapter, MouseAdapter) son CLASES ABSTRACTAS que ya
     implementan el Listener con todos sus métodos vacíos; al heredarlas con
     extends podés sobreescribir solamente el método que necesitás.

4) "¿Cuáles son las formas de implementar el manejo de un evento en Java?"
   1. Clase externa (normal): separada, útil si se reutiliza en varios controles
      (usa e.getSource() para identificar quién disparó el evento).
   2. Clase interna (miembro o static): dentro de la clase ventana para mejorar
      encapsulación y (si es miembro) acceder directo a sus atributos.
   3. Clase interna local: declarada dentro de un método o constructor.
   4. Clase interna anónima: se define e instancia en una sola expresión en
      addXxxListener(...), sin nombre.
   5. Expresión Lambda (Java 8+): la más concisa, aplicable cuando la interfaz
      listener tiene un único método abstracto (como ActionListener).
*/