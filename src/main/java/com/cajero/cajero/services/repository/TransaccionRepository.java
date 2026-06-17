package com.cajero.cajero.services.repository;

import com.cajero.cajero.services.entity.Transaccion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransaccionRepository extends JpaRepository<Transaccion, Long> {
    List<Transaccion> findByClienteOrigenIdOrClienteDestinoId(Long origen, Long destino);
}

