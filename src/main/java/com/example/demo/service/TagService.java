package com.example.demo.service;

import com.example.demo.model.Tag;
import com.example.demo.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagService {

    private final TagRepository tagRepo;

    public List<Tag> getAllByIds(List<String> ids) {
        return (List<Tag>) tagRepo.findAllById(ids);
    }

    public Tag createIfNotExist(String name) {
        return tagRepo.findByName(name)
                .orElseGet(() -> tagRepo.save(Tag.builder().name(name).build()));
    }
}
