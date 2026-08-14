package org.example.backend.service;

public interface CreditService {

    String calculateLevel(Integer creditScore);

    int deltaForRating(Integer rating);
}
