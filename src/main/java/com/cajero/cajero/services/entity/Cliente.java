package com.cajero.cajero.services.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "c0lientes")

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    private String documento;

    private String clave;

    private Double saldo;

    private int intentosFallidos;

    private LocalDateTime bloqueadoHasta;
}