package vistas;

import controladores.ControladorRecarga;
import excepciones.RecargaNoPermitidaException;
import excepciones.VehiculoNoDisponibleException;
import vehiculos.Estacion;
import vehiculos.VehiculoElectrico;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Panel del administrador para recargar la flota eléctrica.
 * El diseño está en VentanaRecargaFlota.form (IntelliJ UI Designer): los componentes
 * se crean desde el .form y acá solo se conectan los eventos con el ControladorRecarga.
 * La ventana no tiene reglas de negocio: muestra datos y delega cada acción en el controlador.
 */
public class VentanaRecargaFlota extends JDialog {

    private static final Color OSCURO = new Color(0x1B, 0x26, 0x3B);
    private static final Color VERDE = new Color(0x00, 0xA6, 0x7E);
    private static final Color AMBAR = new Color(0xD9, 0x77, 0x06);
    private static final Color ROJO = new Color(0xDC, 0x26, 0x26);

    // Componentes vinculados al .form (los crea el UI Designer)
    private JPanel contentPane;
    private JPanel panelCabecera;
    private JLabel lblTitulo;
    private JPanel panelFiltro;
    private JLabel lblFiltro;
    private JComboBox<String> comboFiltro;
    private JPanel panelCentral;
    private JPanel panelContenido;
    private JScrollPane scrollFlota;
    private JTable tablaFlota;
    private JPanel panelAcciones;
    private JButton botonRecargar;
    private JButton botonSimularUso;
    private JPanel panelInferior;
    private JPanel panelEstado;
    private JLabel lblMensajeEstado;
    private JButton botonCerrar;

    private final ControladorRecarga controladorRecarga;
    private DefaultTableModel modeloFlota;

    public VentanaRecargaFlota(Window owner, ControladorRecarga controladorRecarga) {
        super(owner, "Recarga de Flota Eléctrica — Schipani Express", ModalityType.APPLICATION_MODAL);
        this.controladorRecarga = controladorRecarga;

        setContentPane(contentPane);
        setSize(700, 440);
        setMinimumSize(new Dimension(620, 380));
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        configurarTabla();
        configurarEventos();
        refrescarTablaFlota();
    }

    private void configurarTabla() {
        modeloFlota = new DefaultTableModel(
                new String[]{"Código", "Tipo", "Estación", "Batería (%)", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaFlota.setModel(modeloFlota);
        tablaFlota.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaFlota.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tablaFlota.getColumnModel().getColumn(3).setCellRenderer(new BateriaRenderer());
        tablaFlota.getColumnModel().getColumn(4).setCellRenderer(new EstadoRenderer());
    }

    private void configurarEventos() {
        comboFiltro.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refrescarTablaFlota();
            }
        });
        botonRecargar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                recargarSeleccionado();
            }
        });
        botonSimularUso.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                simularUsoSeleccionado();
            }
        });
        botonCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    private void refrescarTablaFlota() {
        modeloFlota.setRowCount(0);
        boolean soloBateriaBaja = comboFiltro.getSelectedIndex() == 1;

        List<VehiculoElectrico> flota = controladorRecarga.listarFlotaElectrica(soloBateriaBaja);
        for (VehiculoElectrico ve : flota) {
            Estacion estacion = controladorRecarga.obtenerEstacionDeVehiculo(ve);
            String nombreEstacion;
            if (estacion != null) {
                nombreEstacion = estacion.getCodigo() + " - " + estacion.getDireccion();
            } else {
                nombreEstacion = "En viaje";
            }

            modeloFlota.addRow(new Object[]{
                    ve.getCodigo(),
                    ve.getTipoNombre(),
                    nombreEstacion,
                    ve.getNivelBateria(),
                    ve.getEstado().name()
            });
        }
    }

    private String obtenerCodigoSeleccionado() {
        int fila = tablaFlota.getSelectedRow();
        if (fila < 0) {
            mostrarMensaje("Primero seleccioná un vehículo de la tabla.", AMBAR);
            return null;
        }
        return (String) modeloFlota.getValueAt(fila, 0);
    }

    private void recargarSeleccionado() {
        String codigo = obtenerCodigoSeleccionado();
        if (codigo == null) {
            return;
        }
        try {
            int bateriaAntes = controladorRecarga.recargarVehiculoCompleto(codigo);
            refrescarTablaFlota();
            mostrarMensaje("Vehículo " + codigo + " recargado: " + bateriaAntes + "% -> 100% (DISPONIBLE).", VERDE);
        } catch (VehiculoNoDisponibleException | RecargaNoPermitidaException ex) {
            mostrarMensaje("Error: " + ex.getMessage(), ROJO);
        }
    }

    private void simularUsoSeleccionado() {
        String codigo = obtenerCodigoSeleccionado();
        if (codigo == null) {
            return;
        }
        try {
            controladorRecarga.simularDesgastePorUso(codigo);
            refrescarTablaFlota();
            mostrarMensaje("Se simularon " + ControladorRecarga.MINUTOS_USO_SIMULADO + " minutos de uso en " + codigo + ".", OSCURO);
        } catch (VehiculoNoDisponibleException | RecargaNoPermitidaException ex) {
            mostrarMensaje("Error: " + ex.getMessage(), ROJO);
        }
    }

    private void mostrarMensaje(String mensaje, Color color) {
        lblMensajeEstado.setText(mensaje);
        lblMensajeEstado.setForeground(color);
    }

    /** Dibuja la batería como una barra de progreso de color según el nivel. */
    private static class BateriaRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            int porcentaje = 0;
            if (value instanceof Integer) {
                porcentaje = (Integer) value;
            }
            JProgressBar barra = new JProgressBar(0, 100);
            barra.setValue(porcentaje);
            barra.setStringPainted(true);
            barra.setString(porcentaje + "%");
            barra.setFont(new Font("Segoe UI", Font.BOLD, 11));
            if (porcentaje <= VehiculoElectrico.BATERIA_MINIMA_OPERATIVA) {
                barra.setForeground(ROJO);
            } else if (porcentaje < 50) {
                barra.setForeground(AMBAR);
            } else {
                barra.setForeground(VERDE);
            }
            return barra;
        }
    }

    /** Pinta el estado en rojo, verde o ámbar. */
    private static class EstadoRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String estado = String.valueOf(value);
            setHorizontalAlignment(CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            if (!isSelected) {
                if ("BATERIA_BAJA".equals(estado)) {
                    c.setForeground(ROJO);
                } else if ("DISPONIBLE".equals(estado)) {
                    c.setForeground(VERDE);
                } else {
                    c.setForeground(AMBAR);
                }
            }
            return c;
        }
    }
}
