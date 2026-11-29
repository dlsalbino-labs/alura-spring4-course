package br.com.alura.ecommerce.service;

import br.com.alura.ecommerce.entity.Produto;
import br.com.alura.ecommerce.exception.ProdutoNaoEncontradoException;
import br.com.alura.ecommerce.repository.TodosProdutos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProdutoService {

    private static final Logger logger = LoggerFactory.getLogger(ProdutoService.class);

    private final TodosProdutos repositorio;

    public ProdutoService(TodosProdutos repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional
    public Produto criar(Produto produto) {
        logger.info("evento=produto_service_criar_inicio nome={}", produto.getNome());
        var salvo = repositorio.save(produto);
        logger.info("evento=produto_service_criar_sucesso produtoId={} nome={}", salvo.getId(), salvo.getNome());
        return salvo;
    }

    @Transactional(readOnly = true)
    public List<Produto> listarTodos() {
        var produtos = repositorio.findAll();
        logger.info("evento=produto_service_listar total={}", produtos.size());
        return produtos;
    }

    @Transactional(readOnly = true)
    public Produto buscarPorId(Long id) {
        logger.info("evento=produto_service_buscar_inicio produtoId={}", id);
        return repositorio.findById(id)
                .orElseThrow(() -> {
                    logger.warn("evento=produto_service_nao_encontrado produtoId={}", id);
                    return new ProdutoNaoEncontradoException("Produto não encontrado: " + id);
                });
    }
}