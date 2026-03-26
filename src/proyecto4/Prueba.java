import java.lang.reflect.Field;
import java.lang.reflect.Method;

@InfoClase(
    nombre = "Prueba",
    autor = "Nicole",
    descripcion = "Clase de prueba para demostrar la generación de documentación.",
    version = "1.0",
    esSubclase = false
)
public class Prueba {

    @InfoAtributo(
        tipo = "String",
        descripcion = "Nombre de la persona",
        modificadores = {"private"}
    )
    private String nombre;

    @InfoAtributo(
        tipo = "int",
        descripcion = "Edad de la persona",
        modificadores = {"private"}
    )
    private int edad;

    @InfoMetodo(
        parametros = {"String nombre", "int edad"},
        descripcion = "Constructor que inicializa nombre y edad.",
        modificadores = {"public"},
        esConstructor = true
    )
    public Prueba(String nombre, int edad) {
        this.nombre = nombre;
        this.edad = edad;
    }

    @InfoMetodo(
        parametros = {},
        tipoRetorno = "String",
        descripcion = "Obtiene el nombre.",
        modificadores = {"public"},
        esGetter = true
    )
    public String getNombre() {
        return nombre;
    }

    @InfoMetodo(
        parametros = {"String nombre"},
        tipoRetorno = "void",
        descripcion = "Establece el nombre.",
        modificadores = {"public"},
        esSetter = true
    )
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @InfoMetodo(
        parametros = {},
        tipoRetorno = "int",
        descripcion = "Obtiene la edad.",
        modificadores = {"public"},
        esGetter = true
    )
    public int getEdad() {
        return edad;
    }

    @InfoMetodo(
        parametros = {"int edad"},
        tipoRetorno = "void",
        descripcion = "Establece la edad.",
        modificadores = {"public"},
        esSetter = true
    )
    public void setEdad(int edad) {
        this.edad = edad;
    }

    @Override
    @InfoMetodo(
        parametros = {},
        tipoRetorno = "String",
        descripcion = "Sobrescribe toString para mostrar información de la persona.",
        modificadores = {"public"},
        esSobreescrito = true
    )
    public String toString() {
        return "Prueba{" +
                "nombre='" + nombre + '\'' +
                ", edad=" + edad +
                '}';
    }

    @InfoMetodo(
        parametros = {},
        tipoRetorno = "void",
        descripcion = "Ejemplo de reflexión: lee las anotaciones de la clase/campos/métodos y las imprime.",
        modificadores = {"public", "static"}
    )
    public static void imprimirInfoPorReflexion() {
        Class<?> clazz = Prueba.class;

        System.out.println("=== Reflexión: " + clazz.getName() + " ===");

        InfoClase infoClase = clazz.getAnnotation(InfoClase.class);
        if (infoClase != null) {
            System.out.println("@InfoClase(nombre=" + infoClase.nombre() + ", autor=" + infoClase.autor() + ")");
            System.out.println("Descripción: " + infoClase.descripcion());
            System.out.println("Versión: " + infoClase.version());
            System.out.println("EsSubclase: " + infoClase.esSubclase());
        }

        System.out.println("\nCampos:");
        for (Field field : clazz.getDeclaredFields()) {
            InfoAtributo infoAtributo = field.getAnnotation(InfoAtributo.class);
            if (infoAtributo != null) {
                System.out.println("- " + field.getName() + ": " + infoAtributo.tipo() + " | " + infoAtributo.descripcion());
            }
        }

        System.out.println("\nMétodos:");
        for (Method method : clazz.getDeclaredMethods()) {
            InfoMetodo infoMetodo = method.getAnnotation(InfoMetodo.class);
            if (infoMetodo != null) {
                System.out.println("- " + method.getName() + "() | " + infoMetodo.descripcion());
            }
        }
    }
}