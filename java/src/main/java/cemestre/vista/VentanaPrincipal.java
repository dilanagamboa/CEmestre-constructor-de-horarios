package cemestre.vista;

import cemestre.carga.CargadorCombinaciones;
import cemestre.carga.CatalogosPredeterminados;
import cemestre.carga.ErrorCarga;
import cemestre.modelo.Combinacion;
import cemestre.orden.CriterioOrden;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.Icon;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * ventana principal: menú de archivo, lista filtrable y ordenable, horario
 * semanal, leyenda de cursos y panel de detalle.
 */
public final class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    // filtro y criterio elegidos, y los componentes de la ventana. los campos
    // transient no forman parte de la serialización de swing
    private final transient ModeloVista modelo = new ModeloVista();
    private final DefaultListModel<Combinacion> combinaciones = new DefaultListModel<>();
    private final JList<Combinacion> lista = new JList<>(combinaciones);
    private final PanelHorarioSemanal horario = new PanelHorarioSemanal();
    private final PanelLeyenda leyenda = new PanelLeyenda();
    private final PanelDetalle detalle = new PanelDetalle();
    private final JComboBox<CriterioOrden> selectorCriterio = new JComboBox<>();
    private final JComboBox<FiltroCombinaciones> selectorFiltro =
            new JComboBox<>(FiltroCombinaciones.values());
    private final JLabel estadoCarga = new JLabel("Sin datos cargados");
    private final transient CargadorCombinaciones cargador = new CargadorCombinaciones();
    private final transient List<Path> catalogoPaths = new ArrayList<>();

    // archivos de la última carga, se reutilizan al recargar
    private transient Path resultadosPath;
    private JMenuItem abrirResultadosItem;
    private JMenuItem abrirCatalogoItem;
    private JMenuItem recargarItem;

    public VentanaPrincipal() {
        super("CEmestre - Constructor de horarios");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        // encabezado arriba, lista, horario y leyenda al centro, detalle abajo
        setJMenuBar(menuArchivo());
        configurarSelectores();

        add(encabezado(), BorderLayout.NORTH);
        add(centro(), BorderLayout.CENTER);
        add(detalle, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    /** carga pedida por argumentos de línea de comandos o por la interfaz */
    public void cargarDesde(Path resultados, List<Path> catalogos) {
        resultadosPath = resultados;
        catalogoPaths.clear();
        if (catalogos.isEmpty()) {
            catalogoPaths.addAll(CatalogosPredeterminados.buscar());
        } else {
            catalogoPaths.addAll(catalogos);
        }
        if (catalogoPaths.isEmpty()) {
            estadoCarga.setText("Falta el catálogo de C");
            mostrarError("No se indicó ningún catálogo de C para cruzar los cursos.");
            return;
        }
        cargarEnSegundoPlano();
    }

    /** reemplaza las combinaciones y refresca la lista con el filtro y el criterio actuales */
    public void mostrarCombinaciones(List<Combinacion> nuevas) {
        modelo.setCombinaciones(nuevas);
        refrescarLista();
    }

    // cambiar criterio o filtro solo actualiza el modelo de la vista y refresca la lista
    private void configurarSelectores() {
        for (CriterioOrden criterio : modelo.criteriosDisponibles()) {
            selectorCriterio.addItem(criterio);
        }
        selectorCriterio.setSelectedItem(modelo.criterio());
        selectorCriterio.setRenderer(new RenderCriterio());
        selectorCriterio.addActionListener(evento -> {
            Object elegido = selectorCriterio.getSelectedItem();
            if (elegido instanceof CriterioOrden criterio) {
                modelo.setCriterio(criterio);
                refrescarLista();
            }
        });

        selectorFiltro.setSelectedItem(modelo.filtro());
        selectorFiltro.setRenderer(new RenderFiltro());
        selectorFiltro.addActionListener(evento -> {
            Object elegido = selectorFiltro.getSelectedItem();
            if (elegido instanceof FiltroCombinaciones filtro) {
                modelo.setFiltro(filtro);
                refrescarLista();
            }
        });
    }

    // menú Archivo: abrir resultados, abrir catálogos, recargar y salir
    private JMenuBar menuArchivo() {
        abrirResultadosItem = new JMenuItem("Abrir resultados de Prolog...");
        abrirResultadosItem.addActionListener(evento -> abrirResultados());
        abrirCatalogoItem = new JMenuItem("Abrir catálogo de C...");
        abrirCatalogoItem.addActionListener(evento -> abrirCatalogo());
        recargarItem = new JMenuItem("Recargar");
        recargarItem.addActionListener(evento -> recargar());
        JMenuItem salirItem = new JMenuItem("Salir");
        salirItem.addActionListener(evento -> dispose());

        JMenu archivo = new JMenu("Archivo");
        archivo.add(abrirResultadosItem);
        archivo.add(abrirCatalogoItem);
        archivo.addSeparator();
        archivo.add(recargarItem);
        archivo.addSeparator();
        archivo.add(salirItem);

        JMenuBar barra = new JMenuBar();
        barra.add(archivo);
        return barra;
    }

    // lista a la izquierda, horario al centro y leyenda a la derecha
    private JComponent centro() {
        JPanel centro = new JPanel(new BorderLayout());
        centro.add(panelLista(), BorderLayout.WEST);
        centro.add(horario, BorderLayout.CENTER);
        centro.add(leyenda, BorderLayout.EAST);
        return centro;
    }

    private JComponent panelLista() {
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setFont(Tema.NORMAL);
        lista.setCellRenderer(new RenderCombinacion());
        // al elegir una combinación se actualizan el horario, la leyenda y el detalle
        lista.addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                mostrarSeleccion();
            }
        });

        JLabel titulo = new JLabel("Combinaciones");
        titulo.setFont(Tema.ENCABEZADO);
        titulo.setForeground(Tema.AZUL_TEC);
        titulo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, Tema.AZUL_TEC),
                BorderFactory.createEmptyBorder(8, 8, 6, 8)));

        JPanel selectores = new JPanel(new GridLayout(0, 1, 4, 4));
        selectores.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        selectores.add(etiqueta("Ordenar por"));
        selectores.add(selectorCriterio);
        selectores.add(etiqueta("Mostrar"));
        selectores.add(selectorFiltro);

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.add(titulo, BorderLayout.NORTH);
        cabecera.add(selectores, BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(cabecera, BorderLayout.NORTH);
        panel.add(new JScrollPane(lista), BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(360, 0));
        return panel;
    }

    private static JLabel etiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(Tema.NEGRITA);
        etiqueta.setForeground(Tema.TEXTO);
        return etiqueta;
    }

    // barra azul con franja roja inferior, como el encabezado del tec-digital
    private JComponent encabezado() {
        JLabel titulo = new JLabel("CEmestre · Sistema de horarios");
        titulo.setFont(Tema.TITULO);
        titulo.setForeground(Color.WHITE);
        estadoCarga.setFont(Tema.NORMAL);
        estadoCarga.setForeground(Color.WHITE);

        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Tema.AZUL_TEC);
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 4, 0, Tema.ROJO_TEC),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        barra.add(titulo, BorderLayout.WEST);
        barra.add(estadoCarga, BorderLayout.EAST);
        return barra;
    }

    // rehace la lista y conserva la selección si sigue visible, si no elige la primera
    private void refrescarLista() {
        Combinacion seleccionada = lista.getSelectedValue();
        int id = seleccionada == null ? -1 : seleccionada.id();
        List<Combinacion> visibles = modelo.visibles();

        combinaciones.clear();
        combinaciones.addAll(visibles);
        if (visibles.isEmpty()) {
            mostrarSeleccion();
            return;
        }
        int indice = 0;
        for (int i = 0; i < visibles.size(); i++) {
            if (visibles.get(i).id() == id) {
                indice = i;
                break;
            }
        }
        lista.setSelectedIndex(indice);
    }

    // pasa la combinación elegida a los tres paneles o los limpia si no hay ninguna
    private void mostrarSeleccion() {
        Combinacion elegida = lista.getSelectedValue();
        if (elegida == null) {
            horario.limpiar();
            leyenda.limpiar();
            detalle.limpiar();
        } else {
            horario.mostrar(elegida);
            leyenda.mostrar(elegida);
            detalle.mostrar(elegida);
        }
    }

    private void abrirResultados() {
        JFileChooser selector = selectorDeArchivos("Abrir resultados de Prolog", "jsonl", "json");
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        resultadosPath = selector.getSelectedFile().toPath();
        // sin catálogos elegidos se usan los de c que estén en data
        if (catalogoPaths.isEmpty()) {
            catalogoPaths.addAll(CatalogosPredeterminados.buscar());
        }
        if (catalogoPaths.isEmpty()) {
            estadoCarga.setText("Falta el catálogo de C");
            mostrarAdvertencia("No hay catálogos de C seleccionados. Use Archivo > Abrir catálogo de C...");
            return;
        }
        cargarEnSegundoPlano();
    }

    // se pueden agregar varios catálogos, uno por carrera
    private void abrirCatalogo() {
        JFileChooser selector = selectorDeArchivos("Abrir catálogo de C", "json");
        selector.setMultiSelectionEnabled(true);
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        for (File archivo : selector.getSelectedFiles()) {
            Path ruta = archivo.toPath();
            if (!catalogoPaths.contains(ruta)) {
                catalogoPaths.add(ruta);
            }
        }
        estadoCarga.setText(catalogoPaths.size() + " catálogo(s) de C cargado(s)");
        if (resultadosPath != null) {
            cargarEnSegundoPlano();
        } else {
            mostrarInformacion("Catálogo agregado. Ahora abra los resultados de Prolog.");
        }
    }

    private void recargar() {
        if (resultadosPath == null) {
            mostrarAdvertencia("Todavía no se han abierto los resultados de Prolog.");
            return;
        }
        if (catalogoPaths.isEmpty()) {
            mostrarAdvertencia("Todavía no se han abierto los catálogos de C.");
            return;
        }
        cargarEnSegundoPlano();
    }

    /**
     * lee los archivos con un SwingWorker para que la ventana no se congele.
     * mientras carga, el menú se deshabilita para evitar dos cargas a la vez
     */
    private void cargarEnSegundoPlano() {
        if (resultadosPath == null) {
            return;
        }
        List<Path> catalogos = List.copyOf(catalogoPaths);
        Path resultados = resultadosPath;
        estadoCarga.setText("Cargando " + resultados.getFileName() + "...");
        abrirResultadosItem.setEnabled(false);
        abrirCatalogoItem.setEnabled(false);
        recargarItem.setEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        new SwingWorker<List<Combinacion>, Void>() {
            @Override
            protected List<Combinacion> doInBackground() throws Exception {
                // corre fuera del hilo de eventos de swing
                return cargador.cargar(resultados, catalogos);
            }

            @Override
            protected void done() {
                // de vuelta en el hilo de eventos: se muestran las combinaciones o el error
                setCursor(Cursor.getDefaultCursor());
                abrirResultadosItem.setEnabled(true);
                abrirCatalogoItem.setEnabled(true);
                recargarItem.setEnabled(true);
                try {
                    List<Combinacion> nuevas = get();
                    mostrarCombinaciones(nuevas);
                    estadoCarga.setText(nuevas.size() + " combinaciones · "
                            + modelo.cantidadValidas() + " válidas · "
                            + modelo.cantidadRechazadas() + " rechazadas");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    estadoCarga.setText("Carga interrumpida");
                } catch (ExecutionException e) {
                    estadoCarga.setText("Error al cargar");
                    mostrarError(mensajeDe(e.getCause()));
                }
            }
        }.execute();
    }

    private static JFileChooser selectorDeArchivos(String titulo, String... extensiones) {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle(titulo);
        selector.setAcceptAllFileFilterUsed(true);
        selector.setFileFilter(new FileNameExtensionFilter(titulo, extensiones));
        File datos = new File("data");
        if (datos.isDirectory()) {
            selector.setCurrentDirectory(datos);
        }
        return selector;
    }

    // un ErrorCarga ya trae archivo y línea, otros errores muestran su mensaje
    private static String mensajeDe(Throwable causa) {
        if (causa instanceof ErrorCarga) {
            return causa.getMessage();
        }
        String mensaje = causa.getMessage();
        return mensaje == null || mensaje.isBlank() ? causa.toString() : mensaje;
    }

    private void mostrarError(String mensaje) {
        mostrarDialogo(mensaje, "Error al cargar", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarAdvertencia(String mensaje) {
        mostrarDialogo(mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarInformacion(String mensaje) {
        mostrarDialogo(mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    // sin pantalla, como en las pruebas, el mensaje va a la consola
    private void mostrarDialogo(String mensaje, String titulo, int tipo) {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println(titulo + ": " + mensaje);
        } else {
            JOptionPane.showMessageDialog(this, mensaje, titulo, tipo);
        }
    }

    // los renderizadores muestran el texto legible de cada opción y de cada fila
    private static final class RenderCriterio extends DefaultListCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                      boolean seleccionada, boolean enfoque) {
            String texto = valor instanceof CriterioOrden criterio ? criterio.nombre() : "";
            return super.getListCellRendererComponent(lista, texto, indice, seleccionada, enfoque);
        }
    }

    private static final class RenderFiltro extends DefaultListCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                      boolean seleccionada, boolean enfoque) {
            String texto = valor instanceof FiltroCombinaciones filtro ? filtro.etiqueta() : "";
            return super.getListCellRendererComponent(lista, texto, indice, seleccionada, enfoque);
        }
    }

    // cada fila usa los métodos polimórficos de la combinación, sin instanceof
    private static final class RenderCombinacion extends DefaultListCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                      boolean seleccionada, boolean enfoque) {
            Combinacion combinacion = (Combinacion) valor;
            boolean valida = combinacion.esValida();
            String texto = "<html><b>Combinación " + combinacion.id() + " · "
                    + Html.escapar(combinacion.estado()) + "</b><br>"
                    + combinacion.creditosTotales() + " créditos · "
                    + combinacion.metricas().dias() + " días · "
                    + combinacion.metricas().minutosHueco() + " min de huecos";
            if (!valida) {
                texto += "<br><font color='#B00020'>" + Html.escapar(combinacion.razon()) + "</font>";
            }
            texto += "</html>";

            JLabel fila = (JLabel) super.getListCellRendererComponent(
                    lista, texto, indice, seleccionada, enfoque);
            fila.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
            fila.setIcon(new IconoEstado(valida ? Tema.VERDE : Tema.ROJO_TEC));
            if (!seleccionada) {
                fila.setBackground(valida ? Tema.FONDO_VALIDA : Tema.FONDO_RECHAZADA);
                fila.setForeground(Tema.TEXTO);
            }
            return fila;
        }
    }

    // punto verde o rojo al inicio de cada fila de la lista
    private static final class IconoEstado implements Icon {

        private static final int TAMANO = 10;

        private final Color color;

        private IconoEstado(Color color) {
            this.color = color;
        }

        @Override
        public void paintIcon(Component componente, Graphics g, int x, int y) {
            g.setColor(color);
            g.fillOval(x + 1, y + 1, TAMANO - 2, TAMANO - 2);
        }

        @Override
        public int getIconWidth() {
            return TAMANO;
        }

        @Override
        public int getIconHeight() {
            return TAMANO;
        }
    }
}
