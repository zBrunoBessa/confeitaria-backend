package com.brunobessa.confeitaria.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/public")
@CrossOrigin(origins = "*", maxAge = 3600)
public class PublicController {

  @GetMapping("/")
  public ResponseEntity<?> home() {
    Map<String, Object> response = new HashMap<>();
    response.put("message", "Bem-vindo à API da Confeitaria!");
    response.put("version", "1.0.0");
    response.put("status", "running");
    return ResponseEntity.ok(response);
  }

  @GetMapping("/health")
  public ResponseEntity<?> health() {
    Map<String, Object> response = new HashMap<>();
    response.put("status", "UP");
    response.put("timestamp", java.time.LocalDateTime.now());
    response.put("service", "Confeitaria API");
    return ResponseEntity.ok(response);
  }

  @GetMapping("/info")
  public ResponseEntity<?> info() {
    Map<String, Object> response = new HashMap<>();
    response.put("appName", "Confeitaria Management System");
    response.put("description", "Sistema de gerenciamento para confeitaria com controle de usuários e administradores");
    response.put("version", "1.0.0");
    response.put("features", new String[] {
        "Autenticação JWT",
        "Controle de acesso baseado em roles",
        "Gerenciamento de usuários",
        "Dashboard administrativo",
        "API RESTful"
    });
    return ResponseEntity.ok(response);
  }

  @GetMapping("/routes")
  public ResponseEntity<?> getAvailableRoutes() {
    Map<String, Object> response = new HashMap<>();

    Map<String, String[]> routes = new HashMap<>();

    routes.put("Public Routes", new String[] {
        "GET /api/public/ - Página inicial",
        "GET /api/public/health - Status da aplicação",
        "GET /api/public/info - Informações da aplicação",
        "GET /api/public/routes - Lista de rotas disponíveis",
        "GET /api/doces - Ver todos os doces disponíveis (SEM LOGIN NECESSÁRIO)",
        "GET /api/doces/{id} - Ver doce específico (SEM LOGIN NECESSÁRIO)",
        "GET /api/doces/search?nome=X - Buscar doces (SEM LOGIN NECESSÁRIO)",
        "GET /api/doces/price-range?min=X&max=Y - Filtrar por preço (SEM LOGIN NECESSÁRIO)"
    });

    routes.put("Authentication Routes", new String[] {
        "POST /api/auth/login - Login do usuário",
        "POST /api/auth/register - Registro de novo usuário",
        "POST /api/auth/refresh - Renovar token",
        "GET /api/auth/me - Informações do usuário logado"
    });

    routes.put("User Routes (Requires Authentication)", new String[] {
        "GET /api/user/profile - Perfil do usuário",
        "PUT /api/user/profile - Atualizar perfil",
        "PUT /api/user/change-password - Alterar senha",
        "GET /api/user/dashboard - Dashboard do usuário",
        "GET /api/user/settings - Configurações da conta",
        "GET /api/user/account-info - Informações da conta"
    });

    routes.put("Admin Routes (Requires ADMIN role)", new String[] {
        "GET /api/admin/dashboard - Dashboard administrativo",
        "GET /api/admin/users - Listar todos os usuários",
        "GET /api/admin/users/{id} - Obter usuário por ID",
        "POST /api/admin/users - Criar novo usuário",
        "PUT /api/admin/users/{id} - Atualizar usuário",
        "PUT /api/admin/users/{id}/role - Alterar role do usuário",
        "PUT /api/admin/users/{id}/enable - Ativar usuário",
        "PUT /api/admin/users/{id}/disable - Desativar usuário",
        "DELETE /api/admin/users/{id} - Excluir usuário",
        "GET /api/admin/reports/users-by-role - Relatório por role",
        "GET /api/admin/reports/user-statistics - Estatísticas de usuários",
        "GET /api/admin/settings - Configurações do sistema"
    });

    response.put("routes", routes);
    response.put("authentication", "Use Bearer token no header Authorization para rotas protegidas");

    return ResponseEntity.ok(response);
  }
}
