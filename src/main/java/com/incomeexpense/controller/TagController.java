package com.incomeexpense.controller;

import com.incomeexpense.model.Tag;
import com.incomeexpense.repository.TagRepository;
import com.incomeexpense.util.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagRepository tagRepository;

    @GetMapping
    public ResponseEntity<List<Tag>> getAllTags() {
        List<Tag> tags = tagRepository.findAll();
        return ResponseEntity.ok(tags);
    }

    @PostMapping
    public ResponseEntity<Tag> createTag(@RequestBody Tag tag) {
        if (tag.getName() == null || tag.getName().trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        
        String normalizedName = normalizeTagName(tag.getName());
        Tag existingTag = tagRepository.findByName(normalizedName).orElse(null);
        
        if (existingTag != null) {
            return ResponseEntity.ok(existingTag);
        }
        
        tag.setName(normalizedName);
        Tag created = tagRepository.save(tag);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    private String normalizeTagName(String tagName) {
        if (tagName == null || tagName.trim().isEmpty()) {
            return Constants.EMPTY_STRING;
        }
        String normalized = tagName.trim();
        if (!normalized.startsWith(Constants.TAG_PREFIX)) {
            normalized = Constants.TAG_PREFIX + normalized;
        }
        return normalized.toLowerCase();
    }
}

