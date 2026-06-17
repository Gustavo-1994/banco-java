package com.cajero.cajero.services.service;

import com.cajero.cajero.services.dto.TransferenciaResponse;
import com.cajero.cajero.services.dto.RetiroResponse;
import com.cajero.cajero.services.entity.Billete;
import com.cajero.cajero.services.entity.Cliente;
import com.cajero.cajero.services.entity.Transaccion;
import com.cajero.cajero.services.repository.BilleteRepository;
import com.cajero.cajero.services.repository.ClienteRepository;
import com.cajero.cajero.services.repository.TransaccionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;

@Service
public class CajeroService {

    private final BilleteRepository billeteRepository;
    private final ClienteRepository clienteRepository;
    private final TransaccionRepository transaccionRepository;

    public CajeroService(BilleteRepository billeteRepository,
                         ClienteRepository clienteRepository,
                         TransaccionRepository transaccionRepository) {
        this.billeteRepository = billeteRepository;
        this.clienteRepository = clienteRepository;
        this.transaccionRepository = transaccionRepository;
    }

    public String consultarDisponibilidadBilletes() {
        List<Billete> billetes = billeteRepository.findAll();

        if (billetes.isEmpty()) {
            return "No hay billetes registrados en el cajero";
        }

        StringBuilder faltantes = new StringBuilder();

        for (Billete billete : billetes) {
            if (billete.getCantidad() == null || billete.getCantidad() <= 0) {
                faltantes.append("Faltan billetes de ")
                        .append(billete.getDenominacion())
                        .append(". ");
            }
        }

        if (faltantes.length() == 0) {
            return "Hay disponibilidad de todos los billetes";
        }

        return faltantes.toString();
    }

    @Transactional
    public RetiroResponse retirar(String documento, Double monto) {

        Optional<Cliente> clienteOptional = clienteRepository.findByDocumento(documento);

        if (clienteOptional.isEmpty()) {
            return new RetiroResponse("Cliente no encontrado", null, null);
        }

        Cliente cliente = clienteOptional.get();

        if (cliente.getSaldo() < monto) {
            return new RetiroResponse("Saldo insuficiente", cliente.getSaldo(), null);
        }

        if (monto <= 0) {
            return new RetiroResponse("El monto debe ser mayor que cero", cliente.getSaldo(), null);
        }

        if (monto % 10000 != 0) {
            return new RetiroResponse("El monto debe ser múltiplo de 10000", cliente.getSaldo(), null);
        }

        List<Billete> billetes = billeteRepository.findAll();
        billetes.sort((a, b) -> b.getDenominacion().compareTo(a.getDenominacion()));

        double restante = monto;

        Map<Integer, Integer> entregados = new HashMap<>();
        Map<Long, Integer> nuevasCantidades = new HashMap<>();

        for (Billete billete : billetes) {

            int valor = billete.getDenominacion();
            int disponibles = billete.getCantidad();

            int necesarios = (int) (restante / valor);
            int usados = Math.min(necesarios, disponibles);

            if (usados > 0) {
                restante -= usados * valor;

                entregados.put(valor, usados);
                nuevasCantidades.put(billete.getId(), disponibles - usados);
            }
        }

        if (restante > 0) {
            return new RetiroResponse(
                    "El cajero no tiene combinación de billetes para ese monto",
                    cliente.getSaldo(),
                    null
            );
        }

        for (Billete billete : billetes) {
            if (nuevasCantidades.containsKey(billete.getId())) {
                billete.setCantidad(nuevasCantidades.get(billete.getId()));
                billeteRepository.save(billete);
            }
        }

        cliente.setSaldo(cliente.getSaldo() - monto);
        clienteRepository.save(cliente);

        Transaccion transaccion = new Transaccion();
        transaccion.setTipo("RETIRO");
        transaccion.setMonto(monto);
        transaccion.setFecha(LocalDateTime.now());
        transaccion.setClienteOrigenId(cliente.getId());
        transaccion.setClienteDestinoId(null);
        transaccion.setSaldoResultante(cliente.getSaldo());

        transaccionRepository.save(transaccion);

        return new RetiroResponse("Retiro exitoso", cliente.getSaldo(), entregados);
    }

    @Transactional
    public TransferenciaResponse transferir(String origen, String destino, Double monto) {

        Optional<Cliente> origenOptional = clienteRepository.findByDocumento(origen);
        Optional<Cliente> destinoOptional = clienteRepository.findByDocumento(destino);

        if (origenOptional.isEmpty()) {
            return new TransferenciaResponse("Cliente origen no encontrado", null, null);
        }

        if (destinoOptional.isEmpty()) {
            return new TransferenciaResponse("Cliente destino no encontrado", null, null);
        }

        Cliente clienteOrigen = origenOptional.get();
        Cliente clienteDestino = destinoOptional.get();

        if (clienteOrigen.getDocumento().equals(clienteDestino.getDocumento())) {
            return new TransferenciaResponse(
                    "No se puede transferir al mismo cliente",
                    clienteOrigen.getSaldo(),
                    clienteDestino.getSaldo()
            );
        }

        if (monto <= 0) {
            return new TransferenciaResponse(
                    "El monto debe ser mayor que cero",
                    clienteOrigen.getSaldo(),
                    clienteDestino.getSaldo()
            );
        }

        if (monto % 10000 != 0) {
            return new TransferenciaResponse(
                    "El monto debe ser múltiplo de 10000",
                    clienteOrigen.getSaldo(),
                    clienteDestino.getSaldo()
            );
        }

        if (clienteOrigen.getSaldo() < monto) {
            return new TransferenciaResponse(
                    "Saldo insuficiente en la cuenta origen",
                    clienteOrigen.getSaldo(),
                    clienteDestino.getSaldo()
            );
        }

        clienteOrigen.setSaldo(clienteOrigen.getSaldo() - monto);
        clienteDestino.setSaldo(clienteDestino.getSaldo() + monto);

        clienteRepository.save(clienteOrigen);
        clienteRepository.save(clienteDestino);

        Transaccion transaccion = new Transaccion();
        transaccion.setTipo("TRANSFERENCIA");
        transaccion.setMonto(monto);
        transaccion.setFecha(LocalDateTime.now());
        transaccion.setClienteOrigenId(clienteOrigen.getId());
        transaccion.setClienteDestinoId(clienteDestino.getId());
        transaccion.setSaldoResultante(clienteOrigen.getSaldo());

        transaccionRepository.save(transaccion);

        return new TransferenciaResponse(
                "Transferencia exitosa",
                clienteOrigen.getSaldo(),
                clienteDestino.getSaldo()
        );
    }
}