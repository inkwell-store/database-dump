package com.wilson.inkwell.databasedump.batch.writer;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.stereotype.Component;

import com.wilson.inkwell.databasedump.entity.Author;
import com.wilson.inkwell.databasedump.repository.AuthorRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AuthorDatabaseWrite implements ItemWriter<Author> {
    
    private final AuthorRepository authorRepository;

    @Override
    public void write(Chunk<? extends Author> chunk) throws Exception {
        authorRepository.saveAll(chunk.getItems());
    }

}
