package com.de.escritorio.escritorio.service;

import com.de.escritorio.escritorio.model.Medicamento;
import com.de.escritorio.escritorio.repository.MedicamentoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MedicamentoService {

    private final MedicamentoRepository repo;

    public MedicamentoService(MedicamentoRepository repo) {
        this.repo = repo;
    }

    public List<Medicamento> findAll(){ return repo.findAll(); }
    public Optional<Medicamento> findById(Long id){ return repo.findById(id); }
    public Medicamento save(Medicamento m){ return repo.save(m); }
    public void deleteById(Long id){ repo.deleteById(id); }

    public List<Medicamento> search(String q){
        return repo.findByNombreContainingIgnoreCaseOrDescripcionContainingIgnoreCase(q, q);
    }
}
