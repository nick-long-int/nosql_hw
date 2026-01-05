package org.nosql.hw;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class MongoDB {
    private static final String uri = "mongodb://localhost:27017";
    private static MongoClient mongoClient;

    public MongoClient connect() {
         return mongoClient = MongoClients.create(uri);
    }

    public void addInfo(String dbName, String collectionName, String info) {
        MongoDatabase db = mongoClient.getDatabase(dbName);
        db.getCollection(collectionName).insertOne();
    }
    public void updateInfo(){}
    public void deleteInfo(){}
    public void getInfo(){}

}
