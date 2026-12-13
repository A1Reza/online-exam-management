package com.exammanagement.onlineexam.repository;

import com.exammanagement.onlineexam.entity.QuestionOption;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionOptionRepository
        extends JpaRepository<QuestionOption, Long> {

    @EntityGraph(attributePaths = "question")
    List<QuestionOption> findAllByQuestion_IdInOrderByIdAsc(
            Collection<Long> questionIds
    );

    Optional<QuestionOption> findByIdAndQuestion_Id(
            Long optionId,
            Long questionId
    );
}
