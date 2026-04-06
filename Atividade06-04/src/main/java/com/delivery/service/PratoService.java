package com.delivery.service;

import com.delivery.exception.RecursoNaoEncontradoException;
import com.delivery.model.Categoria;
import com.delivery.model.Prato;
import com.delivery.repository.PratoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PratoService {

    private final PratoRepository pratoRepository;
    private final CategoriaService categoriaService;

    public PratoService(PratoRepository pratoRepository, CategoriaService categoriaService) {
        this.pratoRepository = pratoRepository;
        this.categoriaService = categoriaService;
    }

    @Transactional
    public Prato criar(String nome, String descricao, BigDecimal preco, Long categoriaId) {
        Categoria categoria = categoriaService.buscarOuLancarErro(categoriaId);
        return pratoRepository.save(new Prato(nome, descricao, preco, categoria));
    }

    @Transactional(readOnly = true)
    public List<Prato> listarTodos() {
        return pratoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Prato> listarPorCategoria(Long categoriaId) {
        categoriaService.buscarOuLancarErro(categoriaId);
        return pratoRepository.findByCategoriaId(categoriaId);
    }

    @Transactional(readOnly = true)
    public Prato buscarPorId(Long id) {
        return buscarOuLancarErro(id);
    }

    @Transactional
    public Prato atualizar(Long id, String nome, String descricao, BigDecimal preco, Long categoriaId) {
        Prato prato = buscarOuLancarErro(id);
        Categoria categoria = categoriaService.buscarOuLancarErro(categoriaId);

        prato.setNome(nome);
        prato.setDescricao(descricao);
        prato.setPreco(preco);
        prato.setCategoria(categoria);

        return pratoRepository.save(prato);
    }

    @Transactional
    public void deletar(Long id) {
        buscarOuLancarErro(id);
        pratoRepository.deleteById(id);
    }

    public Prato buscarOuLancarErro(Long id) {
        return pratoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Prato não encontrado com id: " + id));
    }
}
