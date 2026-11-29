package com.cityfix.repository;

import com.cityfix.model.Upvote;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UpvoteRepository extends JpaRepository<Upvote, Long> {

    boolean existsByReportIdAndVoterEmailIgnoreCase(Long reportId, String voterEmail);
}
