package com.brunobessa.confeitaria.config;

import com.brunobessa.confeitaria.dto.DoceCreateDto;
import com.brunobessa.confeitaria.dto.DoceUpdateDto;
import com.brunobessa.confeitaria.dto.UserRegistrationDto;
import com.brunobessa.confeitaria.entity.Doce;
import com.brunobessa.confeitaria.entity.User;
import com.brunobessa.confeitaria.service.DoceService;
import com.brunobessa.confeitaria.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {

  @Autowired
  private UserService userService;

  @Autowired
  private DoceService doceService;

  @Override
  public void run(String... args) throws Exception {
    initializeDefaultUsers();
    initializeDefaultDoces();
  }

  private void initializeDefaultUsers() {
    try {
      // Criar usuário administrador padrão
      if (!userService.existsByUsername("admin")) {
        UserRegistrationDto adminDto = new UserRegistrationDto();
        adminDto.setUsername("admin");
        adminDto.setEmail("admin@confeitaria.com");
        adminDto.setPassword("admin123");
        adminDto.setFirstName("Administrator");
        adminDto.setLastName("System");
        adminDto.setRole(User.Role.ADMIN);

        userService.createUser(adminDto);
        System.out.println("✓ Default admin user created: admin / admin123");
      } else {
        System.out.println("✓ Default admin user already exists");
      }

      // Criar usuário comum para teste
      if (!userService.existsByUsername("user")) {
        UserRegistrationDto userDto = new UserRegistrationDto();
        userDto.setUsername("user");
        userDto.setEmail("user@confeitaria.com");
        userDto.setPassword("user123");
        userDto.setFirstName("Test");
        userDto.setLastName("User");
        userDto.setRole(User.Role.USER);

        userService.createUser(userDto);
        System.out.println("✓ Default test user created: user / user123");
      } else {
        System.out.println("✓ Default test user already exists");
      }

      // Criar mais usuários de exemplo
      if (!userService.existsByUsername("maria")) {
        UserRegistrationDto mariaDto = new UserRegistrationDto();
        mariaDto.setUsername("maria");
        mariaDto.setEmail("maria@example.com");
        mariaDto.setPassword("maria123");
        mariaDto.setFirstName("Maria");
        mariaDto.setLastName("Silva");
        mariaDto.setRole(User.Role.USER);

        userService.createUser(mariaDto);
        System.out.println("✓ Example user created: maria / maria123");
      }

      if (!userService.existsByUsername("joao")) {
        UserRegistrationDto joaoDto = new UserRegistrationDto();
        joaoDto.setUsername("joao");
        joaoDto.setEmail("joao@example.com");
        joaoDto.setPassword("joao123");
        joaoDto.setFirstName("João");
        joaoDto.setLastName("Santos");
        joaoDto.setRole(User.Role.USER);

        userService.createUser(joaoDto);
        System.out.println("✓ Example user created: joao / joao123");
      }

      // Mostrar estatísticas finais
      long totalUsers = userService.findAllUsers().size();
      long totalAdmins = userService.countUsersByRole(User.Role.ADMIN);
      long totalRegularUsers = userService.countUsersByRole(User.Role.USER);

      System.out.println("\n=== DATABASE INITIALIZED ===");
      System.out.println("Total Users: " + totalUsers);
      System.out.println("Administrators: " + totalAdmins);
      System.out.println("Regular Users: " + totalRegularUsers);
      System.out.println("============================");

    } catch (Exception e) {
      System.err.println("Error initializing default users: " + e.getMessage());
      e.printStackTrace();
    }
  }

  private void initializeDefaultDoces() {
    try {
      if (doceService.countAll() > 0) {
        System.out.println("✓ Doces já existem no banco de dados (sincronizando imagens)");
      }

      // Criar/atualizar doces de exemplo
      createOrUpdateDoce("Brigadeiro Gourmet", new BigDecimal("3.50"),
          "Delicioso brigadeiro feito com chocolate belga e granulado premium",
          "https://tudosobrebrigadeirogourmet.com/wp-content/uploads/2016/11/13-receitas-de-brigadeiros-gourmet-faceis.webp",
          true);

      createOrUpdateDoce("Beijinho de Coco", new BigDecimal("3.00"),
          "Tradicional beijinho com coco ralado fresco e leite condensado",
          "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQpEzSPHejRuiwX8decKGUk6WWaxTo_EsjofQ&s", true);

      createOrUpdateDoce("Trufa de Morango", new BigDecimal("4.50"),
          "Trufa cremosa com recheio de morango e cobertura de chocolate branco",
          "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSX6xra3MR9WWaEk4HaZ30Atm_EPbIrf5bHPg&s", true);

      createOrUpdateDoce("Quindim", new BigDecimal("5.00"),
          "Quindim caseiro feito com ovos frescos e coco",
          "https://guiadacozinha.com.br/wp-content/uploads/2019/11/quindim-de-padaria.jpg", true);

      // Mostrar estatísticas finais
      long totalDoces = doceService.countAll();
      long docesDisponiveis = doceService.countAvailable();
      long docesIndisponiveis = doceService.countUnavailable();

      System.out.println("\n=== DOCES INICIALIZADOS ===");
      System.out.println("Total de Doces: " + totalDoces);
      System.out.println("Doces Disponíveis: " + docesDisponiveis);
      System.out.println("Doces Indisponíveis: " + docesIndisponiveis);
      System.out.println("===========================");

    } catch (Exception e) {
      System.err.println("Error initializing default doces: " + e.getMessage());
      e.printStackTrace();
    }
  }

  private void createOrUpdateDoce(String nome, BigDecimal valor, String descricao, String imagem,
      Boolean disponivel) {
    try {
      Optional<Doce> existingDoce = doceService.findByNomeIgnoreCase(nome);
      if (existingDoce.isPresent()) {
        DoceUpdateDto updateDto = new DoceUpdateDto();
        updateDto.setNome(nome);
        updateDto.setValor(valor);
        updateDto.setDescricao(descricao);
        updateDto.setImagem(imagem);
        updateDto.setDisponivel(disponivel);

        doceService.updateDoce(existingDoce.get().getId(), updateDto);
        System.out.println(
            "✓ Doce atualizado: " + nome + " - " + valor.toString() + (disponivel ? " (Disponível)" : " (Indisponível)"));
      } else {
        DoceCreateDto doceDto = new DoceCreateDto();
        doceDto.setNome(nome);
        doceDto.setValor(valor);
        doceDto.setDescricao(descricao);
        doceDto.setImagem(imagem);
        doceDto.setDisponivel(disponivel);

        doceService.createDoce(doceDto);
        System.out.println(
            "✓ Doce criado: " + nome + " - " + valor.toString() + (disponivel ? " (Disponível)" : " (Indisponível)"));
      }
    } catch (Exception e) {
      System.err.println("Error creating doce " + nome + ": " + e.getMessage());
    }
  }
}
