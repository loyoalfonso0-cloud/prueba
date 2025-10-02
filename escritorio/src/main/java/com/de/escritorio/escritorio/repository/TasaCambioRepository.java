package com.de.escritorio.escritorio.repository;

import com.de.escritorio.escritorio.model.TasaCambio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TasaCambioRepository extends JpaRepository<TasaCambio, Long> {
}
