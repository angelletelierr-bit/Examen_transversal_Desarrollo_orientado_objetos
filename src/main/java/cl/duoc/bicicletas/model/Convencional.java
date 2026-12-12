package cl.duoc.bicicletas.model;

import cl.duoc.bicicletas.exception.ValidacionException;

import java.time.LocalDate;


public class Convencional extends Bicicleta {

    public static final String TIPO = "Convencional";
    public static final int TARIFA_HORA = 2000;

    private int marchas;

    public Convencional(long id, String codigo, String modelo, LocalDate fechaIngreso, int marchas) {
        super(id, codigo, modelo, fechaIngreso);
        this.marchas = marchas;
    }


    public Convencional(String codigo, String modelo, LocalDate fechaIngreso, int marchas) {
        this(0, codigo, modelo, fechaIngreso, marchas);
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
        return marchas + (marchas == 1 ? " marcha" : " marchas");
    }

    @Override
    public void validar() throws ValidacionException {
        super.validar();
        if (marchas <= 0) {
            throw new ValidacionException("Las marchas deben ser un número positivo");
        }
    }

    public int getMarchas() {
        return marchas;
    }

    public void setMarchas(int marchas) {
        this.marchas = marchas;
    }
}
