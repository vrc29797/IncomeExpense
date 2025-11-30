package com.incomeexpense.service;

import com.incomeexpense.model.Tag;
import com.incomeexpense.repository.TagRepository;
import com.incomeexpense.util.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TagService {

    private final TagRepository tagRepository;

    @Transactional
    public Tag findOrCreateTag(String tagName) {
        String normalizedName = normalizeTagName(tagName);
        return tagRepository.findByName(normalizedName)
                .orElseGet(() -> {
                    Tag tag = new Tag();
                    tag.setName(normalizedName);
                    return tagRepository.save(tag);
                });
    }

    @Transactional
    public Set<Tag> findOrCreateTags(Set<String> tagNames) {
        Set<Tag> tags = new HashSet<>();
        if (tagNames != null) {
            for (String tagName : tagNames) {
                tags.add(findOrCreateTag(tagName));
            }
        }
        return tags;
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

