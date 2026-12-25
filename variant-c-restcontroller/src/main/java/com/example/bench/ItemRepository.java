package com.example.bench;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
public interface ItemRepository extends JpaRepository<Item, Long> {
    Page<Item> findByCategoryId(Long categoryId, Pageable p);
    // variante anti-N+1 (join fetch) disponible pour l'analyse
    @Query("select i from Item i join fetch i.category where i.category.id = :cid")
    java.util.List<Item> findWithCategory(Long cid);
}
