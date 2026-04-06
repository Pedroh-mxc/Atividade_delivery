package com.delivery.service;

import com.delivery.exception.RecursoNaoEncontradoException;
import com.delivery.exception.RegraNegocioException;
import com.delivery.model.Categoria;
import com.delivery.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional
    public Categoria criar(String nome) {
        if (categoriaRepository.existsByNome(nome)) {
            throw new RegraNegocioException("Já existe uma categoria com o nome: " + nome);
        }
        return categoriaRepository.save(new Categoria(nome));
    }

    @Transactional(readOnly = true)
    public List<Categoria> listarTodos() {
        return categoriaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Categoria buscarPorId(Long id) {
        return buscarOuLancarErro(id);
    }

    @Transactional
    public Categoria atualizar(Long id, String nome) {
        Categoria categoria = buscarOuLancarErro(id);

        boolean nomeAlterado = !categoria.getNome().equalsIgnoreCase(nome);
        if (nomeAlterado && categoriaRepository.existsByNome(nome)) {
            throw new RegraNegocioException("Já existe uma categoria com o nome: " + nome);
        }

        categoria.setNome(nome);
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public void deletar(Long id) {
        buscarOuLancarErro(id);
        categoriaRepository.deleteById(id);
    }

    public Categoria buscarOuLancarErro(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada com id: " + id));
    }
}
