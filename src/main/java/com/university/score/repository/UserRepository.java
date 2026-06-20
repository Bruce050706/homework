package com.university.score.repository;

import com.university.score.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    User findByUsername(String username);

    @Query("SELECT u FROM User u JOIN FETCH u.role WHERE u.username = :username")
    User findByUsernameWithRole(@Param("username") String username);

    List<User> findByRealNameContaining(String realName);

    @Query("SELECT u FROM User u JOIN FETCH u.role JOIN FETCH u.classEntity WHERE u.role.roleName = 'ROLE_STUDENT'")
    List<User> findAllStudents();

    @Query("SELECT u FROM User u JOIN FETCH u.role WHERE u.role.roleName = 'ROLE_TEACHER'")
    List<User> findAllTeachers();
}