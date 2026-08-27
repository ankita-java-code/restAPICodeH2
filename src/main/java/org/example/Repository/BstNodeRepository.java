package org.example.Repository;

import org.example.Entity.BstNode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface BstNodeRepository extends JpaRepository<BstNode,Long> {

    Optional<BstNode> findByValue(int value);


    @Query("""
        select n from BstNode n
        where n.left_value.id = :id
           or n.right_value.id = :id
    """)
    Optional<BstNode> findParent(@Param("id") Long id);
}
