package com.davidbrito.api_estoque.service;

import com.davidbrito.api_estoque.dto.ItemVendaRequestDTO;
import com.davidbrito.api_estoque.dto.VendaRequestDTO;
import com.davidbrito.api_estoque.dto.VendaResponseDTO;
import com.davidbrito.api_estoque.entity.Produto;
import com.davidbrito.api_estoque.entity.Venda;
import com.davidbrito.api_estoque.exception.RecursoNaoEncontradoException;
import com.davidbrito.api_estoque.exception.RegraNegocioException;
import com.davidbrito.api_estoque.repository.ProdutoRepository;
import com.davidbrito.api_estoque.repository.VendaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class VendaServiceTest {

    @Mock
    private VendaRepository vendaRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private VendaService vendaService;

    private Produto criarProduto(Long id, String nome, String custo, String venda, int estoque){
        Produto produto = new Produto();
        produto.setId(id);
        produto.setNome(nome);
        produto.setPrecoCusto(new BigDecimal(custo));
        produto.setPrecoVenda(new BigDecimal(venda));
        produto.setQuantidadeEstoque(estoque);
        return produto;
    }

    @Test
    @DisplayName("Deve registra a venda, calcular total e lucro e dar baixa no estoque")
    void deveRegistraVendaComUmItem(){
        // Preparar
        Produto arroz = criarProduto(1L, "Arroz", "18.50", "24.90", 50);
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(arroz));
        when(vendaRepository.save(any(Venda.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        VendaRequestDTO dados = new VendaRequestDTO(List.of(new ItemVendaRequestDTO(1L,2)));

        // Executar
        VendaResponseDTO resposta = vendaService.registrar(dados);

        // Verificar
        assertThat(resposta.valorTotal()).isEqualByComparingTo("49.80");
        assertThat(resposta.lucroTotal()).isEqualByComparingTo("12.80");
        assertThat(resposta.itens()).hasSize(1);
        assertThat(arroz.getQuantidadeEstoque()).isEqualTo(48);
        verify(vendaRepository).save(any(Venda.class));

    }

    @Test
    @DisplayName("Deve somar total e lucro de vários itens")
    void deveRegistrarVendaComVariosItens(){
        Produto arroz = criarProduto(1L, "Arroz", "18.50", "24.90", 50);
        Produto refrigerante = criarProduto(2L, "Refrigerante", "6.50", "9.99", 30);
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(arroz));
        when(produtoRepository.findById(2L)).thenReturn(Optional.of(refrigerante));
        when(vendaRepository.save(any(Venda.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        VendaRequestDTO dados = new VendaRequestDTO(List.of(
                new ItemVendaRequestDTO(1L, 2),
                new ItemVendaRequestDTO(2L, 3)
        ));

        VendaResponseDTO resposta =  vendaService.registrar(dados);

        assertThat(resposta.valorTotal()).isEqualByComparingTo("79.77");
        assertThat(resposta.lucroTotal()).isEqualByComparingTo("23.27");
        assertThat(arroz.getQuantidadeEstoque()).isEqualTo(48);
        assertThat(refrigerante.getQuantidadeEstoque()).isEqualTo(27);
    }

    @Test
    @DisplayName("deve recusar a venda quando o estoque é insuficiente")
    void deveLancarExcecaoQuandoEstoqueInsuficiente(){
        Produto arroz = criarProduto(1L, "Arroz", "18.50", "24.90", 5);
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(arroz));

        VendaRequestDTO dados = new VendaRequestDTO(List.of(new ItemVendaRequestDTO(1L, 10)));

        assertThatThrownBy(() -> vendaService.registrar(dados))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Estoque insuficiente");

        assertThat(arroz.getQuantidadeEstoque()).isEqualTo(5);
        verify(vendaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve recusar a venda quando o produto não existe")
    void deveLancarExcecaoQuandoProdutoNaoExiste(){
        when(produtoRepository.findById(99L)).thenReturn(Optional.empty());

        VendaRequestDTO dados = new VendaRequestDTO(List.of(new ItemVendaRequestDTO(99L, 1)));

        assertThatThrownBy(()-> vendaService.registrar(dados))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("Produto não encontrado");

        verify(vendaRepository,never()).save(any());
    }
}
