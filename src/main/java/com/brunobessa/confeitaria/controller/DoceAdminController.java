package com.brunobessa.confeitaria.controller;

import com.brunobessa.confeitaria.dto.DoceCreateDto;
import com.brunobessa.confeitaria.dto.DoceResponseDto;
import com.brunobessa.confeitaria.dto.DoceUpdateDto;
import com.brunobessa.confeitaria.entity.Doce;
import com.brunobessa.confeitaria.service.DoceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/doces")
@PreAuthorize("hasRole('ADMIN')")
@CrossOrigin(origins = "*", maxAge = 3600)
public class DoceAdminController {

  @Autowired
  private DoceService doceService;

  // Dashboard de doces para admin
  @GetMapping("/dashboard")
  public ResponseEntity<?> getDocesDashboard() {
    try {
      long totalDoces = doceService.countAll();
      long docesDisponiveis = doceService.countAvailable();
      long docesIndisponiveis = doceService.countUnavailable();

      Map<String, Object> dashboard = new HashMap<>();
      dashboard.put("totalDoces", totalDoces);
      dashboard.put("docesDisponiveis", docesDisponiveis);
      dashboard.put("docesIndisponiveis", docesIndisponiveis);
      dashboard.put("percentualDisponiveis", totalDoces > 0 ? (docesDisponiveis * 100.0 / totalDoces) : 0);

      return ResponseEntity.ok(dashboard);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("DASHBOARD_ERROR", e.getMessage()));
    }
  }

  // Listar todos os doces (disponíveis e indisponíveis)
  @GetMapping
  public ResponseEntity<?> getAllDoces(
      @RequestParam(required = false) Boolean disponivel,
      @RequestParam(required = false) String search,
      @RequestParam(required = false) BigDecimal minPrice,
      @RequestParam(required = false) BigDecimal maxPrice) {
    try {
      List<Doce> doces;

      if (search != null && !search.trim().isEmpty()) {
        doces = doceService.searchAllByKeyword(search.trim());
      } else if (disponivel != null) {
        doces = doceService.findByAvailability(disponivel);
      } else {
        doces = doceService.findAll();
      }

      List<DoceResponseDto> docesDto = doces.stream()
          .map(DoceResponseDto::new)
          .collect(Collectors.toList());

      Map<String, Object> response = new HashMap<>();
      response.put("doces", docesDto);
      response.put("total", docesDto.size());

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("FETCH_ERROR", e.getMessage()));
    }
  }

  // Obter doce por ID
  @GetMapping("/{id}")
  public ResponseEntity<?> getDoceById(@PathVariable Long id) {
    try {
      Optional<Doce> doceOpt = doceService.findById(id);

      if (doceOpt.isEmpty()) {
        return ResponseEntity.notFound().build();
      }

      DoceResponseDto doceDto = new DoceResponseDto(doceOpt.get());
      return ResponseEntity.ok(doceDto);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("FETCH_ERROR", e.getMessage()));
    }
  }

  // Criar novo doce
  @PostMapping
  public ResponseEntity<?> createDoce(@Valid @RequestBody DoceCreateDto createDto) {
    try {
      Doce doce = doceService.createDoce(createDto);

      Map<String, Object> response = new HashMap<>();
      response.put("message", "Doce criado com sucesso");
      response.put("doce", new DoceResponseDto(doce));

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("CREATE_ERROR", e.getMessage()));
    }
  }

  // Atualizar doce
  @PutMapping("/{id}")
  public ResponseEntity<?> updateDoce(@PathVariable Long id, @Valid @RequestBody DoceUpdateDto updateDto) {
    try {
      Doce doce = doceService.updateDoce(id, updateDto);

      Map<String, Object> response = new HashMap<>();
      response.put("message", "Doce atualizado com sucesso");
      response.put("doce", new DoceResponseDto(doce));

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("UPDATE_ERROR", e.getMessage()));
    }
  }

  // Excluir doce
  @DeleteMapping("/{id}")
  public ResponseEntity<?> deleteDoce(@PathVariable Long id) {
    try {
      doceService.deleteDoce(id);

      Map<String, String> response = new HashMap<>();
      response.put("message", "Doce excluído com sucesso");

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("DELETE_ERROR", e.getMessage()));
    }
  }

  // Alternar disponibilidade do doce
  @PutMapping("/{id}/toggle-availability")
  public ResponseEntity<?> toggleAvailability(@PathVariable Long id) {
    try {
      Doce doce = doceService.toggleAvailability(id);

      Map<String, Object> response = new HashMap<>();
      response.put("message", "Disponibilidade alterada com sucesso");
      response.put("doce", new DoceResponseDto(doce));
      response.put("novoStatus", doce.getStatusDisponibilidade());

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("TOGGLE_ERROR", e.getMessage()));
    }
  }

  // Definir disponibilidade específica
  @PutMapping("/{id}/availability")
  public ResponseEntity<?> setAvailability(@PathVariable Long id, @RequestParam Boolean disponivel) {
    try {
      Doce doce = doceService.setAvailability(id, disponivel);

      Map<String, Object> response = new HashMap<>();
      response.put("message", "Disponibilidade definida com sucesso");
      response.put("doce", new DoceResponseDto(doce));
      response.put("status", doce.getStatusDisponibilidade());

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("AVAILABILITY_ERROR", e.getMessage()));
    }
  }

  // Listar apenas doces disponíveis
  @GetMapping("/available")
  public ResponseEntity<?> getAvailableDoces() {
    try {
      List<Doce> doces = doceService.findByAvailability(true);
      List<DoceResponseDto> docesDto = doces.stream()
          .map(DoceResponseDto::new)
          .collect(Collectors.toList());

      Map<String, Object> response = new HashMap<>();
      response.put("doces", docesDto);
      response.put("total", docesDto.size());
      response.put("status", "Apenas doces disponíveis");

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("AVAILABLE_ERROR", e.getMessage()));
    }
  }

  // Listar apenas doces indisponíveis
  @GetMapping("/unavailable")
  public ResponseEntity<?> getUnavailableDoces() {
    try {
      List<Doce> doces = doceService.findByAvailability(false);
      List<DoceResponseDto> docesDto = doces.stream()
          .map(DoceResponseDto::new)
          .collect(Collectors.toList());

      Map<String, Object> response = new HashMap<>();
      response.put("doces", docesDto);
      response.put("total", docesDto.size());
      response.put("status", "Apenas doces indisponíveis");

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("UNAVAILABLE_ERROR", e.getMessage()));
    }
  }

  // Buscar doces por nome
  @GetMapping("/search")
  public ResponseEntity<?> searchDoces(@RequestParam String nome) {
    try {
      if (nome == null || nome.trim().isEmpty()) {
        return ResponseEntity.badRequest()
            .body(createErrorResponse("INVALID_SEARCH", "Nome de busca não pode estar vazio"));
      }

      List<Doce> doces = doceService.searchByName(nome.trim());
      List<DoceResponseDto> docesDto = doces.stream()
          .map(DoceResponseDto::new)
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

  // Relatórios e estatísticas detalhadas
  @GetMapping("/reports/statistics")
  public ResponseEntity<?> getDetailedStatistics() {
    try {
      long totalDoces = doceService.countAll();
      long docesDisponiveis = doceService.countAvailable();
      long docesIndisponiveis = doceService.countUnavailable();

      List<Doce> todosDoces = doceService.findAll();

      // Estatísticas de preços
      BigDecimal precoMinimo = todosDoces.stream()
          .map(Doce::getValor)
          .min(BigDecimal::compareTo)
          .orElse(BigDecimal.ZERO);

      BigDecimal precoMaximo = todosDoces.stream()
          .map(Doce::getValor)
          .max(BigDecimal::compareTo)
          .orElse(BigDecimal.ZERO);

      double precoMedio = todosDoces.stream()
          .mapToDouble(doce -> doce.getValor().doubleValue())
          .average()
          .orElse(0.0);

      Map<String, Object> statistics = new HashMap<>();
      statistics.put("totalDoces", totalDoces);
      statistics.put("docesDisponiveis", docesDisponiveis);
      statistics.put("docesIndisponiveis", docesIndisponiveis);
      statistics.put("percentualDisponiveis", totalDoces > 0 ? (docesDisponiveis * 100.0 / totalDoces) : 0);
      statistics.put("precoMinimo", precoMinimo);
      statistics.put("precoMaximo", precoMaximo);
      statistics.put("precoMedio", BigDecimal.valueOf(precoMedio));

      return ResponseEntity.ok(statistics);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("STATISTICS_ERROR", e.getMessage()));
    }
  }

  // Ações em lote
  @PutMapping("/batch/availability")
  public ResponseEntity<?> setBatchAvailability(
      @RequestBody List<Long> ids,
      @RequestParam Boolean disponivel) {
    try {
      int processedCount = 0;

      for (Long id : ids) {
        try {
          doceService.setAvailability(id, disponivel);
          processedCount++;
        } catch (Exception e) {
          // Log do erro, mas continua processando os outros
          System.err.println("Erro ao processar doce ID " + id + ": " + e.getMessage());
        }
      }

      Map<String, Object> response = new HashMap<>();
      response.put("message", "Processamento em lote concluído");
      response.put("processados", processedCount);
      response.put("total", ids.size());
      response.put("novoStatus", disponivel ? "Disponível" : "Indisponível");

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("BATCH_ERROR", e.getMessage()));
    }
  }

  private Map<String, Object> createErrorResponse(String error, String message) {
    Map<String, Object> response = new HashMap<>();
    response.put("error", error);
    response.put("message", message);
    return response;
  }
}

