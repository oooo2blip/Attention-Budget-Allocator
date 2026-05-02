package com.attention.allocator.repository;

import com.attention.allocator.entity.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PersonaRepository extends JpaRepository<Persona, Long> {

    Optional<Persona> findByName(String name);

    List<Persona> findAllByOrderByCreatedAtAsc();

    boolean existsByName(String name);
}
