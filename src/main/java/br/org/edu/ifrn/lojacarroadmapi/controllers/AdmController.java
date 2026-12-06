package br.org.edu.ifrn.lojacarroadmapi.controllers;

import br.org.edu.ifrn.lojacarroadmapi.repositories.LogAuditoriaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/adm")
@CrossOrigin(origins = "*")
public class AdmController {

    private final LogAuditoriaRepository repository;

    public AdmController(LogAuditoriaRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/logs/{cargoUsuario}")
    public ResponseEntity<?> buscarLogsSeguros(@PathVariable String cargoUsuario) {
        if (!"ADMIN".equalsIgnoreCase(cargoUsuario)) {
            return ResponseEntity.status(403).body("Acesso Negado: Apenas ADM pode ver logs.");
        }
        return ResponseEntity.ok(repository.findAllByOrderByDataHoraDesc());
    }
}