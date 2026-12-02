package com.cherifyedeshemdenebenhamed.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.cherifyedeshemdenebenhamed.demo.model.Listing;
import com.cherifyedeshemdenebenhamed.demo.model.Listing.ListingStatus;

@Repository
public interface ListingRepository extends JpaRepository<Listing, Long> {
    List<Listing> findByStatus(ListingStatus status);
    Page<Listing> findByStatus(ListingStatus status, Pageable pageable);
    Optional<Listing> findByIdAndStatus(Long id, ListingStatus status);
    List<Listing> findByStatusAndTitleContaining(ListingStatus status, String title);
    List<Listing> findByStatusAndCategory(ListingStatus status, String category);
    List<Listing> findByStatusAndPriceBetween(ListingStatus status, Double min, Double max);

    List<Listing> findByTitleContaining(String title);
    List<Listing> findByCategory(String category);
    List<Listing> findByPriceBetween(Double min, Double max);
    List<Listing> findByOwner_Id(Long ownerId);

    // Requete derivee : statut + recherche partielle insensible a la casse + tri.
    List<Listing> findByStatusAndTitleContainingIgnoreCaseOrderByCreatedAtDesc(ListingStatus status, String title);

    @Query("""
            select l from Listing l
            where l.status = :status
              and (:title is null or lower(l.title) like lower(concat('%', :title, '%')))
              and (:category is null or lower(l.category) = lower(:category))
              and (:location is null or lower(l.location) = lower(:location))
              and (:minPrice is null or l.price >= :minPrice)
              and (:maxPrice is null or l.price <= :maxPrice)
            """)
    Page<Listing> searchByCriteria(@Param("status") ListingStatus status,
            @Param("title") String title, @Param("category") String category,
            @Param("location") String location, @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice, Pageable pageable);

    interface CategoryStatistics {
        String getCategory();
        Long getListingCount();
        Double getAveragePrice();
        Double getMinPrice();
        Double getMaxPrice();
    }

    @Query("""
            select l.category as category, count(l) as listingCount,
                   avg(l.price) as averagePrice, min(l.price) as minPrice, max(l.price) as maxPrice
            from Listing l where l.status = :status
            group by l.category order by count(l) desc, l.category asc
            """)
    List<CategoryStatistics> getCategoryStatistics(@Param("status") ListingStatus status);

    void deleteByOwner_Id(Long ownerId);
}
