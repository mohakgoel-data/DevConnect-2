package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    // ─── Methods Inherited from JpaRepository ────────────────────
    // Developer save(Developer developer)        → INSERT or UPDATE
    // Developer saveAndFlush(Developer dev)      → INSERT or UPDATE + immediate flush
    // Optional<Developer> findById(Long id)      → SELECT WHERE id = ?
    // List<Developer> findAll()                  → SELECT * FROM developers
    // Page<Developer> findAll(Pageable pageable) → paginated SELECT
    // void deleteById(Long id)                   → DELETE WHERE id = ?
    // boolean existsById(Long id)                → SELECT COUNT WHERE id = ?
    // long count()                               → SELECT COUNT(*)
    // void deleteAll()                           → DELETE all rows

    // ─── Derived Query Methods ────────────────────────────────────

    /**
     * Derived query: find developer by email address.
     */
    Optional<Developer> findByEmail(String email);

    /**
     * Derived query: find developer by phone number.
     */
    Optional<Developer> findByPhoneNumber(String phoneNumber);

    /**
     * Derived existence checks for uniqueness rules on create and update.
     */
    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByEmailAndDeveloperIdNot(String email, Long developerId);

    boolean existsByPhoneNumberAndDeveloperIdNot(String phoneNumber, Long developerId);

    boolean existsByEmailOrPhoneNumber(String email, String phoneNumber);

    // ─── Custom JPQL Queries ──────────────────────────────────────

    /**
     * Case-insensitive skill-based search using JPQL entity/property names.
     * Uses DISTINCT to avoid duplicate Developer rows when joining the skills collection.
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Developer> getDeveloperBySkill(@Param("skillName") String skill);

    /**
     * Paginated/bounded case-insensitive skill-based search.
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Developer> getDeveloperBySkill(@Param("skillName") String skill, Pageable pageable);

    /**
     * Paginated/bounded case-insensitive skill + name substring search.
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s " +
            "WHERE LOWER(s.name) = LOWER(:skillName) " +
            "AND LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Developer> getDeveloperBySkillAndName(
            @Param("skillName") String skill,
            @Param("name") String name,
            Pageable pageable);

    /**
     * Native SQL query (using actual table/column names, not entity names).
     * Use when JPQL can't express what you need.
     */
    @Query(value = "SELECT * FROM developers WHERE developer_email = :email AND " +
            "developer_phone_number = :phoneNumber", nativeQuery = true)
    Optional<Developer> findByEmailAndPhoneNumber(
            @Param("email") String email,
            @Param("phoneNumber") String phoneNumber);

}
