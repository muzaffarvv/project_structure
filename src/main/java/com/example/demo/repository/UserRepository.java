package com.example.demo.repository;

import com.example.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {

    @Query("select u from User u where u.deleted = false")
    List<User> findAllActiveUsers();

    @Query("select u from User u where u.deleted = true")
    List<User> findAllDeletedUsers();

    @Query("select u from User u where u.active = false")
    List<User> findAllNotActiveUsers();

    User findUserByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

    @Query("select u from User u where u.username = :username and u.active = true and u.deleted = false")
    Optional<User> findByUsername(@Param("username") String username);

    @Query("select u from User u where u.id = :id and u.active = true and u.deleted = false")
    Optional<User> findActiveById(@Param("id") String id);

    @Query("""
    select u
    from User u
    order by
        case
            when u.deleted = false and u.active = true then 1
            when u.deleted = false and u.active = false then 2
            when u.deleted = true then 3
        end
""")
    List<User> findAllOrdered();

}
