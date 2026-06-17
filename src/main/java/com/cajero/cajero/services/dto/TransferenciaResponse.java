package com.cajero.cajero.services.dto;

public class TransferenciaResponse {

    private String mensaje;
    private Double saldoOrigen;
    private Double saldoDestino;

    public TransferenciaResponse(String mensaje, Double saldoOrigen, Double saldoDestino) {
        this.mensaje = mensaje;
        this.saldoOrigen = saldoOrigen;
        this.saldoDestino = saldoDestino;
    }

    public String getMensaje() {
        return mensaje;
    }

    public Double getSaldoOrigen() {
        return saldoOrigen;
    }

    public Double getSaldoDestino() {
        return saldoDestino;
    }
}
