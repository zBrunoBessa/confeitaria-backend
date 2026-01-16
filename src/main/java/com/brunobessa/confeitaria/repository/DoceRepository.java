package com.brunobessa.confeitaria.repository;

import com.brunobessa.confeitaria.entity.Doce;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface DoceRepository extends JpaRepository<Doce, Long> {

  // Buscar apenas doces disponíveis (para usuários comuns)
  List<Doce> findByDisponivelTrue();

  // Buscar doces indisponíveis (para administradores)
  List<Doce> findByDisponivelFalse();

  // Buscar por disponibilidade
  List<Doce> findByDisponivel(Boolean disponivel);

  // Buscar por nome (case insensitive)
  List<Doce> findByNomeContainingIgnoreCase(String nome);

  // Buscar doces disponíveis por nome
  List<Doce> findByNomeContainingIgnoreCaseAndDisponivelTrue(String nome);

  // Buscar por faixa de preço
  List<Doce> findByValorBetween(BigDecimal valorMin, BigDecimal valorMax);

  // Buscar doces disponíveis por faixa de preço
  List<Doce> findByValorBetweenAndDisponivelTrue(BigDecimal valorMin, BigDecimal valorMax);

  // Contar doces disponíveis
  long countByDisponivelTrue();

  // Contar doces indisponíveis
  long countByDisponivelFalse();

  // Buscar doces ordenados por preço
  List<Doce> findByDisponivelTrueOrderByValorAsc();

  List<Doce> findByDisponivelTrueOrderByValorDesc();

  // Buscar doces ordenados por nome
  List<Doce> findByDisponivelTrueOrderByNomeAsc();

  // Buscar doces criados recentemente
  @Query("SELECT d FROM Doce d WHERE d.disponivel = true ORDER BY d.createdAt DESC")
  List<Doce> findRecentlyCreatedAvailable();

  // Buscar por palavra-chave na descrição
  @Query("SELECT d FROM Doce d WHERE d.disponivel = true AND " +
      "(LOWER(d.nome) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
      "LOWER(d.descricao) LIKE LOWER(CONCAT('%', :keyword, '%')))")
  List<Doce> searchAvailableByKeyword(@Param("keyword") String keyword);

  // Buscar todos com palavra-chave (para admin)
  @Query("SELECT d FROM Doce d WHERE " +
      "(LOWER(d.nome) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
      "LOWER(d.descricao) LIKE LOWER(CONCAT('%', :keyword, '%')))")
  List<Doce> searchAllByKeyword(@Param("keyword") String keyword);

  // Verificar se existe doce com nome específico
  boolean existsByNomeIgnoreCase(String nome);

  // Buscar por nome exato (case insensitive)
  Optional<Doce> findByNomeIgnoreCase(String nome);
}

