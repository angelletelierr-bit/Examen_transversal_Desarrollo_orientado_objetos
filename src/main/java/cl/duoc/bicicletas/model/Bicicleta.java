package cl.duoc.bicicletas.model;

import cl.duoc.bicicletas.exception.ValidacionException;
import cl.duoc.bicicletas.util.FormatoMoneda;

import java.time.LocalDate;


public abstract class Bicicleta implements Arrendable {

    private long id;
    private String codigo;
    private String modelo;
    private LocalDate fechaIngreso;

    protected Bicicleta(long id, String codigo, String modelo, LocalDate fechaIngreso) {
        this.id = id;
        this.codigo = codigo;
        this.modelo = modelo;
        this.fechaIngreso = fechaIngreso;
    }




    public abstract String getTipo();


    public abstract String getDetalle();



    @Override
    public String getResultado() {

        return FormatoMoneda.pesos(getTarifaHora()) + "/h";
    }

    @Override
    public long calcularArriendo(int horas) {
        if (horas <= 0) {
            throw new IllegalArgumentException("Las horas deben ser mayores a cero");
        }
        return (long) getTarifaHora() * horas;
    }


    public long calcularArriendo(int horas, int porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 100) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 100");
        }
        long total = calcularArriendo(horas);
        return total - (total * porcentajeDescuento / 100);
    }



    public void validar() throws ValidacionException {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacionException("El código es obligatorio");
        }
        if (modelo == null || modelo.isBlank()) {
            throw new ValidacionException("El modelo (texto descriptivo) es obligatorio");
        }
        if (fechaIngreso == null) {
            throw new ValidacionException("La fecha de ingreso es obligatoria");
        }
        if (fechaIngreso.isAfter(LocalDate.now())) {
            throw new ValidacionException("La fecha de ingreso no puede ser futura");
        }
    }

    // ---------- Getters y setters ----------

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    @Override
    public String toString() {
        return codigo + " - " + modelo + " (" + getTipo() + ", " + getResultado() + ")";
    }
}
