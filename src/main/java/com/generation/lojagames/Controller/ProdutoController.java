package com.generation.lojagames.Controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.generation.lojagames.model.Produto;
import com.generation.lojagames.repository.CategoriaRepository;
import com.generation.lojagames.repository.ProdutoRepository;

import jakarta.validation.Valid;

@RestController // para permitir edições do frontend
@RequestMapping("/produtos") // mapeamento da url")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class ProdutoController {

	@Autowired // autonomia para o spring fazer a injeção de dependência
	private ProdutoRepository produtoRepository;

	@Autowired
	private CategoriaRepository categoriaRepository;

	@GetMapping // lista todos os produtos
	public ResponseEntity<List<Produto>> getAll() {
		return ResponseEntity.ok(produtoRepository.findAll());
	}

	@GetMapping("/{id}") // get mapping é uma saída quando procura pelo id
	public ResponseEntity<Produto> getById(@PathVariable Long id) {
		return produtoRepository.findById(id).map(resposta -> ResponseEntity.ok(resposta))
				.orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
	}

	@GetMapping("/nome/{nome}") // listar por nome
	public ResponseEntity<List<Produto>> getAllByNome(@PathVariable String nome) {
		return ResponseEntity.ok(produtoRepository.findAllByNomeContainingIgnoreCase(nome));
	}

	/*
	 * @PostMapping // criar produto public ResponseEntity<Produto>
	 * post(@Valid @RequestBody Produto produto){ produto.setId(null); return
	 * ResponseEntity.status(HttpStatus.CREATED).body(produtoRepository.save(produto
	 * )); }
	 */

	@PostMapping // criar produto com conexão com o tema, substitui o de cima que é sem
					// associação
	public ResponseEntity<Produto> post(@Valid @RequestBody Produto produto) {
		if (categoriaRepository.existsById(produto.getCategoria().getId())) { // checa o tema e a postagem
			produto.setId(null); // para garantir que a postagem será nova
			return ResponseEntity.status(HttpStatus.CREATED).body(produtoRepository.save(produto));
		}
		throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A categoria não existe!", null);
	}

	/*
	 * @PutMapping // atualizar produto public ResponseEntity<Produto>
	 * put(@Valid @RequestBody Produto produto){ return
	 * produtoRepository.findById(produto.getId()) .map(resposta ->
	 * ResponseEntity.status(HttpStatus.OK).body(produtoRepository.save(produto)))
	 * .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build()); }
	 */

	@PutMapping // atuaçizar produto com associação com o tema
	public ResponseEntity<Produto> put(@Valid @RequestBody Produto produto) {

		if (categoriaRepository.existsById(produto.getId())) {
			if (produtoRepository.existsById(produto.getCategoria().getId())) {// checa o tema e a postagem

				produto.setId(null); // para garantir que a postagem será nova
				return ResponseEntity.status(HttpStatus.CREATED).body(produtoRepository.save(produto));
			}
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A categoria não existe!", null);
		}

		return ResponseEntity.notFound().build();
	}

	@ResponseStatus(HttpStatus.NO_CONTENT) // deletar produto
	@DeleteMapping("/{id}")
	public void delete(@PathVariable Long id) {
		Optional<Produto> produto = produtoRepository.findById(id);
		if (produto.isEmpty())
			throw new ResponseStatusException(HttpStatus.NOT_FOUND);
		produtoRepository.deleteById(id);
	}
	
	//Extra encontrar preço maior do que 500,00
	@GetMapping("/preco-maior-que-500")
	public ResponseEntity<List<Produto>> getAllByPrecoMaiorQue500() {
	    List<Produto> produtos = produtoRepository.findByPrecoGreaterThan(new BigDecimal("500.00"));
	    return ResponseEntity.ok(produtos);
	}
	
	//Extra encontrar preço menor do que 500,00
	@GetMapping("/preco-menor-que-500")
	public ResponseEntity<List<Produto>> getAllByPrecoMenorQue500() {
	    List<Produto> produtos = produtoRepository.findByPrecoLessThan(new BigDecimal("500.00"));
	    return ResponseEntity.ok(produtos);
	}
	
}
    
