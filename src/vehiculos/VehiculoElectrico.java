package vehiculos;

import excepciones.RecargaNoPermitidaException;

import java.time.LocalDate;

public abstract class VehiculoElectrico extends Vehiculo {

    public static final int BATERIA_MINIMA_OPERATIVA = 15;
    public static final int BATERIA_MAXIMA = 100;

    protected int nivelBateria;
    protected double autonomia;

    public VehiculoElectrico(String codigo, LocalDate fechaAlta, double autonomia) {
        super(codigo, fechaAlta);
        this.autonomia = autonomia;
        this.nivelBateria = BATERIA_MAXIMA;
    }

    @Override
    public boolean estaDisponible() {
        return super.estaDisponible() && this.nivelBateria >= BATERIA_MINIMA_OPERATIVA;
    }

    @Override
    public void registrarUso(int minutos) {
        this.nivelBateria -= (int) (0.5 * minutos);
        if (this.nivelBateria < 0) {
            this.nivelBateria = 0;
        }

        if (this.nivelBateria < BATERIA_MINIMA_OPERATIVA) {
            cambiarEstado(Estado.BATERIA_BAJA);
        } else {
            cambiarEstado(Estado.DISPONIBLE);
        }
    }

    public int getNivelBateria() {
        return this.nivelBateria;
    }

    public boolean necesitaRecarga() {
        return getEstado() == Estado.BATERIA_BAJA || this.nivelBateria <= BATERIA_MINIMA_OPERATIVA;
    }

    public void recargarCompleto() throws RecargaNoPermitidaException {
        Estado estadoActual = getEstado();
        if (estadoActual == Estado.EN_USO) {
            throw new RecargaNoPermitidaException("No se puede recargar " + getCodigo() + " porque está en uso.");
        }
        if (estadoActual == Estado.EN_REPARACION || estadoActual == Estado.FUERA_DE_SERVICIO) {
            throw new RecargaNoPermitidaException("No se puede recargar " + getCodigo() + " en estado " + estadoActual + ".");
        }
        if (this.nivelBateria >= BATERIA_MAXIMA && estadoActual != Estado.BATERIA_BAJA) {
            throw new RecargaNoPermitidaException("El vehículo " + getCodigo() + " ya tiene carga completa y está disponible.");
        }

        this.nivelBateria = BATERIA_MAXIMA;
        if (estadoActual == Estado.BATERIA_BAJA) {
            cambiarEstado(Estado.DISPONIBLE);
        }
    }

    public int getbateria() {
        return this.nivelBateria;
    }

    public void setbateria(int bateria) {
        this.nivelBateria = Math.max(0, Math.min(BATERIA_MAXIMA, bateria));
    }

    public abstract String getTipoNombre();
}
