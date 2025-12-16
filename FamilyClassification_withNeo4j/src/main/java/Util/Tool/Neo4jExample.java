package Util.Tool;

import org.neo4j.driver.*;

import java.util.Map;
import java.util.List;
import static org.neo4j.driver.Values.parameters;

public class Neo4jExample {
    private Driver driver;
    public Neo4jExample(String uri, String user, String password) {
        try{
            driver = GraphDatabase.driver(uri, AuthTokens.basic(user, password));
            driver.verifyConnectivity();
            System.out.println("Connection established1.");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public void close() {
        driver.close();
    }

    public void createFamilyGraph(Map<String, List<String>> familySubGraphs) {
        try{
            driver.verifyConnectivity();
            System.out.println("Connection established2.");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        try (var session = driver.session(SessionConfig.builder().withDatabase("neo4j").build())) {
            familySubGraphs.forEach((family, subGraphs) -> {
                try {
                    String orgId = session.executeWrite(tx -> {
                        tx.run("MERGE (f:Family {name: $family})", parameters("family", family));
                        System.out.println(family);
                        subGraphs.forEach(subGraph -> {
                            tx.run("MERGE (s:SignificantSubGraph {name: $subGraph})", parameters("subGraph", subGraph));
                            tx.run("MATCH (f:Family {name: $family}), (s:SignificantSubGraph {name: $subGraph}) " +
                                    "MERGE (f)-[:CONTAINS]->(s)", parameters("family", family, "subGraph", subGraph));
                        });
                        return null;
                    });
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
            });
        }
    }

    public void createRelationships(Map<String, String> relationships) {
        try{
            driver.verifyConnectivity();
            System.out.println("Connection established3.");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        try (Session session = driver.session(SessionConfig.builder().withDatabase("neo4j").build())) {
            relationships.forEach((subGraph, relatedSubGraph) -> {
                // Check if the reverse relationship already exists in the map
                if (!relationships.containsKey(relatedSubGraph) || !relationships.get(relatedSubGraph).equals(subGraph)) {
                    String orgId = session.executeWrite(tx -> {
                        tx.run("MATCH (s1:SignificantSubGraph {name: $subGraph}), (s2:SignificantSubGraph {name: $relatedSubGraph}) " +
                                "MERGE (s1)-[:RELATED_TO]-(s2)", parameters("subGraph", subGraph, "relatedSubGraph", relatedSubGraph));
                        System.out.println(subGraph + " is related to " + relatedSubGraph);
                        return null;
                    });
                }
            });
        }
    }

    public static void main(String[] args) {
        // This main method can be used for testing purposes.
        Neo4jExample example = new Neo4jExample("bolt://localhost:6799", "neo4j", "12345678");
//        Map<String, List<String>> familySubGraphs = Map.of(
//                "Family1", List.of("SubGraph1", "SubGraph2"),
//                "Family2", List.of("SubGraph3", "SubGraph4")
//        );
//
//        example.createFamilyGraph(familySubGraphs);
//        example.close();
    }
}
