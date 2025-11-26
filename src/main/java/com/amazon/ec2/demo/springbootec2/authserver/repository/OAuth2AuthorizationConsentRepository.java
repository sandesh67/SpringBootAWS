package com.amazon.ec2.demo.springbootec2.authserver.repository;

import com.amazon.ec2.demo.springbootec2.authserver.entity.OAuth2AuthorizationConsentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OAuth2AuthorizationConsentRepository extends 
        JpaRepository<OAuth2AuthorizationConsentEntity, OAuth2AuthorizationConsentEntity.AuthorizationConsentId> {
    
    Optional<OAuth2AuthorizationConsentEntity> findByRegisteredClientIdAndPrincipalName(
            String registeredClientId, String principalName);
    
    void deleteByRegisteredClientIdAndPrincipalName(String registeredClientId, String principalName);
}