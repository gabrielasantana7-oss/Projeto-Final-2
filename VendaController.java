package com.sistemapdv.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/vendas")
public class VendaController {

    // Criando uma estrutura leve de dados dentro do próprio arquivo (substitui o Produto.java)
    public record ProdutoDTO(String nome, double preco, int estoque) {}

    // Simulação de um banco de dados na memória usando as propriedades que você pediu
    private final Map<Long, ProdutoDTO> bancoDeDadosSimulado = new HashMap<>() {{
        put(1L, new ProdutoDTO("Arroz 5kg", 24.90, 50));
        put(2L, new ProdutoDTO("Feijão Carioca 1kg", 8.50, 30));
        put(3L, new ProdutoDTO("Óleo de Soja", 6.20, 0)); // Estoque zerado para teste
    }};

    /**
     * 1. BUSCAR PRODUTO PARA A FRENTE DE LOJA
     * O operador bipe ou digita o ID, o sistema retorna Nome, Preço e Estoque.
     */
    @GetMapping("/produto/{id}")
    public ResponseEntity<?> buscarProduto(@PathVariable Long id) {
        ProdutoDTO produto = bancoDeDadosSimulado.get(id);

        if (produto == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Produto não cadastrado no sistema.");
        }

        return ResponseEntity.ok(produto);
    }

    /**
     * 2. REGISTRAR VENDA NA FRENTE DE LOJA
     * Recebe o ID e a quantidade que o cliente está levando, valida o estoque e atualiza.
     */
    @PostMapping("/vender")
    public ResponseEntity<String> realizarVenda(@RequestParam Long produtoId, @RequestParam int quantidadeVendida) {
        ProdutoDTO produto = bancoDeDadosSimulado.get(produtoId);

        // Validação 1: O produto existe?
        if (produto == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Erro: Produto não encontrado.");
        }

        // Validação 2: Tem estoque suficiente?
        if (produto.estoque() < quantidadeVendida) {
            return ResponseEntity.badRequest().body("Erro: Estoque insuficiente! Disponível: " + produto.estoque());
        }

        // Lógica de Venda: Atualiza o estoque subtraindo a quantidade vendida
        int novoEstoque = produto.estoque() - quantidadeVendida;
        ProdutoDTO produtoAtualizado = new ProdutoDTO(produto.nome(), produto.preco(), novoEstoque);

        // Salva a alteração no "banco"
        bancoDeDadosSimulado.put(produtoId, produtoAtualizado);

        // Calcula o valor total daquela linha da venda
        double valorTotal = produto.preco() * quantidadeVendida;

        return ResponseEntity.ok(String.format(
                "Item adicionado! %d x %s (Total: R$ %.2f). Novo estoque: %d",
                quantidadeVendida, produto.nome(), valorTotal, novoEstoque
        ));
    }
}