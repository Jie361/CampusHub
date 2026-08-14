package org.example.backend.service.impl;

import org.example.backend.service.CreditService;
import org.example.backend.util.ResponseConverter;
import org.springframework.stereotype.Service;

@Service
public class CreditServiceImpl implements CreditService {

    @Override
    public String calculateLevel(final Integer creditScore) {
        return ResponseConverter.creditLevel(creditScore);
    }

    @Override
    public int deltaForRating(final Integer rating) {
        if (rating == null || rating < 1 || rating > 5) {
            throw new IllegalArgumentException("rating must be between 1 and 5");
        }
        return ResponseConverter.creditDeltaForRating(rating);
    }
}
