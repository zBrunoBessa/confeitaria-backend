package com.brunobessa.confeitaria.controller;

import com.brunobessa.confeitaria.dto.DoceResponseDto;
import com.brunobessa.confeitaria.entity.Doce;
import com.brunobessa.confeitaria.service.DoceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/doces")
@CrossOrigin(origins = "*", maxAge = 3600)
public class DoceUserController {

  @Autowired
  private DoceService doceService;

  // Listar todos os doces disponíveis
  @GetMapping
  public ResponseEntity<?> getAllAvailableDoces(
      @RequestParam(required = false) String orderBy,
      @RequestParam(required = false) String search,
      @RequestParam(required = false) BigDecimal minPrice,
      @RequestParam(required = false) BigDecimal maxPrice) {
    try {
      List<Doce> doces;

      // Aplicar filtros
      if (search != null && !search.trim().isEmpty()) {
        doces = doceService.searchAvailableByKeyword(search.trim());
      } else if (minPrice != null && maxPrice != null) {
        doces = doceService.findAvailableByPriceRange(minPrice, maxPrice);
      } else {
        // Aplicar ordenação
        switch (orderBy != null ? orderBy.toLowerCase() : "nome") {
          case "preco_asc":
            doces = doceService.findAvailableOrderByPriceAsc();
            break;
          case "preco_desc":
            doces = doceService.findAvailableOrderByPriceDesc();
            break;
          case "recentes":
            doces = doceService.findRecentlyCreatedAvailable();
            break;
          default:
            doces = doceService.findAvailableOrderByName();
            break;
        }
      }

      List<DoceResponseDto> docesDto = doces.stream()
          .map(DoceResponseDto::forUser)
          .collect(Collectors.toList());

      Map<String, Object> response = new HashMap<>();
      response.put("doces", docesDto);
      response.put("total", docesDto.size());
      response.put("disponibilidade", "Apenas doces disponíveis");

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("FETCH_ERROR", e.getMessage()));
    }
  }

  // Obter doce específico por ID (apenas se disponível)
  @GetMapping("/{id}")
  public ResponseEntity<?> getDoceById(@PathVariable Long id) {
    try {
      Optional<Doce> doceOpt = doceService.findAvailableById(id);

      if (doceOpt.isEmpty()) {
        return ResponseEntity.notFound().build();
      }

      DoceResponseDto doceDto = DoceResponseDto.forUser(doceOpt.get());
      return ResponseEntity.ok(doceDto);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("FETCH_ERROR", e.getMessage()));
    }
  }

  // Buscar doces por nome
  @GetMapping("/search")
  public ResponseEntity<?> searchDocesByName(@RequestParam String nome) {
    try {
      if (nome == null || nome.trim().isEmpty()) {
        return ResponseEntity.badRequest()
            .body(createErrorResponse("INVALID_SEARCH", "Nome de busca não pode estar vazio"));
      }

      List<Doce> doces = doceService.searchAvailableByName(nome.trim());
      List<DoceResponseDto> docesDto = doces.stream()
          .map(DoceResponseDto::forUser)
          .collect(Collectors.toList());

      Map<String, Object> response = new HashMap<>();
      response.put("doces", docesDto);
      response.put("total", docesDto.size());
      response.put("termoBusca", nome.trim());

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("SEARCH_ERROR", e.getMessage()));
    }
  }

  // Buscar doces por faixa de preço
  @GetMapping("/price-range")
  public ResponseEntity<?> getDocesByPriceRange(
      @RequestParam BigDecimal min,
      @RequestParam BigDecimal max) {
    try {
      if (min == null || max == null || min.compareTo(max) > 0) {
        return ResponseEntity.badRequest()
            .body(createErrorResponse("INVALID_PRICE_RANGE", "Faixa de preço inválida"));
      }

      List<Doce> doces = doceService.findAvailableByPriceRange(min, max);
      List<DoceResponseDto> docesDto = doces.stream()
          .map(DoceResponseDto::forUser)
          .collect(Collectors.toList());

      Map<String, Object> response = new HashMap<>();
      response.put("doces", docesDto);
      response.put("total", docesDto.size());
      response.put("faixaPreco", String.format("R$ %.2f - R$ %.2f", min, max));

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("PRICE_RANGE_ERROR", e.getMessage()));
    }
  }

  // Obter doces mais baratos
  @GetMapping("/cheapest")
  public ResponseEntity<?> getCheapestDoces(@RequestParam(defaultValue = "5") int limit) {
    try {
      List<Doce> doces = doceService.findAvailableOrderByPriceAsc();
      List<DoceResponseDto> docesDto = doces.stream()
          .limit(limit)
          .map(DoceResponseDto::forUser)
          .collect(Collectors.toList());

      Map<String, Object> response = new HashMap<>();
      response.put("doces", docesDto);
      response.put("total", docesDto.size());
      response.put("categoria", "Mais baratos");

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("CHEAPEST_ERROR", e.getMessage()));
    }
  }

  // Obter doces mais caros
  @GetMapping("/expensive")
  public ResponseEntity<?> getMostExpensiveDoces(@RequestParam(defaultValue = "5") int limit) {
    try {
      List<Doce> doces = doceService.findAvailableOrderByPriceDesc();
      List<DoceResponseDto> docesDto = doces.stream()
          .limit(limit)
          .map(DoceResponseDto::forUser)
          .collect(Collectors.toList());

      Map<String, Object> response = new HashMap<>();
      response.put("doces", docesDto);
      response.put("total", docesDto.size());
      response.put("categoria", "Mais caros");

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("EXPENSIVE_ERROR", e.getMessage()));
    }
  }

  // Obter doces recém-adicionados
  @GetMapping("/recent")
  public ResponseEntity<?> getRecentDoces(@RequestParam(defaultValue = "10") int limit) {
    try {
      List<Doce> doces = doceService.findRecentlyCreatedAvailable();
      List<DoceResponseDto> docesDto = doces.stream()
          .limit(limit)
          .map(DoceResponseDto::forUser)
          .collect(Collectors.toList());

      Map<String, Object> response = new HashMap<>();
      response.put("doces", docesDto);
      response.put("total", docesDto.size());
      response.put("categoria", "Recém-adicionados");

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("RECENT_ERROR", e.getMessage()));
    }
  }

  // Estatísticas para usuários
  @GetMapping("/stats")
  public ResponseEntity<?> getDoceStats() {
    try {
      long totalAvailable = doceService.countAvailable();

      Map<String, Object> stats = new HashMap<>();
      stats.put("totalDisponiveis", totalAvailable);
      stats.put("message", "Estatísticas dos doces disponíveis");

      return ResponseEntity.ok(stats);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("STATS_ERROR", e.getMessage()));
    }
  }

  private Map<String, Object> createErrorResponse(String error, String message) {
    Map<String, Object> response = new HashMap<>();
    response.put("error", error);
    response.put("message", message);
    return response;
  }
}
