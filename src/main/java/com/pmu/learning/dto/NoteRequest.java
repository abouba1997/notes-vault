package com.pmu.learning.dto;

import java.util.List;
import java.util.UUID;

import com.pmu.learning.model.Priority;

import lombok.Data;

@Data
public class NoteRequest {
    private String title;
    private String content;
    private UUID category;
    private Priority priority;
    private List<String> tags;
}
