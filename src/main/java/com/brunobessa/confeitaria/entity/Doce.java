package com.brunobessa.confeitaria.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "doces")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Doce {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 100)
  private String nome;

  @Column(nullable = false, precision = 10, scale = 2)
  private BigDecimal valor;

  @Column(columnDefinition = "TEXT")
  private String descricao;

  @Column(length = 500)
  private String imagem;

  @Column(nullable = false)
  @Builder.Default
  private Boolean disponivel = true;

  @Column(name = "created_at")
  private LocalDateTime createdAt;

  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

  @PrePersist
  protected void onCreate() {
    createdAt = LocalDateTime.now();
    updatedAt = LocalDateTime.now();
  }

  @PreUpdate
  protected void onUpdate() {
    updatedAt = LocalDateTime.now();
  }

  // Método helper para formatação do valor
  public String getValorFormatado() {
    return String.format("R$ %.2f", valor);
  }

  // Método helper para status de disponibilidade
  public String getStatusDisponibilidade() {
    return disponivel ? "Disponível" : "Indisponível";
  }
}

