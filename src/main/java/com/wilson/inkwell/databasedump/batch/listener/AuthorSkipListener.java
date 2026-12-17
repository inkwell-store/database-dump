package com.wilson.inkwell.databasedump.batch.listener;

import org.springframework.batch.core.listener.SkipListener;
import org.springframework.batch.infrastructure.item.file.FlatFileParseException;
import org.springframework.stereotype.Component;

import com.wilson.inkwell.databasedump.batch.model.AuthorLine;
import com.wilson.inkwell.databasedump.entity.Author;
import com.wilson.inkwell.databasedump.entity.AuthorErrorJob;
import com.wilson.inkwell.databasedump.repository.AuthorErrorJobRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AuthorSkipListener implements SkipListener<AuthorLine, Author>{
    
    private final AuthorErrorJobRepository authorErrorJobRepository;


    @Override
    public void onSkipInRead(Throwable t) {

        if(t instanceof FlatFileParseException e) {
            
            AuthorErrorJob error = new AuthorErrorJob();

            error.setError(e.getMessage());
            error.setLine(e.getInput());
            error.setLineNumber(e.getLineNumber());
            error.setType("READ_ERROR");
            
            authorErrorJobRepository.save(error);
        }

	}

    @Override
    public void onSkipInWrite(Author item, Throwable t) {

        AuthorErrorJob error = new AuthorErrorJob();

        error.setError(t.getMessage());
        error.setLine(e.getInput());
        error.setLineNumber(e.getLineNumber());
        error.setType("WRITE_ERROR");
        
        authorErrorJobRepository.save(error);

	}

    @Override
    public void onSkipInProcess(AuthorLine item, Throwable t) {
	}

}
