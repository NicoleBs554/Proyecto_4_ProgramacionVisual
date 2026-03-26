import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

import java.util.List;

@InfoClase(
    nombre = "DocGeneratorGUI",
    autor = "Tu Nombre",
    descripcion = "Interfaz gráfica para generar documentación Markdown usando reflexión.",
    version = "1.0",
    esSubclase = false
)
public class DocGeneratorGUI extends JFrame {

    @InfoAtributo(tipo = "JTextField", descripcion = "Campo del nombre de clase", modificadores = {"private"})
    private JTextField classNameField;

    @InfoAtributo(tipo = "JTextField", descripcion = "Campo de ruta del archivo fuente", modificadores = {"private"})
    private JTextField sourcePathField;

    @InfoAtributo(tipo = "JTextField", descripcion = "Campo de ruta del archivo de salida", modificadores = {"private"})
    private JTextField outputPathField;

    @InfoAtributo(tipo = "JTextArea", descripcion = "Área de logs del proceso", modificadores = {"private"})
    private JTextArea logArea;

    @InfoAtributo(tipo = "JButton", descripcion = "Botón para generar documentación", modificadores = {"private"})
    private JButton generateButton;

    private static final String DEFAULT_PACKAGE = "proyecto4";

    @InfoMetodo(
        parametros = {},
        tipoRetorno = "",
        descripcion = "Constructor: arma la UI y registra listeners.",
        modificadores = {"public"},
        esConstructor = true
    )
    public DocGeneratorGUI() {
        setTitle("Generador de Documentación - Programación Visual");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setSize(650, 450);
        setLocationRelativeTo(null);

        // Panel de entrada
        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Clase
        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(new JLabel("Nombre de la clase (fully qualified):"), gbc);
        classNameField = new JTextField(25);
        gbc.gridx = 1; gbc.gridy = 0; gbc.fill = GridBagConstraints.HORIZONTAL;
        inputPanel.add(classNameField, gbc);

        // Archivo fuente
        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(new JLabel("Archivo fuente (opcional):"), gbc);
        sourcePathField = new JTextField(25);
        gbc.gridx = 1; gbc.gridy = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        inputPanel.add(sourcePathField, gbc);
        JButton browseSource = new JButton("Examinar...");
        browseSource.addActionListener(e -> chooseFile(sourcePathField));
        gbc.gridx = 2; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        inputPanel.add(browseSource, gbc);

        // Archivo de salida
        gbc.gridx = 0; gbc.gridy = 2;
        inputPanel.add(new JLabel("Archivo de salida (.md):"), gbc);
        outputPathField = new JTextField(25);
        gbc.gridx = 1; gbc.gridy = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        inputPanel.add(outputPathField, gbc);
        JButton browseOutput = new JButton("Examinar...");
        browseOutput.addActionListener(e -> chooseFile(outputPathField));
        gbc.gridx = 2; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        inputPanel.add(browseOutput, gbc);

        // Botón generar
        generateButton = new JButton("Generar Documentación");
        generateButton.addActionListener(this::generate);
        gbc.gridx = 1; gbc.gridy = 3; gbc.gridwidth = 2;
        inputPanel.add(generateButton, gbc);

        add(inputPanel, BorderLayout.NORTH);

        // Área de registro (log)
        logArea = new JTextArea();
        logArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(logArea);
        add(scrollPane, BorderLayout.CENTER);

        // Barra de estado
        JLabel statusBar = new JLabel("Listo");
        add(statusBar, BorderLayout.SOUTH);
    }

    private void chooseFile(JTextField field) {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            field.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void generate(ActionEvent e) {
        String rawClassName = classNameField.getText().trim();
        if (rawClassName.isEmpty()) {
            log("Error: Debe ingresar el nombre de la clase.");
            return;
        }

        String className = rawClassName.contains(".") ? rawClassName : (DEFAULT_PACKAGE + "." + rawClassName);

        String tempSource = sourcePathField.getText().trim();
        if (tempSource.isEmpty()) {
            tempSource = "src/" + className.replace('.', '/') + ".java";
            log("Usando archivo fuente por defecto: " + tempSource);
        }
        final String sourceFile = tempSource;

        String tempOutput = outputPathField.getText().trim();
        if (tempOutput.isEmpty()) {
            String simpleName = className.substring(className.lastIndexOf('.') + 1);
            tempOutput = simpleName + "_doc.md";
            log("Usando archivo de salida por defecto: " + tempOutput);
        }
        final String outputFile = tempOutput;

        generateButton.setEnabled(false);
        log("Generando documentación para " + className + "...");

        // Ejecutar en un hilo separado para no bloquear la interfaz
        new SwingWorker<Void, String>() {
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    // Reflexión: cargar la clase por su nombre para inspeccionarla en Generator
                    Class<?> clazz = Class.forName(className);
                    Generator.generarMarkdownParaClase(clazz, sourceFile, outputFile);
                    publish("Documentación generada exitosamente: " + outputFile);
                } catch (ClassNotFoundException ex) {
                    publish("Error: Clase no encontrada. Asegúrese de que esté en el classpath.");
                } catch (Exception ex) {
                    publish("Error: " + ex.getMessage());
                }
                return null;
            }

            @Override
            protected void process(List<String> chunks) {
                for (String msg : chunks) {
                    log(msg);
                }
            }

            @Override
            protected void done() {
                generateButton.setEnabled(true);
            }
        }.execute();
    }

    private void log(String msg) {
        logArea.append(msg + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    @InfoMetodo(
        parametros = {"String[] args"},
        tipoRetorno = "void",
        descripcion = "Punto de entrada: lanza la GUI en el EDT.",
        modificadores = {"public", "static"}
    )
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DocGeneratorGUI().setVisible(true));
    }
}