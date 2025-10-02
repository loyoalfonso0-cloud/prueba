package com.de.escritorio.escritorio.repository;

import com.de.escritorio.escritorio.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface VentaRepository extends JpaRepository<Venta, Long> {
    
    /**
     * Obtiene todas las ventas ordenadas por fecha de creación descendente
     */
    List<Venta> findAllByOrderByCreadoEnDesc();
    
    /**
     * Obtiene ventas en un rango de fechas
     */
    List<Venta> findByCreadoEnBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    /**
     * Obtiene ventas de un día específico
     */
    @Query("SELECT v FROM Venta v WHERE DATE(v.creadoEn) = DATE(:fecha)")
    List<Venta> findByFecha(@Param("fecha") LocalDateTime fecha);
    
    /**
     * Cuenta las ventas de hoy
     */
    @Query("SELECT COUNT(v) FROM Venta v WHERE DATE(v.creadoEn) = CURRENT_DATE")
    long countTodaySales();
    
    /**
     * Obtiene el total de ventas del día
     */
    @Query("SELECT COALESCE(SUM(v.totalBs), 0) FROM Venta v WHERE DATE(v.creadoEn) = CURRENT_DATE")
    Double getTodayTotal();
}