package com.brunobessa.confeitaria.dto;

import com.brunobessa.confeitaria.entity.Doce;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoceResponseDto {

  private Long id;
  private String nome;
  private BigDecimal valor;
  private String valorFormatado;
  private String descricao;
  private String imagem;
  private Boolean disponivel;
  private String statusDisponibilidade;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  // Construtor para conversão da entidade
  public DoceResponseDto(Doce doce) {
    this.id = doce.getId();
    this.nome = doce.getNome();
    this.valor = doce.getValor();
    this.valorFormatado = doce.getValorFormatado();
    this.descricao = doce.getDescricao();
    this.imagem = doce.getImagem();
    this.disponivel = doce.getDisponivel();
    this.statusDisponibilidade = doce.getStatusDisponibilidade();
    this.createdAt = doce.getCreatedAt();
    this.updatedAt = doce.getUpdatedAt();
  }

  // Construtor simplificado para usuários (sem timestamps)
  public static DoceResponseDto forUser(Doce doce) {
    DoceResponseDto dto = new DoceResponseDto();
    dto.setId(doce.getId());
    dto.setNome(doce.getNome());
    dto.setValor(doce.getValor());
    dto.setValorFormatado(doce.getValorFormatado());
    dto.setDescricao(doce.getDescricao());
    dto.setImagem(doce.getImagem());
    dto.setDisponivel(doce.getDisponivel());
    dto.setStatusDisponibilidade(doce.getStatusDisponibilidade());
    return dto;
  }
}

