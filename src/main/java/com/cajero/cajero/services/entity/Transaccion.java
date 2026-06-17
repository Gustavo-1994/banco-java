package com.cajero.cajero.services.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "transacciones")

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Transaccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tipo;

    private Double monto;

    private LocalDateTime fecha;

    private Long clienteOrigenId;

    private Long clienteDestinoId;

    private Double saldoResultante;
}
