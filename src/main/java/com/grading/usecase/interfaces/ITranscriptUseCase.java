package com.grading.usecase.interfaces;

import com.grading.dto.transcript.Transcript;

public interface ITranscriptUseCase {
    public Transcript getTranscript(String studentId);
}
