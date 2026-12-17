package com.theethancorporation.WikipediaGraph;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

import com.theethancorporation.PageController;
import com.theethancorporation.WebPage;
import com.theethancorporation.util.CosineSimilarity;
import com.theethancorporation.util.DijkstraPair;
import com.theethancorporation.util.EthansHashSet;

public final class SimilarityGraph {
    final Path SERIALIZED_EDGES_PATH = PageController.getResourcesFilePath().toAbsolutePath().resolve("serializedEdges");
    // Lets me answer whats actually there by topic
    private final Map<String, WebPage> VERTICES_BY_TOPIC = new HashMap<>();
    private final Map<String, ArrayList<WebPage>> ADJACENCY_BY_TOPIC = new HashMap<>(); 
    private final List<SimilarityEdge> ALL_EDGES = new ArrayList<>();
    private int numberOfDisjointSets = 0;
    private final List<WebPage> lastVisitedNodes = new ArrayList<>();
    private final List<WebPage> lastBestPath = new ArrayList<>();
    public SimilarityGraph() {
        constructSimilarityGraphs(SERIALIZED_EDGES_PATH);
        this.numberOfDisjointSets = countDisjointSets();
    }
    
    public void constructSimilarityGraphs(Path serializedEdges) {

        final File[] serializedFiles = serializedEdges.toFile().listFiles();
        
        if (serializedFiles == null) {
            return;
        }

        for (File serializedFile : serializedFiles) {
            final SimilarityEdge CURRENT_EDGE = unSerializeSimilarityEdge(serializedFile);
            if (CURRENT_EDGE == null) {
                continue;
            }

            // Disgusting. Oh well!
            VERTICES_BY_TOPIC.put(CURRENT_EDGE.getWebPageX().getPageTopic(), CURRENT_EDGE.getWebPageX());
            VERTICES_BY_TOPIC.put(CURRENT_EDGE.getWebPageY().getPageTopic(), CURRENT_EDGE.getWebPageY());

            if (ADJACENCY_BY_TOPIC.get(CURRENT_EDGE.getWebPageX().getPageTopic()) == null) {
                ArrayList<WebPage> newArrayList = new ArrayList<>();
                newArrayList.add(CURRENT_EDGE.getWebPageY());
                ADJACENCY_BY_TOPIC.put(CURRENT_EDGE.getWebPageX().getPageTopic(), newArrayList);
            } else {
                ArrayList<WebPage> currentArrayList = ADJACENCY_BY_TOPIC.get(CURRENT_EDGE.getWebPageX().getPageTopic());
                currentArrayList.add(CURRENT_EDGE.getWebPageY());
            }

            if (ADJACENCY_BY_TOPIC.get(CURRENT_EDGE.getWebPageY().getPageTopic()) == null) {
                ArrayList<WebPage> newArrayList = new ArrayList<>();
                newArrayList.add(CURRENT_EDGE.getWebPageX());
                ADJACENCY_BY_TOPIC.put(CURRENT_EDGE.getWebPageY().getPageTopic(), newArrayList);
            } else {
                ArrayList<WebPage> currentArrayList = ADJACENCY_BY_TOPIC.get(CURRENT_EDGE.getWebPageY().getPageTopic());
                currentArrayList.add(CURRENT_EDGE.getWebPageX());
            }
            ALL_EDGES.add(CURRENT_EDGE);
            System.out.println("Reading Serialized file: " + serializedFile);
        }
    }

    // A terrible, inefficient way of doing SET UNION. Really, this is trash.
    private EthansHashSet<String> collectSet(String startTopic, EthansHashSet<String> reached) {
        System.out.println("DFS Starting");
        final ArrayDeque<String> stack = new ArrayDeque<>();

        reached.add(startTopic);
        stack.push(startTopic);

        while (!stack.isEmpty()) {
            String current = stack.pop();
            for (WebPage neighbor: ADJACENCY_BY_TOPIC.getOrDefault(current, new ArrayList<>())) {
                String neighborTopic = neighbor.getPageTopic();
                if (!reached.contains(neighborTopic)) {
                    reached.add(neighborTopic);
                    stack.push(neighborTopic);
                }
            }
        }
        return reached;
    }

    private int countDisjointSets() {
        System.out.println("Counting disjoint.");
        EthansHashSet<String> counted = new EthansHashSet<>(100, .75);
        int numberOfSets = 0;

        for (String topic : VERTICES_BY_TOPIC.keySet()) {
            System.out.println("Checking disjoint topic: " + topic);
            if (counted.contains(topic)) {
                continue;
            }
            numberOfSets++;
            collectSet(topic, counted);
        }
        return numberOfSets;
    }

    public boolean areConnected(String firstTopic, String secondTopic) {
        EthansHashSet<String> reached = new EthansHashSet<>(100, 0.75);
        collectSet(firstTopic, reached);
        return reached.contains(secondTopic);
    }

// A classic: Dijkstras.
    public LinkedList<WebPage> findBestPath(String topicOne, String topicTwo) {
        lastVisitedNodes.clear();
        lastBestPath.clear();
        EthansHashSet<WebPage> visited = new EthansHashSet<>(10, .75);
        LinkedList<WebPage> currentPath = new LinkedList<>();
        if (areConnected(topicOne, topicTwo)) {
            System.out.println(String.format("It is possible to get from %s to %s.", topicOne, topicTwo));
            double currentPathCost = 0;
            double proposedDistance = Double.POSITIVE_INFINITY;
            WebPage bestVertex = VERTICES_BY_TOPIC.get(topicOne);
            currentPath.add(VERTICES_BY_TOPIC.get(topicOne));
            visited.add(VERTICES_BY_TOPIC.get(topicOne));
            lastVisitedNodes.add(bestVertex);
            
            PriorityQueue<DijkstraPair> possibleNodes = new PriorityQueue<>();
            while (!bestVertex.equals(VERTICES_BY_TOPIC.get(topicTwo))) {
                proposedDistance = Double.POSITIVE_INFINITY;
                possibleNodes.clear();
                
                for (WebPage possibleVertex : ADJACENCY_BY_TOPIC.get(currentPath.getLast().getPageTopic())) {
                    final double possibleVertexSimilarity = CosineSimilarity.calculateCosineSimilarity(VERTICES_BY_TOPIC.get(currentPath.getLast().getPageTopic()), possibleVertex); 
                    if (visited.contains(possibleVertex)) {
                        continue;
                    }
                    final double possibleVertexDistance = 1.0 - possibleVertexSimilarity;
                    if (currentPathCost + possibleVertexDistance < proposedDistance) {
                        proposedDistance = currentPathCost + possibleVertexDistance;
                        possibleNodes.add(new DijkstraPair(possibleVertex, proposedDistance));
                    }
                }

                if (possibleNodes.isEmpty()) {
                    return null;
                }

                bestVertex = possibleNodes.poll().getX();
                visited.add(bestVertex);
                lastVisitedNodes.add(bestVertex);
                currentPath.add(bestVertex);
                currentPathCost = proposedDistance;

            }
            lastBestPath.addAll(currentPath);
            return currentPath;
        } else {
            return null;
        }
    }


    private SimilarityEdge unSerializeSimilarityEdge(File edgeToUnserialize) {
        System.out.println("Unserializing: " + edgeToUnserialize.toPath().toString());
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(edgeToUnserialize))) {
            return (SimilarityEdge) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<String> getSiteTopics() {
        List<String> topics = new ArrayList<>(VERTICES_BY_TOPIC.keySet());
        Collections.sort(topics);
        return topics;
    }

    public int getNumberOfDisjointSets() {
        return numberOfDisjointSets;
    }
    public List<WebPage> getLastVisitedNodes() {
        return Collections.unmodifiableList(lastVisitedNodes);
    }

    public List<WebPage> getLastBestPath() {
        return Collections.unmodifiableList(lastBestPath);
    }

    public List<String> getUnvisitedTopics() {
        List<String> unvisited = getSiteTopics();
        for (WebPage visitedPage : lastVisitedNodes) {
            unvisited.remove(visitedPage.getPageTopic());
        }
        return unvisited;
    }
}
