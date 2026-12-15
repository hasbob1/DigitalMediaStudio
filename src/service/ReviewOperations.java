package service;

import model.ReviewStatus;

/*
 * ReviewOperations
 * El interface da howa el Subject fel Proxy Pattern.
 * By7aded el operations elly momken ne3melha 3ala el project.
 */

public interface ReviewOperations {

    void submit(String projectId);

    void approve(String projectId, String comment);

    void reject(String projectId, String comment);

    void publish(String projectId);

    ReviewStatus getReviewStatus(String projectId);
}