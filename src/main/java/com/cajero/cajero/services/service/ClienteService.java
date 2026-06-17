package com.cajero.cajero.services.service;

import com.cajero.cajero.services.entity.Cliente;
import com.cajero.cajero.services.repository.ClienteRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public Optional<Cliente> buscarPorDocumento(String documento) {
        return clienteRepository.findByDocumento(documento);
    }

    public String login(String documento, String clave) {
        Optional<Cliente> clienteOptional = clienteRepository.findByDocumento(documento);

        if (clienteOptional.isEmpty()) {
            return "Cliente no encontrado";
        }

        Cliente cliente = clienteOptional.get();

        if (cliente.getBloqueadoHasta() != null &&
                LocalDateTime.now().isBefore(cliente.getBloqueadoHasta())) {
            return "Usuario bloqueado hasta: " + cliente.getBloqueadoHasta();
        }

        if (!cliente.getClave().equals(clave)) {
            cliente.setIntentosFallidos(cliente.getIntentosFallidos() + 1);

            if (cliente.getIntentosFallidos() >= 3) {
                cliente.setBloqueadoHasta(LocalDateTime.now().plusMinutes(10));
                cliente.setIntentosFallidos(0);
                clienteRepository.save(cliente);
                return "Usuario bloqueado por 10 minutos por exceder los 3 intentos";
            }

            clienteRepository.save(cliente);
            return "Clave incorrecta. Intento " + cliente.getIntentosFallidos() + " de 3";
        }

        cliente.setIntentosFallidos(0);
        cliente.setBloqueadoHasta(null);
        clienteRepository.save(cliente);

        return "Bienvenido " + cliente.getNombre() + ". Saldo: " + cliente.getSaldo();
    }
}