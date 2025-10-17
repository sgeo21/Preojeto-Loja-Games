package com.generation.lojagames.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.generation.lojagames.model.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
	
	public List<Produto> findAllByNomeContainingIgnoreCase(String nome);
	
	//tentativa desafio preç 
	List<Produto> findByPrecoGreaterThan(BigDecimal preco);
	
	List<Produto> findByPrecoLessThan(BigDecimal preco);

}
