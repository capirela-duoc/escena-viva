package cl.duoc.escenaviva.controller;

import cl.duoc.escenaviva.dao.CompaniaJdbcDAO;
import cl.duoc.escenaviva.dao.EncargoJdbcDAO;
import cl.duoc.escenaviva.model.CompaniaTeatral;
import cl.duoc.escenaviva.model.EncargoEscenografia;
import cl.duoc.escenaviva.model.EncargoPanel;
import cl.duoc.escenaviva.model.EncargoUtileria;
import cl.duoc.escenaviva.model.Estado;
import cl.duoc.escenaviva.repository.CompaniaRepository;
import cl.duoc.escenaviva.repository.EncargoRepository;
import cl.duoc.escenaviva.view.components.Alertas;
import cl.duoc.escenaviva.view.components.Iconos;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Formulario para registrar (RF1) o editar (RF4) un encargo.
 * Las validaciones de cada dato están en el modelo (C7): aquí solo se
 * captura la IllegalArgumentException y se muestra su mensaje.
 */
public class FormularioController {

    private static final NumberFormat FORMATO_NUMERO =
            NumberFormat.getIntegerInstance(Locale.of("es", "CL"));
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    @FXML private Hyperlink lnkVolver;
    @FXML private Label lblTitulo;
    @FXML private Label lblSubtitulo;
    @FXML private Label lblEstadoBadge;

    @FXML private ComboBox<CompaniaTeatral> cmbCompania;
    @FXML private ToggleButton btnNuevaCompania;
    @FXML private HBox boxNuevaCompania;
    @FXML private TextField txtCodigoCompania;
    @FXML private TextField txtNombreCompania;

    @FXML private HBox boxCodigo;
    @FXML private StackPane iconoCodigo;
    @FXML private TextField txtCodigo;
    @FXML private Label lblAyudaCodigo;
    @FXML private StackPane iconoFecha;
    @FXML private TextField txtFecha;
    @FXML private TextArea txtDescripcion;

    @FXML private VBox boxEstadoInicial;
    @FXML private VBox boxEstadoEditar;
    @FXML private ComboBox<Estado> cmbEstado;

    @FXML private ToggleGroup grupoTipo;
    @FXML private ToggleButton tgPanel;
    @FXML private ToggleButton tgUtileria;
    @FXML private VBox boxPanel;
    @FXML private Label lblTituloPanel;
    @FXML private TextField txtAncho;
    @FXML private TextField txtAlto;
    @FXML private ComboBox<String> cmbMaterial;
    @FXML private VBox boxUtileria;
    @FXML private Label lblTituloUtileria;
    @FXML private TextField txtObjetos;
    @FXML private ComboBox<String> cmbDetalle;

    @FXML private Label lblValor;
    @FXML private Label lblError;
    @FXML private Button btnGuardar;

    private final EncargoRepository encargoRepository =
            new EncargoRepository(new EncargoJdbcDAO());
    private final CompaniaRepository companiaRepository =
            new CompaniaRepository(new CompaniaJdbcDAO());

    /** null = registrando uno nuevo; distinto de null = editando ese encargo. */
    private EncargoEscenografia encargoEnEdicion;

    @FXML
    private void initialize() {
        cargarRepositorios();
        configurarIconos();

        // Listas cerradas (C7)
        cmbCompania.getItems().setAll(companiaRepository.listar());
        cmbMaterial.getItems().addAll("Cartón", "Madera", "Espuma");
        cmbDetalle.getItems().addAll("Simple", "Medio", "Complejo");

        // Datos de un encargo nuevo
        txtCodigo.setText(siguienteCodigo());
        txtFecha.setText(LocalDate.now().format(FORMATO_FECHA));
        mostrarBadgeEstado(Estado.REGISTRADO);

        // RF6: al elegir el tipo, solo quedan habilitados sus datos propios
        grupoTipo.selectedToggleProperty().addListener((observable, anterior, actual) -> {
            if (actual == null) {
                anterior.setSelected(true);   // evita que quede sin tipo
                return;
            }
            actualizarTipo();
        });
        tgPanel.setSelected(true);
        actualizarTipo();

        // RF1: "Nueva" muestra los campos para registrar la compañía en ese momento
        btnNuevaCompania.selectedProperty().addListener((observable, anterior, nueva) -> {
            boxNuevaCompania.setVisible(nueva);
            boxNuevaCompania.setManaged(nueva);
            cmbCompania.setDisable(nueva);
        });

        // Valor estimado en vivo
        txtAncho.textProperty().addListener((observable, anterior, nuevo) -> actualizarValor());
        txtAlto.textProperty().addListener((observable, anterior, nuevo) -> actualizarValor());
        txtObjetos.textProperty().addListener((observable, anterior, nuevo) -> actualizarValor());
        cmbMaterial.valueProperty().addListener((observable, anterior, nuevo) -> actualizarValor());
        cmbDetalle.valueProperty().addListener((observable, anterior, nuevo) -> actualizarValor());
        cmbEstado.valueProperty().addListener((observable, anterior, nuevo) -> mostrarBadgeEstado(nuevo));
    }

    private void cargarRepositorios() {
        try {
            encargoRepository.cargar();
            companiaRepository.cargar();
        } catch (SQLException e) {
            mostrarError("No fue posible cargar los datos desde la base de datos.", e.getMessage());
        }
    }

    private void configurarIconos() {
        lnkVolver.setGraphic(Iconos.crear(Iconos.FLECHA_IZQ, 0.7));
        btnNuevaCompania.setGraphic(Iconos.crear(Iconos.MAS, 0.7));
        btnGuardar.setGraphic(Iconos.crear(Iconos.FLECHA_DER, 0.7));
        btnGuardar.setContentDisplay(ContentDisplay.RIGHT);
        iconoFecha.getChildren().setAll(Iconos.crear(Iconos.CALENDARIO, 0.7));
    }

    // ---------------------------------------------------------------
    //  RF4: cargar un encargo para editarlo (lo llama el Navegador)
    // ---------------------------------------------------------------

    public void cargarEncargo(EncargoEscenografia encargo) {
        encargoEnEdicion = encargo;

        lblTitulo.setText("Editar Encargo " + encargo.getCodigo());
        lblSubtitulo.setText("Modifica los datos y guarda para actualizar la tabla");

        // C5: el código no se puede modificar
        txtCodigo.setText(encargo.getCodigo());
        txtCodigo.setEditable(false);
        txtCodigo.setFocusTraversable(false);
        boxCodigo.getStyleClass().add("campo-bloqueado");
        iconoCodigo.getChildren().setAll(Iconos.crear(Iconos.CANDADO, 0.65));
        lblAyudaCodigo.setText("El identificador no se puede modificar.");

        txtFecha.setText(encargo.getFechaRegistro().format(FORMATO_FECHA));
        txtDescripcion.setText(encargo.getDescripcion());
        seleccionarCompania(encargo.getCompania());

        // Al editar sí se puede cambiar el estado, pero solo al siguiente (R1)
        boxEstadoInicial.setVisible(false);
        boxEstadoInicial.setManaged(false);
        boxEstadoEditar.setVisible(true);
        boxEstadoEditar.setManaged(true);
        cmbEstado.getItems().setAll(encargo.getEstado());
        if (encargo.getEstado() != Estado.CERRADO) {
            cmbEstado.getItems().add(encargo.getEstado().siguiente());
        }
        cmbEstado.setValue(encargo.getEstado());

        // El tipo no cambia al editar
        if (encargo instanceof EncargoPanel panel) {
            tgPanel.setSelected(true);
            txtAncho.setText(formatearDecimal(panel.getAncho()));
            txtAlto.setText(formatearDecimal(panel.getAlto()));
            cmbMaterial.setValue(textoMaterial(panel.getMaterial()));
        } else if (encargo instanceof EncargoUtileria utileria) {
            tgUtileria.setSelected(true);
            txtObjetos.setText(String.valueOf(utileria.getObjetos()));
            cmbDetalle.setValue(textoDetalle(utileria.getDetalle()));
        }
        tgPanel.setDisable(true);
        tgUtileria.setDisable(true);

        actualizarValor();
    }

    private void seleccionarCompania(CompaniaTeatral compania) {
        for (CompaniaTeatral opcion : cmbCompania.getItems()) {
            if (opcion.getCodigo().equalsIgnoreCase(compania.getCodigo())) {
                cmbCompania.setValue(opcion);
                return;
            }
        }
    }

    // ---------------------------------------------------------------
    //  Guardar y cancelar
    // ---------------------------------------------------------------

    @FXML
    private void onGuardar() {
        ocultarError();

        try {
            CompaniaTeatral compania = obtenerCompania();

            // Al crear el objeto, el modelo valida cada dato (C5, C7)
            EncargoEscenografia encargo = construirEncargo(compania);

            if (btnNuevaCompania.isSelected()) {
                companiaRepository.agregar(compania);
                // Desde ahora queda como compañía existente
                cmbCompania.getItems().add(compania);
                cmbCompania.setValue(compania);
                btnNuevaCompania.setSelected(false);
            }

            if (encargoEnEdicion == null) {
                encargoRepository.agregar(encargo);      // RF1
            } else {
                encargoRepository.actualizar(encargo);   // RF4
            }

            Navegador.irAEncargos();

        } catch (IllegalArgumentException e) {
            mostrarErrorValidacion(e.getMessage());   // validaciones del modelo y reglas del repository

        } catch (SQLException e) {
            mostrarError("No fue posible guardar el encargo.", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        Navegador.irAEncargos();
    }

    /** La compañía elegida en la lista, o una nueva con los datos escritos. */
    private CompaniaTeatral obtenerCompania() {
        if (btnNuevaCompania.isSelected()) {
            return new CompaniaTeatral(txtCodigoCompania.getText().trim(),
                    txtNombreCompania.getText().trim());
        }

        if (cmbCompania.getValue() == null) {
            throw new IllegalArgumentException(
                    "Selecciona una compañía teatral o registra una nueva con el botón Nueva.");
        }
        return cmbCompania.getValue();
    }

    /**
     * Crea un EncargoPanel o un EncargoUtileria con los datos del formulario.
     * Al registrar usa el constructor del formulario (fecha de hoy y estado Registrado).
     * Al editar usa el constructor de la BD, para conservar la fecha y aplicar el estado elegido.
     */
    private EncargoEscenografia construirEncargo(CompaniaTeatral compania) {
        String codigo = txtCodigo.getText().trim().toUpperCase();
        String descripcion = txtDescripcion.getText();

        if (tgPanel.isSelected()) {
            float ancho = leerDecimal(txtAncho, "El ancho");
            float alto = leerDecimal(txtAlto, "El alto");
            String material = claveMaterial(cmbMaterial.getValue());

            if (encargoEnEdicion == null) {
                return new EncargoPanel(codigo, descripcion, compania, ancho, alto, material);
            }
            return new EncargoPanel(codigo, descripcion, encargoEnEdicion.getFechaRegistro(),
                    cmbEstado.getValue(), compania, ancho, alto, material);
        }

        int objetos = leerEntero(txtObjetos, "La cantidad de objetos");
        String detalle = cmbDetalle.getValue();

        if (encargoEnEdicion == null) {
            return new EncargoUtileria(codigo, descripcion, compania, objetos, detalle);
        }
        return new EncargoUtileria(codigo, descripcion, encargoEnEdicion.getFechaRegistro(),
                cmbEstado.getValue(), compania, objetos, detalle);
    }

    // ---------------------------------------------------------------
    //  RF6 y valor estimado
    // ---------------------------------------------------------------

    private void actualizarTipo() {
        boolean esPanel = tgPanel.isSelected();

        boxPanel.setDisable(!esPanel);
        boxUtileria.setDisable(esPanel);
        lblTituloPanel.setText(esPanel ? "Datos de Panel" : "Datos de Panel (no aplica)");
        lblTituloUtileria.setText(esPanel ? "Datos de Utilería (no aplica)" : "Datos de Utilería");

        actualizarValor();
    }

    /**
     * Muestra el valor en vivo. Crea un encargo temporal con los datos escritos
     * y le pide calcularValor(): cada tipo aplica su propia regla (polimorfismo, C2).
     */
    private void actualizarValor() {
        try {
            CompaniaTeatral temporal = new CompaniaTeatral("TMP", "Temporal");
            EncargoEscenografia encargo;

            if (tgPanel.isSelected()) {
                encargo = new EncargoPanel("ESC-0000", "Temporal", temporal,
                        leerDecimal(txtAncho, "El ancho"), leerDecimal(txtAlto, "El alto"),
                        claveMaterial(cmbMaterial.getValue()));
            } else {
                encargo = new EncargoUtileria("ESC-0000", "Temporal", temporal,
                        leerEntero(txtObjetos, "La cantidad de objetos"), cmbDetalle.getValue());
            }

            // R4: el descuento depende de la compañía y se ve en la tabla
            lblValor.setText("Valor Estimado (sin descuento): $"
                    + FORMATO_NUMERO.format(encargo.calcularValor()));

        } catch (IllegalArgumentException e) {
            lblValor.setText("Valor Estimado: -");   // aún faltan datos o hay alguno inválido
        }
    }

    // ---------------------------------------------------------------
    //  Conversión de datos
    // ---------------------------------------------------------------

    /** Acepta "1,5" y "1.5". */
    private float leerDecimal(TextField campo, String nombre) {
        String texto = campo.getText().trim().replace(',', '.');
        if (texto.isEmpty()) {
            throw new IllegalArgumentException(nombre + " es obligatorio.");
        }
        try {
            return Float.parseFloat(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + " debe ser un número, por ejemplo 1,5.");
        }
    }

    private int leerEntero(TextField campo, String nombre) {
        String texto = campo.getText().trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException(nombre + " es obligatoria.");
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + " debe ser un número entero.");
        }
    }

    /** "Cartón" -> "carton": el modelo no acepta la tilde. */
    private String claveMaterial(String texto) {
        if (texto == null) {
            return null;
        }
        return texto.replace("ó", "o");
    }

    /** "CARTON" -> "Cartón", "MADERA" -> "Madera" */
    private String textoMaterial(String clave) {
        if ("CARTON".equals(clave)) {
            return "Cartón";
        }
        return clave.charAt(0) + clave.substring(1).toLowerCase();
    }

    /** "COMPLEJO" -> "Complejo" */
    private String textoDetalle(String clave) {
        return clave.charAt(0) + clave.substring(1).toLowerCase();
    }

    private String formatearDecimal(float valor) {
        return String.valueOf(valor).replace('.', ',');
    }

    /** Propone el siguiente código libre, por ejemplo ESC-0007. Se puede cambiar. */
    private String siguienteCodigo() {
        int mayor = 0;
        for (EncargoEscenografia encargo : encargoRepository.listar()) {
            int numero = Integer.parseInt(encargo.getCodigo().substring(4));
            if (numero > mayor) {
                mayor = numero;
            }
        }
        return String.format("ESC-%04d", mayor + 1);
    }

    // ---------------------------------------------------------------
    //  Mensajes
    // ---------------------------------------------------------------

    private void mostrarBadgeEstado(Estado estado) {
        if (estado == null) {
            return;
        }
        lblEstadoBadge.setText("Estado: " + estado);
        lblEstadoBadge.getStyleClass().setAll("label", "badge", "badge-" + estado.name().toLowerCase());
    }

    private void mostrarErrorValidacion(String mensaje) {
        lblError.setText(mensaje);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    private void ocultarError() {
        lblError.setText("");
        lblError.setVisible(false);
        lblError.setManaged(false);
    }

    private void mostrarError(String mensaje, String detalle) {
        Alertas.crear(Alert.AlertType.ERROR, mensaje, detalle).showAndWait();
    }
}
