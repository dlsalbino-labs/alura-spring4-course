package br.com.alura.ecommerce.repository;

import br.com.alura.ecommerce.entity.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TodosProdutos extends JpaRepository<Produto, Long> {
}
