package cl.duoc.bicicletas.model;

import cl.duoc.bicicletas.exception.ValidacionException;

import java.time.LocalDate;


public class Electrica extends Bicicleta {

    public static final String TIPO = "Electrica";
    public static final int TARIFA_HORA = 3000;

    private int autonomiaKm;

    public Electrica(long id, String codigo, String modelo, LocalDate fechaIngreso, int autonomiaKm) {
        super(id, codigo, modelo, fechaIngreso);
        this.autonomiaKm = autonomiaKm;
    }


    public Electrica(String codigo, String modelo, LocalDate fechaIngreso, int autonomiaKm) {
        this(0, codigo, modelo, fechaIngreso, autonomiaKm);
    }

    @Override
    public int getTarifaHora() {
        return TARIFA_HORA;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalle() {
        return autonomiaKm + " km de autonomía";
    }

    @Override
    public void validar() throws ValidacionException {
        super.validar();
        if (autonomiaKm <= 0) {
            throw new ValidacionException("La autonomía (km) debe ser un número positivo");
        }
    }

    public int getAutonomiaKm() {
        return autonomiaKm;
    }

    public void setAutonomiaKm(int autonomiaKm) {
        this.autonomiaKm = autonomiaKm;
    }
}
