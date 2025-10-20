package com.example.demo.repository;

import com.example.demo.model.Tag;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TagRepo extends CrudRepository<Tag, String> {

    Optional<Tag> findByName(String name);

}
