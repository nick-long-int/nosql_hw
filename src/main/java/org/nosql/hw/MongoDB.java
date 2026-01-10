package org.nosql.hw;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.apache.http.HttpHost;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.elasticsearch.client.RestClient;
import org.nosql.hw.dto.AuthorDto;
import org.nosql.hw.dto.BookDto;
import org.nosql.hw.es.Log;
import redis.clients.jedis.Jedis;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.mongodb.client.model.Filters.eq;

public class MongoDB {
    private static final String uri = "mongodb://admin:admin@localhost:27017";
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

    public <T> void updateInfo(T dto) {
        MongoDatabase db = mongoClient.getDatabase(dbName);
        if (dto.getClass().equals(AuthorDto.class)) {
            Bson filter = eq("_id", ((AuthorDto) dto).getId());
            Bson update = new Document("$set", new Document("name", ((AuthorDto) dto).getName()));
            db.getCollection("authors").updateOne(filter, update);
        } else {
            Bson filter = eq("_id", ((BookDto) dto).getId());
            Bson update = new Document("$set", new Document("title", ((BookDto) dto).getTitle()))
                .append("author_id", ((BookDto) dto).getAuthorId());
            db.getCollection("books").updateOne(filter, update);
        }
    }

    public <T> void deleteInfo(T dto) {
        MongoDatabase db = mongoClient.getDatabase(dbName);
        if (dto.getClass().equals(AuthorDto.class)) {
            db.getCollection("authors").deleteOne(new Document("_id", ((AuthorDto) dto).getId()));
        } else {
            db.getCollection("books").deleteOne(new Document("_id", ((BookDto) dto).getId()));
        }
    }

    public List<Document> getInfo(String collectionName) {
        MongoDatabase db = mongoClient.getDatabase(dbName);
        MongoCollection<Document> collection = db.getCollection(collectionName);
        return collection.find().into(new ArrayList<Document>());
    }

    public static void main(String[] args) {
        MongoDB mongoDB = new MongoDB();
        try (
            MongoClient mongoClient = mongoDB.connect();
            Jedis jedis = new Jedis("localhost", 6379);
            var restClient = RestClient.builder(new HttpHost("localhost", 9200, "http")).build();
            var transport = new RestClientTransport(restClient, new JacksonJsonpMapper());
            var esClient = new ElasticsearchClient(transport);
        ) {

            mongoDB.getInfo("authors")
                    .stream()
                    .map(Document::toJson)
                    .forEach(doc -> jedis.lpush("authors", doc));

            mongoDB.getInfo("books")
                .stream()
                .map(Document::toJson)
                .forEach(doc -> jedis.lpush("books", doc));

            AuthorDto dto = new AuthorDto();
            dto.setName("Test name");
            dto.setId(10);

            System.out.println("Authors from redis:");
            System.out.println(jedis.lrange("authors", 0, -1));
            System.out.println("Books from redis:");
            System.out.println(jedis.lrange("books", 0, -1));;

            Log log = new Log();
            mongoDB.addInfo(dto);
            jedis.lpush("authors", dto.toString());
            System.out.println("После добавления автора");
            jedis.lrange("authors", 0, -1);
            jedis.lrange("books", 0, -1);

            log.setMsg("create author");
            Elastic.addLog(esClient, log);

            //Изменение автора
            System.out.println("\nПосле изменения автора:");
            dto.setName("NAME");
            mongoDB.updateInfo(dto);
            mongoDB.getInfo("authors").forEach(System.out::println);
            log.setMsg("update author");
            Elastic.addLog(esClient, log);

            //Удаление автора
            mongoDB.deleteInfo(dto);
            System.out.println("\nПосле удаления автора:");
            mongoDB.getInfo("authors").forEach(System.out::println);
            log.setMsg("delete author");
            Elastic.addLog(esClient, log);


            System.out.println("Вывод логов:");
            Elastic.findLogByMsg(esClient, "delete");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
