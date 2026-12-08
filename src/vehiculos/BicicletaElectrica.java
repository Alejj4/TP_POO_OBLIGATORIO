package vehiculos;

import java.time.LocalDate;

public class BicicletaElectrica extends VehiculoElectrico {

    public BicicletaElectrica(String codigo, LocalDate fechaAlta, double autonomia) {
        super(codigo, fechaAlta, autonomia);
    }

    @Override
    public double calcularCosto(int minutos) {
        if (minutos <= 2) {
            return 0;
        }
        if (minutos > 1440) {
            return 100000;
        }
        if (minutos <= 120) {
            return 300 + (45 * minutos);
        }
        int minutosExcedentes = minutos - 120;
        return 300 + (45 * 120) + (45 * 1.5 * minutosExcedentes);
    }

    @Override
    public String getTipoNombre() {
        return "Bicicleta Eléctrica";
    }
}
