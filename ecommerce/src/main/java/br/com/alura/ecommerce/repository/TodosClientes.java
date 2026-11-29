package br.com.alura.ecommerce.repository;

import br.com.alura.ecommerce.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TodosClientes extends JpaRepository<Cliente, Long> {
}
