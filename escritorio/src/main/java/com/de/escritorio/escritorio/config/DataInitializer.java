package com.de.escritorio.escritorio.config;

import com.de.escritorio.escritorio.model.*;
import com.de.escritorio.escritorio.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(RoleRepository roleRepo,
                               UsuarioRepository usuarioRepo,
                               TasaCambioRepository tasaRepo,
                               MedicamentoRepository medicamentoRepo,
                               ClienteRepository clienteRepo,
                               PasswordEncoder encoder) {
        return args -> {
            // Roles
            Role adminRole = roleRepo.findByName(RoleName.ROLE_ADMINISTRADOR)
                    .orElseGet(() -> roleRepo.save(new Role(RoleName.ROLE_ADMINISTRADOR)));
            Role cajaRole = roleRepo.findByName(RoleName.ROLE_CAJA)
                    .orElseGet(() -> roleRepo.save(new Role(RoleName.ROLE_CAJA)));

            // Usuarios por defecto
            if (!usuarioRepo.existsByUsername("admin")) {
                Usuario admin = new Usuario("admin", "admin@farmacia.local", encoder.encode("admin123"));
                Set<Role> roles = new HashSet<>();
                roles.add(adminRole);
                admin.setRoles(roles);
                usuarioRepo.save(admin);
            }
            if (!usuarioRepo.existsByUsername("cajero")) {
                Usuario cajero = new Usuario("cajero", "cajero@farmacia.local", encoder.encode("caja123"));
                Set<Role> roles = new HashSet<>();
                roles.add(cajaRole);
                cajero.setRoles(roles);
                usuarioRepo.save(cajero);
            }

            // Tasa por defecto
            if (tasaRepo.findAll().isEmpty()) {
                TasaCambio tasa = new TasaCambio(new BigDecimal("40.00"));
                tasaRepo.save(tasa);
            }

            // Medicamentos de ejemplo
            if (medicamentoRepo.findAll().isEmpty()) {
                Medicamento med1 = new Medicamento();
                med1.setNombre("Paracetamol 500mg");
                med1.setDescripcion("Analgésico y antipirético");
                med1.setPrecio(new BigDecimal("2.50"));
                med1.setStock(100);
                med1.setLaboratorio("Genérico");
                medicamentoRepo.save(med1);

                Medicamento med2 = new Medicamento();
                med2.setNombre("Ibuprofeno 400mg");
                med2.setDescripcion("Antiinflamatorio no esteroideo");
                med2.setPrecio(new BigDecimal("3.00"));
                med2.setStock(80);
                med2.setLaboratorio("Genérico");
                medicamentoRepo.save(med2);

                Medicamento med3 = new Medicamento();
                med3.setNombre("Amoxicilina 500mg");
                med3.setDescripcion("Antibiótico de amplio espectro");
                med3.setPrecio(new BigDecimal("5.50"));
                med3.setStock(50);
                med3.setLaboratorio("Genérico");
                medicamentoRepo.save(med3);

                Medicamento med4 = new Medicamento();
                med4.setNombre("Omeprazol 20mg");
                med4.setDescripcion("Inhibidor de la bomba de protones");
                med4.setPrecio(new BigDecimal("4.00"));
                med4.setStock(60);
                med4.setLaboratorio("Genérico");
                medicamentoRepo.save(med4);
            }

            // Clientes de ejemplo
            if (clienteRepo.findAll().isEmpty()) {
                Cliente cliente1 = new Cliente();
                cliente1.setNombre("Juan");
                cliente1.setApellido("Pérez");
                cliente1.setDni("12345678");
                cliente1.setTelefono("0412-1234567");
                clienteRepo.save(cliente1);

                Cliente cliente2 = new Cliente();
                cliente2.setNombre("María");
                cliente2.setApellido("González");
                cliente2.setDni("87654321");
                cliente2.setTelefono("0414-9876543");
                clienteRepo.save(cliente2);

                Cliente cliente3 = new Cliente();
                cliente3.setNombre("Carlos");
                cliente3.setApellido("Rodríguez");
                cliente3.setDni("11223344");
                cliente3.setTelefono("0426-5555555");
                clienteRepo.save(cliente3);
            }

            System.out.println("✅ Datos iniciales cargados correctamente");
        };
    }
}
