package com.cinemabooking.repository;

import com.cinemabooking.model.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    @Override
    @EntityGraph(attributePaths = {"genres", "castMembers"})
    List<Movie> findAll();

    @EntityGraph(attributePaths = "genres")
    List<Movie> findByStatusOrderByReleaseDateDesc(String status);

    @EntityGraph(attributePaths = {"genres", "castMembers"})
    @Query("select distinct m from Movie m where m.id = :id")
    Optional<Movie> findDetailedById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"genres", "castMembers"})
    @Query("select distinct m from Movie m where m.id in :ids order by m.releaseDate desc")
    List<Movie> findAllByIdInWithDetails(@Param("ids") Collection<Long> ids);

    @EntityGraph(attributePaths = "genres")
    @Query("""
        select distinct m from Movie m
        left join m.genres g
        where (:status is null or m.status = :status)
          and (:genreId is null or g.id = :genreId)
          and (
            :query is null
            or lower(m.title) like lower(concat('%', :query, '%'))
            or lower(m.englishTitle) like lower(concat('%', :query, '%'))
          )
        order by m.releaseDate desc
    """)
    List<Movie> search(@Param("status") String status, @Param("genreId") Long genreId, @Param("query") String query);

    @EntityGraph(attributePaths = {"genres", "castMembers"})
    @Query(
        value = """
            select distinct m from Movie m
            left join m.genres g
            where (:status is null or m.status = :status)
              and (:genreId is null or g.id = :genreId)
              and (:rating is null or m.rating = :rating)
              and (
                :query is null
                or lower(m.title) like lower(concat('%', :query, '%'))
                or lower(m.englishTitle) like lower(concat('%', :query, '%'))
                or lower(m.director) like lower(concat('%', :query, '%'))
                or lower(m.language) like lower(concat('%', :query, '%'))
              )
            """,
        countQuery = """
            select count(distinct m) from Movie m
            left join m.genres g
            where (:status is null or m.status = :status)
              and (:genreId is null or g.id = :genreId)
              and (:rating is null or m.rating = :rating)
              and (
                :query is null
                or lower(m.title) like lower(concat('%', :query, '%'))
                or lower(m.englishTitle) like lower(concat('%', :query, '%'))
                or lower(m.director) like lower(concat('%', :query, '%'))
                or lower(m.language) like lower(concat('%', :query, '%'))
              )
            """
    )
    Page<Movie> searchAdmin(
        @Param("query") String query,
        @Param("status") String status,
        @Param("genreId") Long genreId,
        @Param("rating") String rating,
        Pageable pageable
    );

    long countByStatus(String status);

    @Query("""
        select count(m) > 0
        from Movie m
        join m.genres g
        where g.id = :genreId
    """)
    boolean existsByGenreId(@Param("genreId") Long genreId);
}
