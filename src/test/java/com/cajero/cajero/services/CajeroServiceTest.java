package com.cajero.cajero.services;

import com.cajero.cajero.services.dto.TransferenciaResponse;
import com.cajero.cajero.services.entity.Billete;
import com.cajero.cajero.services.entity.Cliente;
import com.cajero.cajero.services.repository.BilleteRepository;
import com.cajero.cajero.services.repository.ClienteRepository;
import com.cajero.cajero.services.repository.TransaccionRepository;
import com.cajero.cajero.services.dto.RetiroResponse;

import com.cajero.cajero.services.service.CajeroService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class CajeroServiceTest {

    @Mock
    private BilleteRepository billeteRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private TransaccionRepository transaccionRepository;

    @InjectMocks
    private CajeroService cajeroService;

    private Cliente cliente;

    private Cliente clienteOrigen;
    private Cliente clienteDestino;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        cliente = new Cliente();
        cliente.setId(1L);
        cliente.setDocumento("123");
        cliente.setSaldo(100000.0);

        clienteOrigen = new Cliente();
        clienteOrigen.setId(1L);
        clienteOrigen.setDocumento("111");
        clienteOrigen.setSaldo(100000.0);

        clienteDestino = new Cliente();
        clienteDestino.setId(2L);
        clienteDestino.setDocumento("222");
        clienteDestino.setSaldo(50000.0);
    }

    @Test
    void testRetiroExitoso() {
        Billete billete = new Billete();
        billete.setId(1L);
        billete.setDenominacion(10000);
        billete.setCantidad(20);

        when(clienteRepository.findByDocumento("123"))
                .thenReturn(Optional.of(cliente));

        when(billeteRepository.findAll())
                .thenReturn(new ArrayList<>(List.of(billete)));

        RetiroResponse response = cajeroService.retirar("123", 20000.0);

        assertEquals("Retiro exitoso", response.getMensaje());
        assertEquals(80000.0, response.getSaldo());

        verify(clienteRepository, times(1)).save(cliente);
        verify(transaccionRepository, times(1)).save(any());

    }

    @Test
    void testRetiroSaldoInsuficiente() {
        cliente.setSaldo(10000.0);


        when(clienteRepository.findByDocumento("123"))
                .thenReturn(Optional.of(cliente));

        RetiroResponse response = cajeroService.retirar("123", 20000.0);

        assertEquals("Saldo insuficiente", response.getMensaje());
    }

    @Test
    void testClienteNoExiste() {
        when(clienteRepository.findByDocumento("999"))
                .thenReturn(Optional.empty());

        RetiroResponse response = cajeroService.retirar("999", 20000.0);

        assertEquals("Cliente no encontrado", response.getMensaje());

    }

    @Test
    void transferenciaExitosa() {
        when(clienteRepository.findByDocumento("111"))
                .thenReturn(Optional.of(clienteOrigen));

        when(clienteRepository.findByDocumento("222"))
                .thenReturn(Optional.of(clienteDestino));

        TransferenciaResponse response =
                cajeroService.transferir("111", "222", 20000.0);

        assertEquals("Transferencia exitosa", response.getMensaje());
        assertEquals(80000.0, response.getSaldoOrigen());
        assertEquals(70000.0, response.getSaldoDestino());

        verify(clienteRepository, times(1)).save(clienteOrigen);
        verify(clienteRepository, times(1)).save(clienteDestino);
        verify(transaccionRepository, times(1)).save(any());

    }

    @Test
    void clienteOrigenNoExiste() {
        when(clienteRepository.findByDocumento("111"))
                .thenReturn(Optional.empty());

        TransferenciaResponse response =
                cajeroService.transferir("111", "222", 20000.0);

        assertEquals("Cliente origen no encontrado", response.getMensaje());
    }

    @Test
    void clienteDestinoNoExiste() {
        when(clienteRepository.findByDocumento("111"))
                .thenReturn(Optional.of(clienteOrigen));

        when(clienteRepository.findByDocumento("222"))
                .thenReturn(Optional.empty());

        TransferenciaResponse response =
                cajeroService.transferir("111", "222", 20000.0);

        assertEquals("Cliente destino no encontrado", response.getMensaje());

    }

    @Test
    void transferenciaMismoCliente() {
        when(clienteRepository.findByDocumento("111"))
                .thenReturn(Optional.of(clienteOrigen));

        TransferenciaResponse response =
                cajeroService.transferir("111", "111", 20000.0);

        assertEquals("No se puede transferir al mismo cliente", response.getMensaje());
    }

    @Test
    void saldoInsuficiente() {

        clienteOrigen.setSaldo(10000.0);

        when(clienteRepository.findByDocumento("111"))
                .thenReturn(Optional.of(clienteOrigen));

        when(clienteRepository.findByDocumento("222"))
                .thenReturn(Optional.of(clienteDestino));

        TransferenciaResponse response =
                cajeroService.transferir("111", "222", 20000.0);

        assertEquals("Saldo insuficiente en la cuenta origen", response.getMensaje());
    }

}
