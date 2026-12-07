package com.grading.usecase.interfaces;

import com.grading.models.results.Transcript;

public interface ITranscriptUseCase {
    public Transcript getTranscript(String studentId);
}
