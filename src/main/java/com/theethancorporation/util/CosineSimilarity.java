package com.theethancorporation.util;

import java.util.HashMap;

import com.theethancorporation.WebPage;

public class CosineSimilarity {
    public static double calculateCosineSimilarity(final WebPage webPageX, final WebPage webPageY) {
        HashMap<String, Double> vectorA = webPageX.getTDFIDF();
        HashMap<String, Double> vectorB = webPageY.getTDFIDF();
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        for (String currentWord : vectorA.keySet()) {
            normA += Math.pow(vectorA.get(currentWord), 2);
            if (vectorB.containsKey(currentWord)) {
                dotProduct += (vectorA.get(currentWord) * vectorB.get(currentWord));
            }
        }

        for (String currentWord : vectorB.keySet()) {
            normB += Math.pow(vectorB.get(currentWord), 2);
        }
        if (normA == 0.0 || normB == 0.0) {
            return 0.0;
        }
        return dotProduct / ((Math.sqrt(normA) * (Math.sqrt(normB))));
    }
}
