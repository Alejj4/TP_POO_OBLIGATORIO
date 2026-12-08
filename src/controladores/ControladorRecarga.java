package controladores;

import excepciones.RecargaNoPermitidaException;
import excepciones.VehiculoNoDisponibleException;
import repositorio.Repositorio;
import vehiculos.*;

import java.util.*;

/**
 * Controlador GRASP encargado de coordinar la gestión y recarga
 * de la flota de vehículos eléctricos.
 */
public class ControladorRecarga {

    public static final int MINUTOS_USO_SIMULADO = 90;

    private final Repositorio repositorio;

    public ControladorRecarga(Repositorio repositorio) {
        this.repositorio = repositorio;
    }

    /**
     * Obtiene todos los vehículos eléctricos registrados en la red
     * ordenados de menor a mayor nivel de batería con Comparator.
     */
    public List<VehiculoElectrico> listarFlotaElectricaOrdenadaPorBateria() {
        Set<VehiculoElectrico> conjunto = new LinkedHashSet<>();

        for (Vehiculo v : repositorio.getVehiculos()) {
            if (v instanceof VehiculoElectrico) {
                conjunto.add((VehiculoElectrico) v);
            }
        }
        for (Estacion estacion : repositorio.getEstaciones()) {
            conjunto.addAll(estacion.getVehiculosElectricos());
        }

        List<VehiculoElectrico> lista = new ArrayList<>(conjunto);
        lista.sort(new Comparator<VehiculoElectrico>() {
            @Override
            public int compare(VehiculoElectrico ve1, VehiculoElectrico ve2) {
                return Integer.compare(ve1.getNivelBateria(), ve2.getNivelBateria());
            }
        });
        return lista;
    }

    /**
     * Devuelve la flota eléctrica ordenada por batería. Si soloBateriaBaja es true,
     * deja solo los vehículos que necesitan recarga (el filtro es regla de negocio,
     * por eso lo resuelve el controlador y no la ventana).
     */
    public List<VehiculoElectrico> listarFlotaElectrica(boolean soloBateriaBaja) {
        List<VehiculoElectrico> ordenada = listarFlotaElectricaOrdenadaPorBateria();
        if (!soloBateriaBaja) {
            return ordenada;
        }
        List<VehiculoElectrico> filtrada = new ArrayList<>();
        for (VehiculoElectrico ve : ordenada) {
            if (ve.necesitaRecarga()) {
                filtrada.add(ve);
            }
        }
        return filtrada;
    }

    public Estacion obtenerEstacionDeVehiculo(Vehiculo vehiculo) {
        return repositorio.buscarEstacionDeVehiculo(vehiculo);
    }

    /**
     * Realiza una recarga completa (al 100%) sobre un vehículo eléctrico
     * y devuelve el nivel de batería que tenía antes de la recarga.
     */
    public int recargarVehiculoCompleto(String codigoVehiculo)
            throws VehiculoNoDisponibleException, RecargaNoPermitidaException {
        VehiculoElectrico ve = obtenerVehiculoElectrico(codigoVehiculo);
        Estacion estacion = repositorio.buscarEstacionDeVehiculo(ve);
        if (estacion != null && !estacion.tienePuntosCarga()) {
            throw new RecargaNoPermitidaException(
                    "La estación " + estacion.getCodigo() + " no posee puntos de carga eléctrica.");
        }

        int bateriaAntes = ve.getNivelBateria();
        ve.recargarCompleto();
        return bateriaAntes;
    }

    /**
     * Simula MINUTOS_USO_SIMULADO minutos de uso para mostrar la transición a BATERIA_BAJA.
     */
    public void simularDesgastePorUso(String codigoVehiculo)
            throws VehiculoNoDisponibleException, RecargaNoPermitidaException {
        VehiculoElectrico vehiculo = obtenerVehiculoElectrico(codigoVehiculo);
        if (vehiculo.getEstado() == Estado.EN_USO || vehiculo.getEstado() == Estado.FUERA_DE_SERVICIO) {
            throw new RecargaNoPermitidaException("No se puede simular desgaste en estado " + vehiculo.getEstado());
        }
        vehiculo.registrarUso(MINUTOS_USO_SIMULADO);
    }

    private VehiculoElectrico obtenerVehiculoElectrico(String codigoVehiculo)
            throws VehiculoNoDisponibleException, RecargaNoPermitidaException {
        if (codigoVehiculo == null || codigoVehiculo.isBlank()) {
            throw new VehiculoNoDisponibleException("Debe indicar el código del vehículo.");
        }
        Vehiculo v = repositorio.buscarVehiculo(codigoVehiculo.trim());
        if (v == null) {
            throw new VehiculoNoDisponibleException("No existe un vehículo con código " + codigoVehiculo);
        }
        if (!(v instanceof VehiculoElectrico)) {
            throw new RecargaNoPermitidaException("El vehículo " + codigoVehiculo + " no es eléctrico y no posee batería.");
        }
        return (VehiculoElectrico) v;
    }
}
