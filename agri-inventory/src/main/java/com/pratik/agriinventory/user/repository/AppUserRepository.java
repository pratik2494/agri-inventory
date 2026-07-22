package com.pratik.agriinventory.user.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pratik.agriinventory.user.entity.AppUser;

@Repository
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByWhatsappNumber(String whatsappNumber);

    List<AppUser> findByCityIgnoreCase(String city);

    boolean existsByWhatsappNumber(String whatsappNumber);

}