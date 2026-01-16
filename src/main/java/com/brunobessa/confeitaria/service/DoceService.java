package com.brunobessa.confeitaria.service;

import com.brunobessa.confeitaria.dto.DoceCreateDto;
import com.brunobessa.confeitaria.dto.DoceUpdateDto;
import com.brunobessa.confeitaria.entity.Doce;
import com.brunobessa.confeitaria.repository.DoceRepository;
import com.brunobessa.confeitaria.exception.DoceNotFoundException;
import com.brunobessa.confeitaria.exception.DoceAlreadyExistsException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DoceService {

  @Autowired
  private DoceRepository doceRepository;

  // Métodos para usuários comuns (apenas doces disponíveis)
  @Transactional(readOnly = true)
  public List<Doce> findAllAvailable() {
    return doceRepository.findByDisponivelTrue();
  }

  @Transactional(readOnly = true)
  public Optional<Doce> findAvailableById(Long id) {
    return doceRepository.findById(id)
        .filter(Doce::getDisponivel);
  }

  @Transactional(readOnly = true)
  public List<Doce> searchAvailableByName(String nome) {
    return doceRepository.findByNomeContainingIgnoreCaseAndDisponivelTrue(nome);
  }

  @Transactional(readOnly = true)
  public List<Doce> findAvailableByPriceRange(BigDecimal valorMin, BigDecimal valorMax) {
    return doceRepository.findByValorBetweenAndDisponivelTrue(valorMin, valorMax);
  }

  @Transactional(readOnly = true)
  public List<Doce> findAvailableOrderByPriceAsc() {
    return doceRepository.findByDisponivelTrueOrderByValorAsc();
  }

  @Transactional(readOnly = true)
  public List<Doce> findAvailableOrderByPriceDesc() {
    return doceRepository.findByDisponivelTrueOrderByValorDesc();
  }

  @Transactional(readOnly = true)
  public List<Doce> findAvailableOrderByName() {
    return doceRepository.findByDisponivelTrueOrderByNomeAsc();
  }

  @Transactional(readOnly = true)
  public List<Doce> findRecentlyCreatedAvailable() {
    return doceRepository.findRecentlyCreatedAvailable();
  }

  @Transactional(readOnly = true)
  public List<Doce> searchAvailableByKeyword(String keyword) {
    return doceRepository.searchAvailableByKeyword(keyword);
  }

  @Transactional(readOnly = true)
  public long countAvailable() {
    return doceRepository.countByDisponivelTrue();
  }

  // Métodos para administradores (todos os doces)
  @Transactional(readOnly = true)
  public List<Doce> findAll() {
    return doceRepository.findAll();
  }

  @Transactional(readOnly = true)
  public Optional<Doce> findById(Long id) {
    return doceRepository.findById(id);
  }

  @Transactional(readOnly = true)
  public List<Doce> findByAvailability(Boolean disponivel) {
    return doceRepository.findByDisponivel(disponivel);
  }

  @Transactional(readOnly = true)
  public List<Doce> searchByName(String nome) {
    return doceRepository.findByNomeContainingIgnoreCase(nome);
  }

  @Transactional(readOnly = true)
  public List<Doce> searchAllByKeyword(String keyword) {
    return doceRepository.searchAllByKeyword(keyword);
  }

  @Transactional(readOnly = true)
  public long countAll() {
    return doceRepository.count();
  }

  @Transactional(readOnly = true)
  public long countUnavailable() {
    return doceRepository.countByDisponivelFalse();
  }

  // CRUD para administradores
  public Doce createDoce(DoceCreateDto createDto) {
    // Verificar se já existe doce com o mesmo nome
    if (doceRepository.existsByNomeIgnoreCase(createDto.getNome())) {
      throw new DoceAlreadyExistsException("Já existe um doce com o nome: " + createDto.getNome());
    }

    Doce doce = Doce.builder()
        .nome(createDto.getNome())
        .valor(createDto.getValor())
        .descricao(createDto.getDescricao())
        .imagem(createDto.getImagem())
        .disponivel(createDto.getDisponivel() != null ? createDto.getDisponivel() : true)
        .build();

    return doceRepository.save(doce);
  }

  public Doce updateDoce(Long id, DoceUpdateDto updateDto) {
    Doce doce = doceRepository.findById(id)
        .orElseThrow(() -> new DoceNotFoundException("Doce não encontrado com ID: " + id));

    // Verificar se o novo nome já existe em outro doce
    if (updateDto.getNome() != null && !updateDto.getNome().equalsIgnoreCase(doce.getNome())) {
      if (doceRepository.existsByNomeIgnoreCase(updateDto.getNome())) {
        throw new DoceAlreadyExistsException("Já existe um doce com o nome: " + updateDto.getNome());
      }
    }

    // Atualizar apenas os campos não nulos
    if (updateDto.getNome() != null) {
      doce.setNome(updateDto.getNome());
    }
    if (updateDto.getValor() != null) {
      doce.setValor(updateDto.getValor());
    }
    if (updateDto.getDescricao() != null) {
      doce.setDescricao(updateDto.getDescricao());
    }
    if (updateDto.getImagem() != null) {
      doce.setImagem(updateDto.getImagem());
    }
    if (updateDto.getDisponivel() != null) {
      doce.setDisponivel(updateDto.getDisponivel());
    }

    return doceRepository.save(doce);
  }

  public void deleteDoce(Long id) {
    if (!doceRepository.existsById(id)) {
      throw new DoceNotFoundException("Doce não encontrado com ID: " + id);
    }
    doceRepository.deleteById(id);
  }

  public Doce toggleAvailability(Long id) {
    Doce doce = doceRepository.findById(id)
        .orElseThrow(() -> new DoceNotFoundException("Doce não encontrado com ID: " + id));

    doce.setDisponivel(!doce.getDisponivel());
    return doceRepository.save(doce);
  }

  public Doce setAvailability(Long id, Boolean disponivel) {
    Doce doce = doceRepository.findById(id)
        .orElseThrow(() -> new DoceNotFoundException("Doce não encontrado com ID: " + id));

    doce.setDisponivel(disponivel);
    return doceRepository.save(doce);
  }

  @Transactional(readOnly = true)
  public boolean existsByNome(String nome) {
    return doceRepository.existsByNomeIgnoreCase(nome);
  }

  @Transactional(readOnly = true)
  public Optional<Doce> findByNomeIgnoreCase(String nome) {
    return doceRepository.findByNomeIgnoreCase(nome);
  }
}

