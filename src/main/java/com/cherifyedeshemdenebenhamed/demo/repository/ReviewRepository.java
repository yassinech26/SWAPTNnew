package com.cherifyedeshemdenebenhamed.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.cherifyedeshemdenebenhamed.demo.model.Review;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    @Query("select coalesce(avg(r.rating), 0.0) from Review r where r.reviewedUser.id = :userId")
    double averageRatingByUserId(@Param("userId") Long userId);

    void deleteByListing_Id(Long listingId);
    List<Review> findByReviewedUser_Id(Long reviewedUserId);

    void deleteByReviewer_IdOrReviewedUser_Id(Long reviewerId, Long reviewedUserId);
}
