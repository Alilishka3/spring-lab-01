package kz.iitu.testinglab.task;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    /** Derived query: the open or the finished tasks, oldest first. */
    List<Task> findByCompletedOrderByCreatedAtAsc(boolean completed);

    /** Custom JPQL query: case-insensitive search by a fragment of the title. */
    @Query("select t from Task t where lower(t.title) like lower(concat('%', :fragment, '%')) order by t.id")
    List<Task> searchByTitle(@Param("fragment") String fragment);

    /** Used to refuse a second open task with the same title. */
    boolean existsByTitleIgnoreCaseAndCompletedFalse(String title);
}
