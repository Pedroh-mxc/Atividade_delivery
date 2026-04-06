package com.delivery.controller;

import com.delivery.model.Pedido;
import com.delivery.model.StatusPedido;
import com.delivery.service.PedidoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    public ResponseEntity<Pedido> criar(@RequestBody Map<String, Object> body) {
        String nomeCliente = (String) body.get("nomeCliente");

        // Converte { "itens": { "1": 2, "3": 1 } } para Map<Long, Integer>
        Map<String, Object> itensRaw = (Map<String, Object>) body.get("itens");
        Map<Long, Integer> itens = new HashMap<>();
        for (Map.Entry<String, Object> entry : itensRaw.entrySet()) {
            itens.put(Long.valueOf(entry.getKey()), Integer.valueOf(entry.getValue().toString()));
        }

        Pedido pedido = pedidoService.criar(nomeCliente, itens);
        return ResponseEntity.status(HttpStatus.CREATED).body(pedido);
    }

    @GetMapping
    public ResponseEntity<List<Pedido>> listarTodos() {
        return ResponseEntity.ok(pedidoService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pedido> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.buscarPorId(id));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Pedido>> listarPorStatus(@PathVariable StatusPedido status) {
        return ResponseEntity.ok(pedidoService.listarPorStatus(status));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Pedido> atualizarStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        StatusPedido novoStatus = StatusPedido.valueOf(body.get("status"));
        return ResponseEntity.ok(pedidoService.atualizarStatus(id, novoStatus));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelar(@PathVariable Long id) {
        pedidoService.cancelar(id);
        return ResponseEntity.noContent().build();
    }
}
