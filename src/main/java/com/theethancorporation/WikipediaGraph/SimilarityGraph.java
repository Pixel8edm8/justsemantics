package com.theethancorporation.WikipediaGraph;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.nio.file.Path;
import java.util.List;

import com.theethancorporation.util.EthansTreeNode;

public final class SimilarityGraph {
    Path serializedEdgesPath = null;
    EthansTreeNode<SimilarityEdge> similarityEdgesList = null;
    public SimilarityGraph(Path serializedEdgesPath) {
        this.serializedEdgesPath = serializedEdgesPath;
        this.similarityEdgesList = constructSimilarityGraph(serializedEdgesPath);
    }

    public EthansTreeNode<SimilarityEdge> constructSimilarityGraph(Path crawledPages) {
        EthansTreeNode currentTree = new EthansTreeNode<>(null, null);
        for (File serializedFiles : crawledPages.toFile().listFiles()) {
            
        }
        return currentTree;
    }

    private SimilarityEdge unSerializeSimilarityEdge(File edgeToUnserialize) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(edgeToUnserialize))) {
            return (SimilarityEdge) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }
}
