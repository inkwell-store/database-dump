package com.wilson.inkwell.databasedump.batch.job;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.batch.core.job.Job;

import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.database.JpaItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JpaItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineTokenizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

import com.wilson.inkwell.databasedump.batch.listener.AuthorSkipListener;
import com.wilson.inkwell.databasedump.batch.model.AuthorJson;
import com.wilson.inkwell.databasedump.batch.model.AuthorLine;
import com.wilson.inkwell.databasedump.entity.Author;

import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

// @Service
@Configuration
@RequiredArgsConstructor
public class PopulateAuthorJob  {

    private final ObjectMapper objectMapper;
    private final JobRepository jobRepository;
    private final EntityManagerFactory entityManagerFactory;
    private final PlatformTransactionManager platformTransactionManager;
    private final AuthorSkipListener authorSkipListener;

    @Bean
    Job populateAuthorTable() {
        return new JobBuilder("Populate Author Table", jobRepository)
                   .start(convertAndPeristAuthorFromDumpFileStep())
                   .build();
    }

    
    // Define the Step, which should contain a reader, a processor and writer
    // 
    // 1. Creating the reader
    private FlatFileItemReader<AuthorLine> authorDumpFileReader() {
        return new FlatFileItemReaderBuilder<AuthorLine>()
                   .name("author-dump-reader")
                   .resource(new FileSystemResource("dumps/ol_dump_authors_2026-10-31.txt"))
                   .delimited()
                   .delimiter(DelimitedLineTokenizer.DELIMITER_TAB) // Sets "\t" as delimiter
                   .names("type", "key", "revision", "last_modified", "json")
                   .fieldSetMapper(
                        fieldSet -> {
                                                        
                            // mapping the actual json file to my record
                            Map<String, Object> jsonMap = objectMapper.readValue(
                                fieldSet.readString("json"),
                                new TypeReference<Map<String, Object>>() {}
                            );

                            AuthorJson json = new AuthorJson();
                            Map<String, Object> bio = (Map<String, Object>) jsonMap.get("bio");
                            List<String> alternateNames = (List<String>) jsonMap.get("alternate_names");
                            List<Integer> photosList = (List<Integer>) jsonMap.get("photos");
                            
                            if(alternateNames != null) {
                                json.setAlternateNames(new HashSet<String>(alternateNames));
                            }
                            
                            if(bio != null) {
                                json.setBirthDate((String) bio.get("value")); 
                            }                            

                            if(photosList != null) {
                                json.setPhoto(photosList.getFirst());
                            }

                            json.setName((String) jsonMap.get("name"));
                            json.setBirthDate((String) jsonMap.get("birth_date"));                            
                            json.setDeathDate((String) jsonMap.get("death_date"));
                            json.setEasternOrder((Boolean) jsonMap.get("eastern_order")); 

                            return new AuthorLine(
                                fieldSet.readString("type"), 
                                fieldSet.readString("key"), 
                                fieldSet.readString("revision"), 
                                LocalDateTime.parse(fieldSet.readString("last_modified")), 
                                json
                            );
                        })
                   .build();
    }

    // 2. Creating the processor
    private ItemProcessor<AuthorLine, Author> authorProcessor  = (AuthorLine item) -> {

        Author author = new Author();
        AuthorJson json = item.json();

        author.setName(item.json().getName());
        author.setOpenLibraryId(item.key().substring(9)); // example: /authors/OL10000004A 

        return author;

    };

    // 3. Create the writer
    public JpaItemWriter<Author> customerWriter() {
        return new JpaItemWriterBuilder<Author>()
                .entityManagerFactory(entityManagerFactory)
                // Optional: set to true if you are strictly inserting new records (avoids a SELECT before INSERT)
                .usePersist(true) 
                .build();
    }     


    // 4. Now I can create the Step instance using the methods above
    private Step convertAndPeristAuthorFromDumpFileStep() {

        FlatFileItemReader<AuthorLine> reader = authorDumpFileReader();
        JpaItemWriter<Author> writer = customerWriter();

        return new StepBuilder("Converts a line in the author_dump_file to a proper Author entity", jobRepository)
                   .<AuthorLine, Author>chunk(100)
                   .transactionManager(platformTransactionManager)
                   .reader(reader)
                   .processor(authorProcessor)
                   .writer(writer)
                   .faultTolerant()
                   .skip(ClassCastException.class)
                   .skipListener(authorSkipListener)
                   .build();
    }
    

}
