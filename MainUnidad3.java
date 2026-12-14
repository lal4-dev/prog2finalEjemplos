// =========================================================================
// UNIDAD 3: Modelo de Delegación (Fuente, Evento, Escuchador), Component vs Container,
//           LayoutManagers, Listener vs Adapter, Efecto Zombie, Anónima y Lambda.
// =========================================================================

import java.awt.*; // Componentes gráficos AWT (Frame, Panel, Button, Layouts)
import java.awt.event.*; // Clases de Eventos (ActionEvent, WindowEvent) y Listeners/Adapters

// Frame es un CONTAINER (ventana principal con barra de título y botón cerrar).
public class MainUnidad3 extends Frame {

    public MainUnidad3() {
        super("Gestor Simple AWT"); // Llama al constructor de Frame para el título

        // LAYOUT MANAGER: BorderLayout divide el contenedor en 5 zonas
        // (NORTH, SOUTH, EAST, WEST, CENTER). Es el layout por defecto de Frame.
        setLayout(new BorderLayout());

        // COMPONENTS (controles individuales con los que interactúa el usuario):
        TextField campo = new TextField(20);
        Button btnMostrar = new Button("Mostrar"); // FUENTE de ActionEvent
        Label salida = new Label("Esperando texto...");

        // Panel es un CONTAINER invisible para agrupar controles con su propio Layout.
        // FlowLayout (por defecto en Panel) acomoda de izquierda a derecha en fila.
        Panel panelSuperior = new Panel(new FlowLayout());
        panelSuperior.add(campo);
        panelSuperior.add(btnMostrar);

        // Agregamos los componentes/contenedores al Frame indicando la zona:
        add(panelSuperior, BorderLayout.NORTH);
        add(salida, BorderLayout.CENTER);

        // MODELO DE DELEGACIÓN - FORMA LAMBDA (Java 8+):
        // Registramos el escuchador en la fuente con addActionListener().
        // Funciona con Lambda porque ActionListener tiene UN SOLO método abstracto
        // (actionPerformed).
        btnMostrar.addActionListener(e -> {
            // 'e' es el objeto ActionEvent con información del suceso (ej. e.getSource()).
            salida.setText("Ingresaste: " + campo.getText());
        });

        // MODELO DE DELEGACIÓN - CLASE ANÓNIMA + ADAPTER:
        // Usamos WindowAdapter (clase abstracta) en vez de WindowListener (interfaz)
        // para NO estar obligados a escribir los 7 métodos vacíos por contrato.
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                // EFECTO ZOMBIE EN AWT:
                // Tocar la "X" no cierra el programa por defecto.
                dispose(); // Libera los recursos gráficos de esta ventana
                System.exit(0); // Mata la JVM (sin esto, el proceso sigue vivo en RAM)
            }
        });

        pack(); // Ajusta el tamaño de la ventana al tamaño preferido de sus componentes
        setVisible(true); // Hace visible la ventana
    }

    public static void main(String[] args) {
        new MainUnidad3();
    }
}

/*
 * Preguntas trampa que te pueden hacer sobre ESTE código
 * ¿Por qué pudiste usar una Lambda en addActionListener, pero en
 * addWindowListener usaste una Clase Anónima con WindowAdapter?
 * 
 * Porque una expresión Lambda solo sirve para interfaces con un único método
 * abstracto (como ActionListener, que solo tiene actionPerformed).
 * WindowListener tiene 7 métodos, así que no se puede escribir como Lambda; por
 * eso se extiende WindowAdapter con una clase anónima.
 * 
 * ¿Por qué campo y salida se pueden usar adentro de la Lambda si son variables
 * locales del constructor?
 * 
 * Porque las clases locales, anónimas y lambdas pueden acceder a variables
 * locales del método siempre que sean final o efectivamente finales (es decir,
 * que no se reasignen con otro = new ...).
 * 
 * Si en vez de usar una Lambda hiciera una clase externa class Manejador
 * implements ActionListener, ¿cómo sabe qué botón se tocó?
 * 
 * Usando e.getSource() sobre el objeto ActionEvent e, que devuelve un Object
 * referenciando a la fuente que disparó el evento (y se castea, ej. (Button)
 * e.getSource()).
 * 
 * ¿Qué tendría que cambiar para pasar esta misma ventana a Swing?
 * 
 * Importar javax.swing.*, usar clases con prefijo J (JFrame, JPanel, JButton,
 * JTextField, JLabel) y agregar los componentes sobre el panel de contenido con
 * getContentPane().add(...). El modelo de eventos (ActionListener,
 * WindowAdapter) es exactamente el mismo.
 * 
 * ¿Qué pasa si en tiempo de ejecución agrego un nuevo Button al panelSuperior?
 * 
 * Hay que llamar a revalidate() y repaint() sobre el contenedor para que
 * recalcule el layout y redibuje la pantalla.
 */