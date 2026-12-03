package br.com.alura.ecommerce.repository;

import br.com.alura.ecommerce.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TodosPedidos extends JpaRepository<Pedido, Long> {

    List<Pedido> findByClienteId(Long clienteId);
}
