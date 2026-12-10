package cl.duoc.escenaviva.controller;

import cl.duoc.escenaviva.dao.EncargoJdbcDAO;
import cl.duoc.escenaviva.model.EncargoEscenografia;
import cl.duoc.escenaviva.model.EncargoPanel;
import cl.duoc.escenaviva.model.EncargoUtileria;
import cl.duoc.escenaviva.model.Estado;
import cl.duoc.escenaviva.repository.EncargoRepository;
import cl.duoc.escenaviva.view.components.Alertas;
import cl.duoc.escenaviva.view.components.CeldaAcciones;
import cl.duoc.escenaviva.view.components.CeldaEstado;
import cl.duoc.escenaviva.view.components.FilaEstado;
import cl.duoc.escenaviva.view.components.Iconos;
import cl.duoc.escenaviva.view.components.TarjetaIndicador;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Vista principal: indicadores, búsqueda, filtro y tabla de encargos.
 * Solo habla con el repository, nunca directo con el DAO.
 */
public class PrincipalController {

    private static final Locale CHILE = Locale.of("es", "CL");
    private static final NumberFormat FORMATO_NUMERO = NumberFormat.getIntegerInstance(CHILE);
    private static final String TODOS = "Todos";

    @FXML private TarjetaIndicador indTotal;
    @FXML private TarjetaIndicador indSuma;
    @FXML private TarjetaIndicador indCompanias;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private Button btnNuevo;
    @FXML private TableView<EncargoEscenografia> tblEncargos;
    @FXML private TableColumn<EncargoEscenografia, String> colCodigo;
    @FXML private TableColumn<EncargoEscenografia, String> colTipo;
    @FXML private TableColumn<EncargoEscenografia, String> colCompania;
    @FXML private TableColumn<EncargoEscenografia, String> colDetalle;
    @FXML private TableColumn<EncargoEscenografia, String> colValor;
    @FXML private TableColumn<EncargoEscenografia, Estado> colEstado;
    @FXML private TableColumn<EncargoEscenografia, Void> colAcciones;
    @FXML private Label lblPie;

    private final EncargoRepository encargoRepository =
            new EncargoRepository(new EncargoJdbcDAO());

    @FXML
    private void initialize() {
        btnNuevo.setGraphic(Iconos.crear(Iconos.MAS, 0.7));
        configurarColumnas();

        // I3: filtro por tipo
        cmbFiltroTipo.getItems().addAll(TODOS, "Panel", "Utilería");
        cmbFiltroTipo.setValue(TODOS);

        // RF3: cada vez que cambia el texto o el filtro, se vuelve a filtrar la tabla
        txtBuscar.textProperty().addListener((observable, anterior, nuevo) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((observable, anterior, nuevo) -> aplicarFiltros());

        cargarDatos();
    }

    // ---------------------------------------------------------------
    //  Tabla (RF2)
    // ---------------------------------------------------------------

    private void configurarColumnas() {
        // Cada columna ocupa un porcentaje del ancho de la tabla
        ajustarAncho(colCodigo, 0.10);
        ajustarAncho(colTipo, 0.09);
        ajustarAncho(colCompania, 0.20);
        ajustarAncho(colDetalle, 0.21);
        ajustarAncho(colValor, 0.13);
        ajustarAncho(colEstado, 0.14);
        ajustarAncho(colAcciones, 0.11);

        colCodigo.setCellValueFactory(celda ->
                new ReadOnlyStringWrapper(celda.getValue().getCodigo()));

        colTipo.setCellValueFactory(celda ->
                new ReadOnlyStringWrapper(celda.getValue().getTipo()));

        colCompania.setCellValueFactory(celda ->
                new ReadOnlyStringWrapper(celda.getValue().getCompania().getNombre()));

        colDetalle.setCellValueFactory(celda ->
                new ReadOnlyStringWrapper(describir(celda.getValue())));

        // C2: cada tipo calcula su valor con su propia regla (polimorfismo)
        // R4: calcularValorFinal() aplica el 10 % si la compañía tiene 3 o más encargos
        colValor.setCellValueFactory(celda ->
                new ReadOnlyStringWrapper(formatearPesos(
                        encargoRepository.calcularValorFinal(celda.getValue()))));

        colEstado.setCellValueFactory(celda ->
                new ReadOnlyObjectWrapper<>(celda.getValue().getEstado()));
        colEstado.setCellFactory(columna -> new CeldaEstado<>());

        // RF4 y RF5: botones lápiz y basurero de cada fila
        colAcciones.setCellFactory(columna -> new CeldaAcciones<>(this::editar, this::eliminar));

        // I2: cada fila tiene un estilo distinto según el estado del encargo
        tblEncargos.setRowFactory(tabla -> new FilaEstado());
    }

    private void ajustarAncho(TableColumn<EncargoEscenografia, ?> columna, double porcentaje) {
        columna.prefWidthProperty().bind(tblEncargos.widthProperty().subtract(4).multiply(porcentaje));
    }

    /** Texto de "Especificaciones": distinto según el tipo de encargo. */
    private String describir(EncargoEscenografia encargo) {
        if (encargo instanceof EncargoPanel panel) {
            return String.format(CHILE, "%.1f m × %.1f m, %s",
                    panel.getAncho(), panel.getAlto(), capitalizar(panel.getMaterial()));
        }

        EncargoUtileria utileria = (EncargoUtileria) encargo;
        return utileria.getObjetos() + " objetos, " + capitalizar(utileria.getDetalle());
    }

    // ---------------------------------------------------------------
    //  Datos, búsqueda e indicadores
    // ---------------------------------------------------------------

    private void cargarDatos() {
        try {
            encargoRepository.cargar();
        } catch (SQLException e) {
            mostrarError("No fue posible cargar los encargos desde la base de datos.", e.getMessage());
        }

        aplicarFiltros();
        actualizarIndicadores();
    }

    /** RF3 + I3: búsqueda por código o compañía, combinada con el filtro por tipo. */
    private void aplicarFiltros() {
        List<EncargoEscenografia> encontrados = encargoRepository.buscar(txtBuscar.getText());
        String tipo = cmbFiltroTipo.getValue();

        List<EncargoEscenografia> visibles = new ArrayList<>();
        for (EncargoEscenografia encargo : encontrados) {
            if (tipo == null || TODOS.equals(tipo) || encargo.getTipo().equals(tipo)) {
                visibles.add(encargo);
            }
        }

        tblEncargos.setItems(FXCollections.observableArrayList(visibles));
        lblPie.setText("Mostrando " + visibles.size() + " de "
                + encargoRepository.listar().size() + " encargos");
    }

    /** I4: cantidad de encargos, suma de sus valores y compañías con encargos. */
    private void actualizarIndicadores() {
        List<EncargoEscenografia> todos = encargoRepository.listar();

        int suma = 0;
        List<String> companias = new ArrayList<>();

        for (EncargoEscenografia encargo : todos) {
            suma += encargoRepository.calcularValorFinal(encargo);   // R4

            String codigoCompania = encargo.getCompania().getCodigo();
            if (!companias.contains(codigoCompania)) {
                companias.add(codigoCompania);
            }
        }

        indTotal.setValor(String.valueOf(todos.size()));
        indSuma.setValor(formatearPesos(suma));
        indCompanias.setValor(String.valueOf(companias.size()));
    }

    // ---------------------------------------------------------------
    //  Acciones
    // ---------------------------------------------------------------

    @FXML
    private void onNuevo() {
        Navegador.irAFormulario(null);
    }

    /** RF4: abre el formulario con los datos del encargo cargados. */
    private void editar(EncargoEscenografia encargo) {
        // R1: un encargo Cerrado no se puede editar, así que ni siquiera se abre el formulario
        if (encargo.getEstado() == Estado.CERRADO) {
            Alertas.crear(Alert.AlertType.WARNING, "No se puede editar",
                    "El encargo " + encargo.getCodigo()
                            + " está en estado Cerrado y ya no puede modificarse.").showAndWait();
            return;
        }
        Navegador.irAFormulario(encargo);
    }

    /** RF5: elimina el encargo después de pedir confirmación. */
    private void eliminar(EncargoEscenografia encargo) {
        Alert confirmacion = Alertas.crear(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el encargo " + encargo.getCodigo() + "?",
                encargo.getTipo() + " de " + encargo.getCompania().getNombre()
                        + ". Esta acción no se puede deshacer.");
        confirmacion.setTitle("Eliminar encargo");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            encargoRepository.eliminar(encargo.getCodigo());
            aplicarFiltros();
            actualizarIndicadores();

        } catch (IllegalArgumentException e) {
            // Reglas de negocio, por ejemplo R1: un encargo Cerrado no se elimina
            Alertas.crear(Alert.AlertType.WARNING, "No se pudo eliminar", e.getMessage()).showAndWait();

        } catch (SQLException e) {
            mostrarError("No fue posible eliminar el encargo.", e.getMessage());
        }
    }

    // ---------------------------------------------------------------
    //  Utilidades
    // ---------------------------------------------------------------

    private String formatearPesos(int valor) {
        return "$" + FORMATO_NUMERO.format(valor);
    }

    /** "MADERA" -> "Madera", "CARTON" -> "Cartón" */
    private String capitalizar(String texto) {
        if ("CARTON".equals(texto)) {
            return "Cartón";
        }
        return texto.charAt(0) + texto.substring(1).toLowerCase();
    }

    private void mostrarError(String mensaje, String detalle) {
        Alertas.crear(Alert.AlertType.ERROR, mensaje, detalle).showAndWait();
    }
}