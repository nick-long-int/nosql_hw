package org.nosql.hw;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.nosql.hw.dto.AuthorDto;
import org.nosql.hw.dto.BookDto;

public class MongoDB {
    private static final String uri = "mongodb://localhost:27017";
    private static final String dbName = "test";
    private static MongoClient mongoClient;

    public MongoClient connect() {
         return mongoClient = MongoClients.create(uri);
    }

    public <T> void addInfo(T dto) {
        MongoDatabase db = mongoClient.getDatabase(dbName);
        if (dto.getClass().equals(AuthorDto.class)) {
            db.getCollection("authors").insertOne(new Document()
            .append("_id", ((AuthorDto) dto).getId())
            .append("name", ((AuthorDto) dto).getName()));
        } else {
            db.getCollection("books").insertOne(new Document()
                .append("_id", ((BookDto) dto).getId())
                .append("title", ((BookDto) dto).getTitle())
                .append("author_id", ((BookDto) dto).getAuthorId()));
        }
    }
    public <T> void updateInfo(T dto){}
    public <T> void deleteInfo(T dto){}

    public void getInfo(String collectionName){

    }

}
