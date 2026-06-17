package com.cajero.cajero.services.dto;

import java.util.Map;

public class RetiroResponse {

    private String mensaje;
    private Double saldo;
    private Map<Integer,Integer> billetes;

    public RetiroResponse(String mensaje, Double saldo, Map<Integer,Integer> billetes) {
        this.mensaje = mensaje;
        this.saldo = saldo;
        this.billetes = billetes;
    }

    public String getMensaje() {
        return mensaje;
    }

    public Double getSaldo() {
        return saldo;
    }

    public Map<Integer,Integer> getBilletes() {
        return billetes;
    }
}