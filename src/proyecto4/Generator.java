import java.io.FileWriter;
import java.io.IOException;
import java.lang.annotation.Annotation;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

@InfoClase(
    nombre = "Generator",
    autor = "Tu Nombre",
    descripcion = "Generador de documentación Markdown basado en reflexión y anotaciones.",
    version = "1.0",
    esSubclase = false
)
public class Generator {

    /**
     * Genera documentación en formato Markdown para una clase Java.
     *
     * @param clase           la clase a documentar
     * @param sourceFilePath  ruta del archivo .java fuente (para obtener números de línea)
     * @param outputFilePath  ruta donde se guardará el archivo .md resultante
     */
    @InfoMetodo(
        parametros = {"Class<?> clase", "String sourceFilePath", "String outputFilePath"},
        tipoRetorno = "void",
        descripcion = "Genera un .md inspeccionando la clase con reflexión (campos/métodos/constructores y sus anotaciones).",
        modificadores = {"public", "static"}
    )
    public static void generarMarkdownParaClase(Class<?> clase, String sourceFilePath, String outputFilePath) {
        StringBuilder md = new StringBuilder();
        List<String> lineasFuente = leerLineasFuente(sourceFilePath);

        // Reflexión: lee la anotación de nivel clase si existe
        InfoClase infoClase = clase.getAnnotation(InfoClase.class);
        // Reflexión: inspecciona fields/methods/constructors declarados
        List<PropiedadDoc> propiedades = extraerPropiedades(clase, lineasFuente);
        List<MetodoDoc> metodos = extraerMetodos(clase, lineasFuente);

        // --- Sección File ---
        md.append("File\n");
        md.append(sourceFilePath).append("\n\n");

        // --- Sección Class ---
        if (infoClase != null) {
            md.append("Class\n");
            md.append("| Field | Value |\n");
            md.append("| --- | --- |\n");
            md.append("| Name | ").append(escapeMarkdownCell(infoClase.nombre())).append(" |\n");
            md.append("| Author | ").append(escapeMarkdownCell(infoClase.autor())).append(" |\n");
            md.append("| Description | ").append(escapeMarkdownCell(infoClase.descripcion())).append(" |\n");
            md.append("| Version | ").append(escapeMarkdownCell(infoClase.version())).append(" |\n");
            md.append("| Is subclass | ").append(infoClase.esSubclase()).append(" |\n\n");
        } else {
            md.append("Class\n");
            md.append("| Field | Value |\n");
            md.append("| --- | --- |\n");
            md.append("| Name | ").append(clase.getSimpleName()).append(" |\n");
            md.append("| Package | ").append(clase.getPackageName()).append(" |\n");
            md.append("| Modifiers | ").append(Modifier.toString(clase.getModifiers())).append(" |\n\n");
        }

        // --- Índice de propiedades ---
        md.append("Index\n");
        md.append("Properties\n");
        md.append("| Name |\n");
        md.append("| --- |\n");
        for (PropiedadDoc propiedad : propiedades) {
            md.append("| ").append(escapeMarkdownCell(propiedad.nombre)).append(" |\n");
        }
        md.append("\n");

        // --- Índice de métodos ---
        md.append("Methods\n");
        md.append("| Name |\n");
        md.append("| --- |\n");
        for (MetodoDoc metodo : metodos) {
            md.append("| ").append(escapeMarkdownCell(metodo.nombre)).append(" |\n");
        }
        md.append("\n");

        // --- Tabla detallada de propiedades ---
        md.append("Properties\n");
        md.append("| Name | Declaration | Type | Description | Modifiers | Decorators | Defined in |\n");
        md.append("| --- | --- | --- | --- | --- | --- | --- |\n");
        for (PropiedadDoc propiedad : propiedades) {
            md.append("| ")
              .append(escapeMarkdownCell(propiedad.nombre))
              .append(" | ")
              .append(escapeMarkdownCell(propiedad.nombre + ": " + propiedad.tipo))
              .append(" | ")
              .append(escapeMarkdownCell(propiedad.tipo))
              .append(" | ")
              .append(escapeMarkdownCell(propiedad.descripcion))
              .append(" | ")
              .append(escapeMarkdownCell(propiedad.modificadores))
              .append(" | ")
              .append(escapeMarkdownCell(toTableMultiline(propiedad.decoradores)))
              .append(" | ")
              .append(escapeMarkdownCell(sourceFilePath + ":" + propiedad.lineaDefinicion))
              .append(" |\n");
        }
        md.append("\n");

        // --- Tabla detallada de métodos ---
        md.append("Methods\n");
        md.append("| Name | Signature | Decorators | Defined in | Returns | Description | Modifiers | Getter | Setter | Constructor | Overridden |\n");
        md.append("| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |\n");
        for (MetodoDoc metodo : metodos) {
            md.append("| ")
              .append(escapeMarkdownCell(metodo.nombre))
              .append(" | ")
              .append(escapeMarkdownCell(metodo.nombre + "(" + metodo.parametros + ")"))
              .append(" | ")
              .append(escapeMarkdownCell(toTableMultiline(metodo.decoradores)))
              .append(" | ")
              .append(escapeMarkdownCell(sourceFilePath + ":" + metodo.lineaDefinicion))
              .append(" | ")
              .append(escapeMarkdownCell(metodo.retorno))
              .append(" | ")
              .append(escapeMarkdownCell(metodo.descripcion))
              .append(" | ")
              .append(escapeMarkdownCell(metodo.modificadores))
              .append(" | ")
              .append(metodo.esGetter)
              .append(" | ")
              .append(metodo.esSetter)
              .append(" | ")
              .append(metodo.esConstructor)
              .append(" | ")
              .append(metodo.esSobreescrito)
              .append(" |\n");
        }

        // --- Escribir archivo ---
        try (FileWriter writer = new FileWriter(outputFilePath)) {
            writer.write(md.toString());
        } catch (IOException e) {
            System.err.println("No se pudo escribir el archivo markdown: " + e.getMessage());
        }
    }

    // Lee las líneas del archivo fuente
    private static List<String> leerLineasFuente(String rutaFuente) {
        try {
            return Files.readAllLines(Path.of(rutaFuente));
        } catch (IOException e) {
            return List.of();
        }
    }

    // Extrae las propiedades (campos) de la clase
    private static List<PropiedadDoc> extraerPropiedades(Class<?> clase, List<String> lineasFuente) {
        List<PropiedadDoc> propiedades = new ArrayList<>();
        // Reflexión: enumerar campos declarados, incluyendo privados
        for (Field field : clase.getDeclaredFields()) {
            InfoAtributo info = field.getAnnotation(InfoAtributo.class);
            String desc = (info != null) ? info.descripcion() : "";
            String mods = (info != null) ? String.join(", ", info.modificadores()) : Modifier.toString(field.getModifiers());
            int linea = buscarLineaCampo(lineasFuente, field.getName());
            propiedades.add(new PropiedadDoc(
                field.getName(),
                field.getType().getSimpleName(),
                desc,
                mods,
                construirDecoradores(field.getAnnotations()),
                linea > 0 ? linea : 0
            ));
        }
        propiedades.sort(Comparator.comparing(p -> p.nombre));
        return propiedades;
    }

    // Extrae los métodos y constructores
    private static List<MetodoDoc> extraerMetodos(Class<?> clase, List<String> lineasFuente) {
        List<MetodoDoc> metodos = new ArrayList<>();

        // Métodos declarados
        // Reflexión: enumerar métodos declarados, incluyendo privados
        for (Method method : clase.getDeclaredMethods()) {
            InfoMetodo info = method.getAnnotation(InfoMetodo.class);
            int linea = buscarLineaMetodo(lineasFuente, method.getName());
            metodos.add(new MetodoDoc(
                method.getName(),
                Arrays.toString(method.getParameterTypes()).replace("[", "").replace("]", ""),
                method.getReturnType().getSimpleName(),
                (info != null) ? info.descripcion() : "",
                (info != null) ? String.join(", ", info.modificadores()) : Modifier.toString(method.getModifiers()),
                construirDecoradores(method.getAnnotations()),
                (info != null) && info.esGetter(),
                (info != null) && info.esSetter(),
                (info != null) && info.esConstructor(),
                (info != null) && info.esSobreescrito(),
                linea > 0 ? linea : 0
            ));
        }

        // Constructores
        for (Constructor<?> constructor : clase.getDeclaredConstructors()) {
            InfoMetodo info = constructor.getAnnotation(InfoMetodo.class);
            int linea = buscarLineaMetodo(lineasFuente, constructor.getName());
            metodos.add(new MetodoDoc(
                constructor.getName(),
                Arrays.toString(constructor.getParameterTypes()).replace("[", "").replace("]", ""),
                "void",
                (info != null) ? info.descripcion() : "",
                (info != null) ? String.join(", ", info.modificadores()) : Modifier.toString(constructor.getModifiers()),
                construirDecoradores(constructor.getAnnotations()),
                false, false,
                (info != null) && info.esConstructor(),
                false,
                linea > 0 ? linea : 0
            ));
        }

        metodos.sort(Comparator.comparing(m -> m.nombre));
        return metodos;
    }

    // Construye una cadena con los decoradores (anotaciones) separados por saltos de línea
    private static String construirDecoradores(Annotation[] annotations) {
        StringBuilder sb = new StringBuilder();
        for (Annotation annotation : annotations) {
            sb.append("@").append(annotation.annotationType().getSimpleName());
            // Opcionalmente se podrían mostrar los valores, pero se omite para simplificar
            sb.append("\n");
        }
        return sb.toString().trim();
    }

    // Reemplaza saltos de línea por <br> para usar en tablas Markdown
    private static String toTableMultiline(String value) {
        return value.replace("\n", "<br>");
    }

    // Escapa caracteres especiales en celdas de tabla Markdown
    private static String escapeMarkdownCell(String value) {
        if (value == null) return "";
        return value.replace("|", "\\|").replace("\r", " ").replace("\n", "<br>");
    }

    // Busca la línea donde se declara un campo (atributo)
    private static int buscarLineaCampo(List<String> lineasFuente, String nombreCampo) {
        for (int i = 0; i < lineasFuente.size(); i++) {
            String linea = lineasFuente.get(i);
            if (linea.contains(nombreCampo) && linea.contains(";") && !linea.contains("(")) {
                return i + 1; // número de línea (1-based)
            }
        }
        return -1;
    }

    // Busca la línea donde comienza un método o constructor
    private static int buscarLineaMetodo(List<String> lineasFuente, String nombreMetodo) {
        for (int i = 0; i < lineasFuente.size(); i++) {
            String linea = lineasFuente.get(i);
            if (linea.contains(nombreMetodo + "(") && linea.contains("{")) {
                return i + 1;
            }
        }
        return -1;
    }

    // Registros internos para almacenar datos de propiedades y métodos
    private record PropiedadDoc(
        String nombre,
        String tipo,
        String descripcion,
        String modificadores,
        String decoradores,
        int lineaDefinicion
    ) {}

    private record MetodoDoc(
        String nombre,
        String parametros,
        String retorno,
        String descripcion,
        String modificadores,
        String decoradores,
        boolean esGetter,
        boolean esSetter,
        boolean esConstructor,
        boolean esSobreescrito,
        int lineaDefinicion
    ) {}
}