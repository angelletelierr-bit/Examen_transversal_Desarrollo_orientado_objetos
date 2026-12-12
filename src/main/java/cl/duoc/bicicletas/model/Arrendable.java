package cl.duoc.bicicletas.model;


public interface Arrendable {


    int getTarifaHora();


    String getResultado();


    long calcularArriendo(int horas);
}
