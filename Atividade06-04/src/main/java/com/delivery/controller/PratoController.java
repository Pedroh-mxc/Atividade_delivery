package com.delivery.controller;

import com.delivery.model.Prato;
import com.delivery.service.PratoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/pratos")
public class PratoController {

    private final PratoService pratoService;

    public PratoController(PratoService pratoService) {
        this.pratoService = pratoService;
    }

    @PostMapping
    public ResponseEntity<Prato> criar(@RequestBody Map<String, Object> body) {
        String nome = (String) body.get("nome");
        String descricao = (String) body.get("descricao");
        BigDecimal preco = new BigDecimal(body.get("preco").toString());
        Long categoriaId = Long.valueOf(body.get("categoriaId").toString());

        Prato prato = pratoService.criar(nome, descricao, preco, categoriaId);
        return ResponseEntity.status(HttpStatus.CREATED).body(prato);
    }

    @GetMapping
    public ResponseEntity<List<Prato>> listarTodos() {
        return ResponseEntity.ok(pratoService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Prato> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pratoService.buscarPorId(id));
    }

    @GetMapping("/categoria/{categoriaId}")
    public ResponseEntity<List<Prato>> listarPorCategoria(@PathVariable Long categoriaId) {
        return ResponseEntity.ok(pratoService.listarPorCategoria(categoriaId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Prato> atualizar(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        String nome = (String) body.get("nome");
        String descricao = (String) body.get("descricao");
        BigDecimal preco = new BigDecimal(body.get("preco").toString());
        Long categoriaId = Long.valueOf(body.get("categoriaId").toString());

        return ResponseEntity.ok(pratoService.atualizar(id, nome, descricao, preco, categoriaId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        pratoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
