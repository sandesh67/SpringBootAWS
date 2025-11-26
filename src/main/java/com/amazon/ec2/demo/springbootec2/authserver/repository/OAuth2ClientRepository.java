package com.amazon.ec2.demo.springbootec2.authserver.repository;

import com.amazon.ec2.demo.springbootec2.authserver.entity.OAuth2ClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OAuth2ClientRepository extends JpaRepository<OAuth2ClientEntity, String> {
    
    Optional<OAuth2ClientEntity> findByClientId(String clientId);
    
    boolean existsByClientId(String clientId);
    
    void deleteByClientId(String clientId);
}