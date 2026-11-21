package vehiculos;

import java.time.LocalDate;

public class MonopatinElectrico extends VehiculoElectrico {
    private double velocidadMaxima;

    public MonopatinElectrico(String codigo, LocalDate fechaAlta, double velocidadMax) {
        super(codigo, fechaAlta, 25.0);
        this.velocidadMaxima = velocidadMax;
    }

    @Override
    public double calcularCosto(int minutos) {
        if (minutos <= 2) {
            return 0;
        }
        if (minutos > 1440) {
            return 150000;
        }
        if (minutos <= 120) {
            return 300 + (50 * minutos);
        }
        int minutosExcedentes = minutos - 120;
        return 300 + (50 * 120) + (50 * 1.5 * minutosExcedentes);
    }

    public double getVelocidadMaxima() {
        return velocidadMaxima;
    }

    @Override
    public String getTipoNombre() {
        return "Monopatín Eléctrico";
    }
}
