package com.cajero.cajero.services;


import com.cajero.cajero.services.entity.Cliente;
import com.cajero.cajero.services.repository.ClienteRepository;

import com.cajero.cajero.services.service.ClienteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteService clienteService;

    private Cliente cliente;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        cliente = new Cliente();
        cliente.setDocumento("123");
        cliente.setNombre("Gustavo");
        cliente.setClave("1234");
        cliente.setSaldo(50000.0);
        cliente.setIntentosFallidos(0);


    }

    @Test
    void loginCorrecto() {

        when(clienteRepository.findByDocumento("123"))
                .thenReturn(Optional.of(cliente));

        String resultado = clienteService.login("123", "1234");

        assertTrue(resultado.contains("Bienvenido"));
    }

    @Test
    void claveIncorrecta() {

        when(clienteRepository.findByDocumento("123"))
                .thenReturn(Optional.of(cliente));

        String resultado = clienteService.login("123", "0000");

        assertTrue(resultado.contains("Clave incorrecta"));
    }

    @Test
    void clienteNoExiste() {

        when(clienteRepository.findByDocumento("999"))
                .thenReturn(Optional.empty());

        String resultado = clienteService.login("999", "1234");

        assertEquals("Cliente no encontrado", resultado);
    }

    @Test
    void testBloqueoPorIntentos() {

        // Arrange
        Cliente cliente = new Cliente();
        cliente.setDocumento("123");
        cliente.setNombre("Juan");
        cliente.setClave("1234");
        cliente.setSaldo(100000.0);

        // ya tiene 2 intentos fallidos
        cliente.setIntentosFallidos(2);
        cliente.setBloqueadoHasta(null);

        when(clienteRepository.findByDocumento("123"))
                .thenReturn(Optional.of(cliente));

        // Act
        String resultado = clienteService.login("123", "0000"); // clave incorrecta

        // Assert
        assertEquals("Usuario bloqueado por 10 minutos por exceder los 3 intentos", resultado);

        assertNotNull(cliente.getBloqueadoHasta());
        assertEquals(0, cliente.getIntentosFallidos());

        verify(clienteRepository, times(1)).save(cliente);
    }
}
