package org.nosql.hw;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import org.nosql.hw.es.Log;

import java.io.IOException;

public class Elastic {
    public static Long addLog(ElasticsearchClient esClient, Log log) throws IOException {
        var response = esClient.index(iBuilder -> iBuilder
            .index("logs")
            .id(log.getMsg())
            .document(log));
        return response.version();
    }

    public static void findLogByMsg(ElasticsearchClient esClient, String msg) throws IOException {
        var searchResponse = esClient.search(s -> s
                .query(q -> q
                    .match(t -> t
                        .field("msg")
                        .query(msg))),
            Log.class);
        searchResponse.hits().hits().forEach(System.out::println);
    }
}
