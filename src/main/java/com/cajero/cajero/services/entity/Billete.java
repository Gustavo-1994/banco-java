package com.cajero.cajero.services.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "billetes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Billete {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer denominacion;

    private Integer cantidad;
}