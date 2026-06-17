package com.cajero.cajero.services.controller;

import com.cajero.cajero.services.service.CajeroService;
import com.cajero.cajero.services.dto.RetiroResponse;
import com.cajero.cajero.services.dto.TransferenciaResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/cajero")
public class CajeroController {

    private final CajeroService cajeroService;

    public CajeroController(CajeroService cajeroService) {
        this.cajeroService = cajeroService;
    }

    @GetMapping("/billetes")
    public String consultarBilletes() {
        return cajeroService.consultarDisponibilidadBilletes();
    }

    @GetMapping("/retirar")
    public RetiroResponse retirar(@RequestParam String documento,
                                  @RequestParam Double monto) {
        return cajeroService.retirar(documento, monto);
    }

    @GetMapping("/transferir")
    public TransferenciaResponse transferir(@RequestParam String origen,
                                            @RequestParam String destino,
                                            @RequestParam Double monto) {
        return cajeroService.transferir(origen, destino, monto);
    }
}