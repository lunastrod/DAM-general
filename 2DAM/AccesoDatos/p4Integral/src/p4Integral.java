import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.InputMismatchException;
import java.util.Random;
import java.util.Scanner;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.sax.SAXResult;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import org.apache.fop.apps.FOPException;
import org.apache.fop.apps.FOUserAgent;
import org.apache.fop.apps.Fop;
import org.apache.fop.apps.FopFactory;
import org.apache.fop.apps.MimeConstants;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.KXml2Driver;

public class p4Integral {

    public static void main(String[] args) {
        menu();
    }

    // Menú interactivo principal
    public static void menu() {
        Scanner sc = new Scanner(System.in);
        int opcion = 0;

        do {
            System.out.println("\n==================================================");
            System.out.println(" GESTIÓN AVANZADA DE TRENES Y FICHEROS XML");
            System.out.println("==================================================");
            System.out.println("1. Generar fichero XML desde el fichero binario (trenes.dat)");
            System.out.println("2. Modificar la capacidad de pasajeros de un tren directamente en el XML");
            System.out.println("3. Eliminar un tren directamente del fichero XML");
            System.out.println("4. Serializar y deserializar un tren con XStream");
            System.out.println("5. Generar nuevo XML masivo combinando fabricantes (Simulación IA)");
            System.out.println("6. Consultar datos utilizando expresiones XPATH");
            System.out.println("7. Generar fichero HTML y PDF mediante XSLT");
            System.out.println("8. Salir");
            System.out.println("==================================================");
            System.out.print("Selecciona una opción: ");

            try {
                opcion = sc.nextInt();

                switch (opcion) {

                    case 1:
                        generarXML();
                        break;

                    case 2:
                        modificarCapacidad(sc);
                        break;

                    case 3:
                        eliminarTren(sc);
                        break;

                    case 4:
                        xstreamTren(sc);
                        break;

                    case 5:
                        generarXMLMasivo();
                        break;

                    case 6:
                        consultarXPath(sc);
                        break;

                    case 7:
                        generarHtml();
                        generarPdf();
                        break;

                    case 8:
                        System.out.println("Saliendo del programa...");
                        break;

                    default:
                        System.out.println("Opción no válida. Introduce un número del 1 al 8.");
                }

            } catch (InputMismatchException | NumberFormatException e) {
                System.out.println("Entrada no válida. Introduce un número.");
                // nextInt no consume el token inválido; hay que descartarlo para no entrar en bucle infinito
                sc.nextLine();
                opcion = 0;
            }
        } while (opcion != 8);

        sc.close();
    }

    // Lee n caracteres de un campo de texto de longitud fija
    private static String leerTexto(RandomAccessFile fichero, int n) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(fichero.readChar());
        }
        return sb.toString().trim();
    }

    // Lee un registro de tamaño fijo; devuelve null al llegar al final
    public static Tren leerTren(RandomAccessFile fichero) throws IOException {

        if (fichero.getFilePointer() >= fichero.length()) {
            return null;
        }

        int id = fichero.readInt();
        String modelo = leerTexto(fichero, 30);
        int fabricante = fichero.readInt();
        short numeroVagones = fichero.readShort();
        int capacidadPasajeros = fichero.readInt();
        double velocidadMaxima = fichero.readDouble();
        String tipoCombustible = leerTexto(fichero, 20);
        boolean borrado = fichero.readBoolean();

        return new Tren(id, modelo, fabricante,
                numeroVagones, capacidadPasajeros,
                velocidadMaxima, tipoCombustible, borrado);
    }

    // Parsea un fichero XML y devuelve su árbol DOM
    private static Document cargarDocumento(File xml)
            throws ParserConfigurationException, SAXException, IOException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        return factory.newDocumentBuilder().parse(xml);
    }

    // Guarda un documento DOM en disco con indentación
    private static void guardarDocumento(Document documento, String nombreFichero) throws TransformerException {
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();

        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");

        transformer.transform(new DOMSource(documento), new StreamResult(new File(nombreFichero)));
    }

    // Crea un elemento con contenido de texto
    private static Element crearElemento(Document doc, String nombre, String valor) {
        Element e = doc.createElement(nombre);
        e.setTextContent(valor);
        return e;
    }

    // Opción 1: trenes.dat a trenes.xml
    public static void generarXML() {

        RandomAccessFile fichero = null;

        try {
            fichero = new RandomAccessFile("trenes.dat", "r");

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document documento = builder.newDocument();

            Element raiz = documento.createElement("trenes");
            documento.appendChild(raiz);

            fichero.seek(0);

            while (fichero.getFilePointer() < fichero.length()) {

                Tren t = leerTren(fichero);

                if (!t.isBorrado()) {
                    Element tren = documento.createElement("tren");

                    tren.appendChild(crearElemento(documento, "id", String.valueOf(t.getId())));
                    tren.appendChild(crearElemento(documento, "modelo", t.getModelo()));
                    tren.appendChild(crearElemento(documento, "fabricante", String.valueOf(t.getFabricante())));
                    tren.appendChild(crearElemento(documento, "numeroVagones", String.valueOf(t.getNumeroVagones())));
                    tren.appendChild(crearElemento(documento, "capacidadPasajeros", String.valueOf(t.getCapacidadPasajeros())));
                    tren.appendChild(crearElemento(documento, "velocidadMaxima", String.valueOf(t.getVelocidadMaxima())));
                    tren.appendChild(crearElemento(documento, "tipoCombustible", t.getTipoCombustible()));

                    raiz.appendChild(tren);
                }
            }

            guardarDocumento(documento, "trenes.xml");

            System.out.println("Fichero trenes.xml generado correctamente.");

        } catch (IOException e) {
            System.out.println("Error al leer trenes.dat: " + e.getMessage());
        } catch (ParserConfigurationException e) {
            System.out.println("Error al crear el documento XML: " + e.getMessage());
        } catch (TransformerException e) {
            System.out.println("Error al guardar el XML: " + e.getMessage());
        } finally {
            try {
                if (fichero != null) {
                    fichero.close();
                }
            } catch (IOException e) {
                System.out.println("Error al cerrar el fichero: " + e.getMessage());
            }
        }
    }

    // Opción 2: cambia la capacidad de un tren en trenes.xml
    public static void modificarCapacidad(Scanner sc) {

        try {
            System.out.println("Introduce el ID del tren que quieres modificar:");
            int idBuscado = sc.nextInt();

            System.out.println("Introduce la nueva capacidad de pasajeros:");
            int nuevaCapacidad = sc.nextInt();

            if (nuevaCapacidad <= 0) {
                System.out.println("La capacidad debe ser mayor que 0.");
                return;
            }

            Document documento = cargarDocumento(new File("trenes.xml"));

            NodeList listaTrenes = documento.getElementsByTagName("tren");

            boolean encontrado = false;

            for (int i = 0; i < listaTrenes.getLength() && !encontrado; i++) {

                Element tren = (Element) listaTrenes.item(i);

                int id = Integer.parseInt(
                    tren.getElementsByTagName("id").item(0).getTextContent()
                );

                if (id == idBuscado) {
                    tren.getElementsByTagName("capacidadPasajeros")
                        .item(0)
                        .setTextContent(String.valueOf(nuevaCapacidad));

                    encontrado = true;
                }
            }

            if (encontrado) {
                guardarDocumento(documento, "trenes.xml");
                System.out.println("Capacidad modificada correctamente.");
            } else {
                System.out.println("No se ha encontrado ningún tren con ese ID.");
            }

        } catch (IOException e) {
            System.out.println("Error al acceder al fichero XML: " + e.getMessage());
        } catch (ParserConfigurationException e) {
            System.out.println("Error al crear el parser: " + e.getMessage());
        } catch (SAXException e) {
            System.out.println("Error al leer el XML: " + e.getMessage());
        } catch (TransformerException e) {
            System.out.println("Error al guardar los cambios: " + e.getMessage());
        }
    }

    // Opción 3: elimina un tren de trenes.xml
    public static void eliminarTren(Scanner sc) {

        try {
            System.out.println("Introduce el ID del tren que quieres eliminar:");
            int idBuscado = sc.nextInt();

            Document documento = cargarDocumento(new File("trenes.xml"));

            NodeList listaTrenes = documento.getElementsByTagName("tren");

            boolean encontrado = false;

            for (int i = 0; i < listaTrenes.getLength() && !encontrado; i++) {
                Element tren = (Element) listaTrenes.item(i);

                int id = Integer.parseInt(tren.getElementsByTagName("id").item(0).getTextContent());

                if (id == idBuscado) {
                    Node padre = tren.getParentNode();
                    Node anterior = tren.getPreviousSibling();

                    // Elimina también el salto de línea previo para no dejar huecos al reindentar
                    if (anterior != null && anterior.getNodeType() == Node.TEXT_NODE
                            && anterior.getTextContent().trim().isEmpty()) {
                        padre.removeChild(anterior);
                    }

                    padre.removeChild(tren);
                    encontrado = true;
                }
            }

            if (encontrado) {
                guardarDocumento(documento, "trenes.xml");
                System.out.println("Tren eliminado correctamente.");
            } else {
                System.out.println("No se ha encontrado ningún tren con ese ID.");
            }

        } catch (IOException e) {
            System.out.println("Error al acceder al fichero XML: " + e.getMessage());
        } catch (ParserConfigurationException e) {
            System.out.println("Error al crear el parser: " + e.getMessage());
        } catch (SAXException e) {
            System.out.println("Error al leer el XML: " + e.getMessage());
        } catch (TransformerException e) {
            System.out.println("Error al guardar los cambios: " + e.getMessage());
        }
    }

    // Opción 4: serializa y deserializa un tren con XStream
    public static void xstreamTren(Scanner sc) {
        System.out.println("Introduce el ID del tren que quieres serializar:");
        int idBuscado = sc.nextInt();

        Tren tren = buscarTren(idBuscado);

        if (tren == null) {
            System.out.println("No se ha encontrado ningún tren con ese ID en trenes.dat.");
            return;
        }

        XStream xstream = new XStream(new KXml2Driver());
        xstream.allowTypes(new Class[] { Tren.class });
        xstream.alias("tren", Tren.class);
        xstream.omitField(Tren.class, "borrado");

        File fichero = new File("tren_xstream.xml");
        String contenido = xstream.toXML(tren);
        FileWriter fw = null;

        try {
            fw = new FileWriter(fichero);
            fw.write(contenido);
            System.out.println("Tren serializado en " + fichero.getName() + ":");
            System.out.println(contenido);
        } catch (IOException e) {
            System.out.println("Error al guardar el XML: " + e.getMessage());
            return;
        } finally {
            try {
                if (fw != null) {
                    fw.close();
                }
            } catch (IOException e) {
                System.out.println("Error al cerrar el fichero: " + e.getMessage());
            }
        }

        Tren recuperado = (Tren) xstream.fromXML(fichero);
        System.out.println("\nTren deserializado:");
        System.out.println("ID: " + recuperado.getId());
        System.out.println("Modelo: " + recuperado.getModelo());
        System.out.println("Fabricante: " + recuperado.getFabricante());
        System.out.println("Nº vagones: " + recuperado.getNumeroVagones());
        System.out.println("Capacidad de pasajeros: " + recuperado.getCapacidadPasajeros());
        System.out.println("Velocidad máxima: " + recuperado.getVelocidadMaxima());
        System.out.println("Combustible: " + recuperado.getTipoCombustible());
    }

    // Busca un tren no borrado por ID en trenes.dat; null si no existe
    public static Tren buscarTren(int idBuscado) {
        RandomAccessFile fichero = null;

        try {
            fichero = new RandomAccessFile("trenes.dat", "r");

            while (fichero.getFilePointer() < fichero.length()) {
                Tren t = leerTren(fichero);
                if (t != null && !t.isBorrado() && t.getId() == idBuscado) {
                    return t;
                }
            }
        } catch (IOException e) {
            System.out.println("Error al leer trenes.dat: " + e.getMessage());
        } finally {
            try {
                if (fichero != null) {
                    fichero.close();
                }
            } catch (IOException e) {
                System.out.println("Error al cerrar el fichero: " + e.getMessage());
            }
        }

        return null;
    }

    // Opción 5: genera trenes_masivo.xml con 6 fabricantes y 100 trenes
    public static void generarXMLMasivo() {
        Fabricante[] fabricantes = {
            new Fabricante(1, "Siemens Mobility", "Alemania", "Múnich", 1847, 40000, "Alta velocidad"),
            new Fabricante(2, "Alstom", "Francia", "Saint-Ouen", 1928, 80000, "Trenes regionales"),
            new Fabricante(3, "CAF", "España", "Beasain", 1917, 15000, "Cercanías y metro"),
            new Fabricante(4, "Talgo", "España", "Madrid", 1942, 2500, "Alta velocidad"),
            new Fabricante(5, "Stadler Rail", "Suiza", "Bussnang", 1942, 13000, "Trenes regionales"),
            new Fabricante(6, "Hyundai Rotem", "Corea del Sur", "Uiwang", 1999, 3500, "Hidrógeno y alta velocidad")
        };

        String[] prefijos = { "Velaro", "Coradia", "Civity", "Talgo", "FLIRT", "HyRail" };
        String[] combustibles = { "Electrico", "Electrico", "Electrico", "Electrico", "Diesel", "Hidrogeno" };

        // {vagonesMin, vagonesMax, pasajerosPorVagonMin, pasajerosPorVagonMax, velMin, velMax}
        int[][] rangos = {
            { 6, 12, 55, 70, 250, 330 },
            { 3, 8, 60, 80, 140, 220 },
            { 3, 6, 70, 100, 100, 140 },
            { 8, 14, 40, 55, 200, 330 },
            { 2, 5, 50, 80, 120, 160 },
            { 2, 4, 60, 90, 110, 150 }
        };
        int[] cantidades = { 25, 20, 18, 14, 13, 10 };

        Random rnd = new Random(42);

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document documento = builder.newDocument();

            Element raiz = documento.createElement("fabricantes");
            documento.appendChild(raiz);

            int idTren = 1;

            for (int i = 0; i < fabricantes.length; i++) {
                Fabricante f = fabricantes[i];

                Element fab = documento.createElement("fabricante");
                fab.appendChild(crearElemento(documento, "id", String.valueOf(f.getId())));
                fab.appendChild(crearElemento(documento, "nombre", f.getNombre()));
                fab.appendChild(crearElemento(documento, "pais", f.getPais()));
                fab.appendChild(crearElemento(documento, "ciudad", f.getCiudad()));
                fab.appendChild(crearElemento(documento, "anioFundacion", String.valueOf(f.getAnioFundacion())));
                fab.appendChild(crearElemento(documento, "numeroEmpleados", String.valueOf(f.getNumeroEmpleados())));
                fab.appendChild(crearElemento(documento, "especialidad", f.getEspecialidad()));

                Element trenes = documento.createElement("trenes");

                int[] r = rangos[i];
                for (int j = 0; j < cantidades[i]; j++) {
                    int vagones = r[0] + rnd.nextInt(r[1] - r[0] + 1);
                    int capacidad = vagones * (r[2] + rnd.nextInt(r[3] - r[2] + 1));
                    double velocidad = Math.round((r[4] + rnd.nextDouble() * (r[5] - r[4])) * 10) / 10.0;
                    String modelo = prefijos[i] + " " + (100 + rnd.nextInt(900));

                    Element tren = documento.createElement("tren");
                    tren.appendChild(crearElemento(documento, "id", String.valueOf(idTren++)));
                    tren.appendChild(crearElemento(documento, "modelo", modelo));
                    tren.appendChild(crearElemento(documento, "numeroVagones", String.valueOf(vagones)));
                    tren.appendChild(crearElemento(documento, "capacidadPasajeros", String.valueOf(capacidad)));
                    tren.appendChild(crearElemento(documento, "velocidadMaxima", String.valueOf(velocidad)));
                    tren.appendChild(crearElemento(documento, "tipoCombustible", combustibles[i]));

                    trenes.appendChild(tren);
                }

                fab.appendChild(trenes);
                raiz.appendChild(fab);
            }

            guardarDocumento(documento, "trenes_masivo.xml");

            System.out.println("Fichero trenes_masivo.xml generado: 6 fabricantes y 100 trenes.");

        } catch (ParserConfigurationException e) {
            System.out.println("Error al crear el documento XML: " + e.getMessage());
        } catch (TransformerException e) {
            System.out.println("Error al guardar el XML: " + e.getMessage());
        }
    }

    // Opción 6: consultas XPath sobre trenes_masivo.xml
    public static void consultarXPath(Scanner sc) {
        File xml = new File("trenes_masivo.xml");
        if (!xml.exists()) {
            System.out.println("No existe trenes_masivo.xml. Ejecuta antes la opción 5.");
            return;
        }

        try {
            Document documento = cargarDocumento(xml);
            XPath xpath = XPathFactory.newInstance().newXPath();

            System.out.println("\n--- CONSULTAS XPATH ---");
            System.out.println("1. Listar todos los fabricantes");
            System.out.println("2. Buscar fabricante por nombre");
            System.out.println("3. Buscar trenes con velocidad máxima mayor que un valor");
            System.out.println("4. Buscar fabricantes por país");
            System.out.print("Selecciona una opción: ");
            int opcion = sc.nextInt();
            sc.nextLine();

            String consulta;
            switch (opcion) {
                case 1:
                    consulta = "//fabricante";
                    break;

                case 2:
                    System.out.print("Nombre (o parte del nombre): ");
                    String nombre = limpiar(sc.nextLine());
                    consulta = "//fabricante[contains(" + normalizado("nombre") + ", '" + nombre + "')]";
                    break;

                case 3:
                    System.out.print("Velocidad mínima (km/h): ");
                    String velocidad;
                    try {
                        // BigDecimal evita la notación científica, que XPath 1.0 no admite
                        velocidad = new BigDecimal(sc.nextLine().trim().replace(',', '.')).toPlainString();
                    } catch (NumberFormatException e) {
                        System.out.println("Número no válido.");
                        return;
                    }
                    consulta = "//tren[velocidadMaxima>" + velocidad + "]";
                    break;

                case 4:
                    System.out.print("País: ");
                    String pais = limpiar(sc.nextLine());
                    consulta = "//fabricante[contains(" + normalizado("pais") + ", '" + pais + "')]";
                    break;

                default:
                    System.out.println("Opción no válida.");
                    return;
            }

            System.out.println("\nConsulta: " + consulta);
            ejecutarConsulta(xpath, documento, consulta);

        } catch (IOException e) {
            System.out.println("Error al leer el XML: " + e.getMessage());
        } catch (ParserConfigurationException e) {
            System.out.println("Error al crear el parser: " + e.getMessage());
        } catch (SAXException e) {
            System.out.println("Error al interpretar el XML: " + e.getMessage());
        }
    }

    // Expresión XPath: minúsculas y sin acentos ni ñ
    private static String normalizado(String campo) {
        // translate() cambia cada carácter de la 2ª lista por el de la misma posición en la 3ª
        return "translate(" + campo + ", 'ABCDEFGHIJKLMNOPQRSTUVWXYZÁÉÍÓÚÑáéíóúñ', 'abcdefghijklmnopqrstuvwxyzaeiounaeioun')";
    }

    // Lo mismo para el texto del usuario, en Java
    private static String limpiar(String texto) {
        String t = Normalizer.normalize(texto.trim().toLowerCase(), Normalizer.Form.NFD);
        return t.replaceAll("\\p{M}", "")
                .replace("ñ", "n")
                .replace("'", "").replace("\"", "");
    }

    // Ejecuta la consulta y muestra los nodos resultantes
    private static void ejecutarConsulta(XPath xpath, Document documento, String consulta) {
        try {
            NodeList resultados = (NodeList) xpath.evaluate(consulta, documento, XPathConstants.NODESET);

            if (resultados.getLength() == 0) {
                System.out.println("Sin resultados.");
                return;
            }

            for (int i = 0; i < resultados.getLength(); i++) {
                mostrarNodo(resultados.item(i));
            }
            System.out.println("Total: " + resultados.getLength() + " resultado(s).");

        } catch (XPathExpressionException e) {
            System.out.println("Consulta XPath no válida: " + e.getMessage());
        }
    }

    // Muestra los hijos simples de un nodo, sin la lista anidada de trenes
    private static void mostrarNodo(Node nodo) {
        NodeList hijos = nodo.getChildNodes();
        StringBuilder sb = new StringBuilder("- ");

        for (int i = 0; i < hijos.getLength(); i++) {
            Node h = hijos.item(i);
            if (h.getNodeType() == Node.ELEMENT_NODE && !h.getNodeName().equals("trenes")) {
                sb.append(h.getNodeName()).append("=").append(h.getTextContent()).append("  ");
            }
        }
        System.out.println(sb.toString().trim());
    }

    // Opción 7a: aplica trenes.xsl a trenes_masivo.xml y genera trenes.html
    public static void generarHtml() {
        File xml = new File("trenes_masivo.xml");
        File xsl = new File("trenes.xsl");

        if (!xml.exists()) {
            System.out.println("No existe trenes_masivo.xml. Ejecuta antes la opción 5.");
            return;
        }
        if (!xsl.exists()) {
            System.out.println("No existe la hoja de estilos trenes.xsl.");
            return;
        }

        try {
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer(new StreamSource(xsl));
            transformer.transform(new StreamSource(xml), new StreamResult(new File("trenes.html")));

            System.out.println("Fichero trenes.html generado correctamente.");

        } catch (TransformerException e) {
            System.out.println("Error en la transformación XSLT: " + e.getMessage());
        }
    }

    // Opción 7b: transforma el XML a XSL-FO y Apache FOP genera trenes.pdf
    public static void generarPdf() {
        File xml = new File("trenes_masivo.xml");
        File xsl = new File("trenes_fo.xsl");

        if (!xml.exists()) {
            System.out.println("No existe trenes_masivo.xml. Ejecuta antes la opción 5.");
            return;
        }
        if (!xsl.exists()) {
            System.out.println("No existe la hoja de estilos trenes_fo.xsl.");
            return;
        }

        OutputStream salida = null;

        try {
            FopFactory fopFactory = FopFactory.newInstance(new File(".").toURI());
            FOUserAgent agente = fopFactory.newFOUserAgent();

            salida = new BufferedOutputStream(new FileOutputStream("trenes.pdf"));
            Fop fop = fopFactory.newFop(MimeConstants.MIME_PDF, agente, salida);

            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer(new StreamSource(xsl));

            // La salida del XSLT se envía directamente al manejador de FOP
            transformer.transform(new StreamSource(xml), new SAXResult(fop.getDefaultHandler()));

            System.out.println("Fichero trenes.pdf generado correctamente.");

        } catch (FOPException e) {
            System.out.println("Error de Apache FOP: " + e.getMessage());
        } catch (TransformerException e) {
            System.out.println("Error en la transformación XSLT: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Error al escribir el PDF: " + e.getMessage());
        } finally {
            try {
                if (salida != null) {
                    salida.close();
                }
            } catch (IOException e) {
                System.out.println("Error al cerrar el PDF: " + e.getMessage());
            }
        }
    }
}