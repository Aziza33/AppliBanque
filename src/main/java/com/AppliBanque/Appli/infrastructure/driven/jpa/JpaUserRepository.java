package com.AppliBanque.Appli.infrastructure.driven.jpa;

import com.AppliBanque.Appli.domain.model.User;
import com.AppliBanque.Appli.domain.port.UserRepository;

import org.springframework.stereotype.Repository;

import java.util.Optional;

// Adaptateur entre le domaine et Spring Data JPA.
@Repository
public class JpaUserRepository implements UserRepository {

    // ========================================
    // 1. DÉCLARATION DE LA DÉPENDANCE
    // ========================================

    private final JpaUserSpringRepository springRepository;

    // ========================================
    // 2. INJECTION DE LA DÉPENDANCE
    // ========================================

    public JpaUserRepository(
            JpaUserSpringRepository springRepository
    ) {
        this.springRepository = springRepository;
    }

    // ========================================
    // 3. ENREGISTRER UN UTILISATEUR
    // ========================================

    @Override
    public User save(User user) {

        UserEntity entity = toEntity(user);

        UserEntity savedEntity = springRepository.save(entity);

        return toDomain(savedEntity);
    }

    // ========================================
    // 4. RECHERCHER PAR IDENTIFIANT
    // ========================================

    @Override
    public Optional<User> findById(String id) {

        return springRepository.findById(id)
                .map(this::toDomain);
    }

    // ========================================
    // 5. RECHERCHER PAR LOGIN
    // ========================================

    @Override
    public Optional<User> findByLogin(String login) {

        return springRepository.findByLogin(login)
                .map(this::toDomain);
    }

    // ========================================
    // 6. VÉRIFIER L'EXISTENCE DU LOGIN
    // ========================================

    @Override
    public boolean existsByLogin(String login) {

        return springRepository.existsByLogin(login);
    }

    // ========================================
    // 7. VÉRIFIER L'ASSOCIATION AU CLIENT
    // ========================================

    @Override
    public boolean existsByClientId(String clientId) {

        return springRepository.existsByClientId(clientId);
    }

    // ========================================
    // 8. MAPPING : DOMAINE VERS JPA
    // ========================================

    private UserEntity toEntity(User user) {

        return new UserEntity(
                user.id(),
                user.login(),
                user.password(),
                user.clientId()
        );
    }

    // ========================================
    // 9. MAPPING : JPA VERS DOMAINE
    // ========================================

    private User toDomain(UserEntity entity) {

        return new User(
                entity.getId(),
                entity.getLogin(),
                entity.getPassword(),
                entity.getClientId()
        );
    }
}