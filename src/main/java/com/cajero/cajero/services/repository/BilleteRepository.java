package com.cajero.cajero.services.repository;

import com.cajero.cajero.services.entity.Billete;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BilleteRepository extends JpaRepository<Billete, Long> {
}
