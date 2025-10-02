package com.de.escritorio.escritorio.controller;

import com.de.escritorio.escritorio.model.TasaCambio;
import com.de.escritorio.escritorio.repository.TasaCambioRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/tasa")
public class TasaController {

    private final TasaCambioRepository repo;

    public TasaController(TasaCambioRepository repo) { this.repo = repo; }

    @GetMapping
    public ResponseEntity<?> getTasa(){
        List<TasaCambio> all = repo.findAll();
        if(all.isEmpty()) return ResponseEntity.ok().body(new Object(){ public final BigDecimal valor = BigDecimal.ZERO;});
        return ResponseEntity.ok(all.get(0));
        }

    @PutMapping
    public ResponseEntity<TasaCambio> updateTasa(@RequestBody TasaCambio body){
        List<TasaCambio> all = repo.findAll();
        TasaCambio tasa = all.isEmpty() ? new TasaCambio() : all.get(0);
        tasa.setValor(body.getValor());
        return ResponseEntity.ok(repo.save(tasa));
    }
}
