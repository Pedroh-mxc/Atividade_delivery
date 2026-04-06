package com.delivery.service;

import com.delivery.exception.RecursoNaoEncontradoException;
import com.delivery.exception.RegraNegocioException;
import com.delivery.model.*;
import com.delivery.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final PratoService pratoService;

    public PedidoService(PedidoRepository pedidoRepository, PratoService pratoService) {
        this.pedidoRepository = pedidoRepository;
        this.pratoService = pratoService;
    }

    @Transactional
    public Pedido criar(String nomeCliente, Map<Long, Integer> itensSolicitados) {
        if (itensSolicitados == null || itensSolicitados.isEmpty()) {
            throw new RegraNegocioException("O pedido deve conter ao menos um item.");
        }

        Pedido pedido = new Pedido(nomeCliente);

        for (Map.Entry<Long, Integer> entry : itensSolicitados.entrySet()) {
            Long pratoId = entry.getKey();
            Integer quantidade = entry.getValue();

            if (quantidade <= 0) {
                throw new RegraNegocioException("A quantidade de cada item deve ser maior que zero.");
            }

            Prato prato = pratoService.buscarOuLancarErro(pratoId);

            // precoUnitario capturado no momento do pedido para preservar histórico
            ItemPedido item = new ItemPedido(quantidade, prato.getPreco(), pedido, prato);
            pedido.getItens().add(item);
        }

        // Regra de negócio: total calculado internamente, nunca informado pelo cliente
        pedido.calcularTotal();

        return pedidoRepository.save(pedido);
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Pedido buscarPorId(Long id) {
        return buscarOuLancarErro(id);
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarPorStatus(StatusPedido status) {
        return pedidoRepository.findByStatus(status);
    }

    @Transactional
    public Pedido atualizarStatus(Long id, StatusPedido novoStatus) {
        Pedido pedido = buscarOuLancarErro(id);

        if (StatusPedido.CANCELADO.equals(pedido.getStatus())) {
            throw new RegraNegocioException("Não é possível alterar o status de um pedido cancelado.");
        }

        if (StatusPedido.ENTREGUE.equals(pedido.getStatus())) {
            throw new RegraNegocioException("Não é possível alterar o status de um pedido já entregue.");
        }

        pedido.setStatus(novoStatus);
        return pedidoRepository.save(pedido);
    }

    @Transactional
    public void cancelar(Long id) {
        Pedido pedido = buscarOuLancarErro(id);

        if (StatusPedido.ENTREGUE.equals(pedido.getStatus())) {
            throw new RegraNegocioException("Não é possível cancelar um pedido já entregue.");
        }

        if (StatusPedido.CANCELADO.equals(pedido.getStatus())) {
            throw new RegraNegocioException("Este pedido já está cancelado.");
        }

        pedido.setStatus(StatusPedido.CANCELADO);
        pedidoRepository.save(pedido);
    }

    private Pedido buscarOuLancarErro(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado com id: " + id));
    }
}
