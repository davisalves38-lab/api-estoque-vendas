package com.davidbrito.api_estoque.service;

import com.davidbrito.api_estoque.dto.ProdutoRequestDTO;
import com.davidbrito.api_estoque.dto.ProdutoResponseDTO;
import com.davidbrito.api_estoque.entity.Categoria;
import com.davidbrito.api_estoque.entity.Produto;
import com.davidbrito.api_estoque.exception.RecursoNaoEncontradoException;
import com.davidbrito.api_estoque.exception.RegraNegocioException;
import com.davidbrito.api_estoque.repository.CategoriaRepository;
import com.davidbrito.api_estoque.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProdutoServiceTest {

    @Mock
    private ProdutoRepository repository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private ProdutoService produtoService;

    private Categoria mercearia;

    @BeforeEach
    void prepararCategoria(){
        mercearia = new Categoria();
        mercearia.setId(1L);
        mercearia.setNome("Mercearia");
    }

    private ProdutoRequestDTO criarDados(String custo, String venda, Long categoriaId){
        return new ProdutoRequestDTO("Arroz", "Pacote 5kg",
                new BigDecimal(custo), new BigDecimal(venda), 50, categoriaId);
    }

    @Test
    @DisplayName("Deve cadastrar o produto com a categoria informada")
    void deveCriarProduto(){
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(mercearia));
        when(repository.save(any(Produto.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        ProdutoResponseDTO resposta =  produtoService.criar(criarDados("18.50", "24.90", 1L));

        assertThat(resposta.nome()).isEqualTo("Arroz");
        assertThat(resposta.precoVenda()).isEqualByComparingTo("24.90");
        assertThat(resposta.categoria().nome()).isEqualTo("Mercearia");
        verify(repository).save(any(Produto.class));
    }

    @Test
    @DisplayName("Deve aceitar preço de venda igual ao preço de custo")
    void deveAceitarPrecoVendaIgualAoCusto(){
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(mercearia));
        when(repository.save(any(Produto.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        ProdutoResponseDTO resposta = produtoService.criar(criarDados("20.00","20.00", 1L));

        assertThat(resposta.precoVenda()).isEqualByComparingTo("20.00");
    }

    @Test
    @DisplayName("Deve recusar preço de venda menor que o preço de custo")
    void deveRecusarPrecoVendaMenorQueCusto(){
        assertThatThrownBy(()-> produtoService.criar(criarDados("20.00","15.00", 1L)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("O preço de venda não pode ser menor que o preço de custo");

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Deve recusar cadastro com categoria inexistente")
    void deveRecusarCategoriaInexistente(){
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(()-> produtoService.criar(criarDados("18.50","24.90",99L)))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("Categoria não encontrada");

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Deve lançar exceção ao buscar produto inexistente")
    void deveLancarExcecaoAoBuscarProdutoInexistente(){
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(()-> produtoService.buscarPorId(99L))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessage("Produto não encontrado com id 99");
    }

    @Test
    @DisplayName("Não deve excluir produto inexistente")
    void naoDeveExcluirProdutoInexistente(){
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(()-> produtoService.excluir(99L))
                .isInstanceOf(RecursoNaoEncontradoException.class);

        verify(repository, never()).delete(any());
    }
}
