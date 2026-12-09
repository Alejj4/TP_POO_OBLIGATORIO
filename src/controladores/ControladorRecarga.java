package controladores;

import excepciones.RecargaNoPermitidaException;
import excepciones.VehiculoNoDisponibleException;
import repositorio.Repositorio;
import vehiculos.*;

import java.util.*;

public class ControladorRecarga {

    public static final int MINUTOS_USO_SIMULADO = 90;

    private final Repositorio repositorio;

    public ControladorRecarga(Repositorio repositorio) {
        this.repositorio = repositorio;
    }

    /**
      Devuelve la flota eléctrica ordenada de menor a mayor batería con Comparator.
      Si soloBateriaBaja es true, deja solo los vehículos que necesitan recarga
     */
    public List<VehiculoElectrico> listarFlotaElectrica(boolean soloBateriaBaja) {
        List<VehiculoElectrico> lista = new ArrayList<>();
        for (Vehiculo v : repositorio.getVehiculos()) {
            if (v instanceof VehiculoElectrico) {
                VehiculoElectrico ve = (VehiculoElectrico) v;
                if (!soloBateriaBaja || ve.necesitaRecarga()) {
                    lista.add(ve);
                }
            }
        }

        lista.sort(new Comparator<VehiculoElectrico>() {
            @Override
            public int compare(VehiculoElectrico ve1, VehiculoElectrico ve2) {
                return Integer.compare(ve1.getNivelBateria(), ve2.getNivelBateria());
            }
        });
        return lista;
    }

    public Estacion obtenerEstacionDeVehiculo(Vehiculo vehiculo) {
        return repositorio.buscarEstacionDeVehiculo(vehiculo);
    }

    /**
     Realiza una recarga completa  sobre un vehículo eléctrico
     y devuelve el nivel de batería que tenía antes de la recarga
     */
    public int recargarVehiculoCompleto(String codigoVehiculo)
            throws VehiculoNoDisponibleException, RecargaNoPermitidaException {
        VehiculoElectrico ve = obtenerVehiculoElectrico(codigoVehiculo);
        Estacion estacion = repositorio.buscarEstacionDeVehiculo(ve);
        if (estacion != null && !estacion.tieneCargador()) {
            throw new RecargaNoPermitidaException(
                    "La estación " + estacion.getCodigo() + " no tiene cargador.");
        }

        int bateriaAntes = ve.getNivelBateria();
        ve.recargarCompleto();
        return bateriaAntes;
    }

    /**
      Simula minutos de uso para mostrar la transición a BATERIA_BAJA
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
