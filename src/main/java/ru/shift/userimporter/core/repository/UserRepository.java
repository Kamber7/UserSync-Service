package ru.shift.userimporter.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.shift.userimporter.core.model.User;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    @Query(value = """
        select * from user_info s
        where (:phone is null or s.phone = :phone)
        and (:firstName is null or s.first_name = :firstName)
        and (:lastName is null or s.last_name = :lastName)
        and (:email is null or s.email = :email)
        LIMIT :limit OFFSET :offset
""", nativeQuery = true)

    List<User> findWithFilters(@Param("phone") String phone,
                               @Param("firstName") String firstName,
                               @Param("lastName") String lastName,
                               @Param("email") String email,
                               @Param("limit") Integer limit,
                               @Param("offset") Integer offset);
}
