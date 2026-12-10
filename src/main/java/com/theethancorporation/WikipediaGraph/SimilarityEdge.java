package com.theethancorporation.WikipediaGraph;

import com.theethancorporation.WebPage;
import com.theethancorporation.util.CosineSimilarity;


public class SimilarityEdge {
    private double cosineSimilarity = 0.0;
    private WebPage webPageX = null;
    private WebPage webPageY = null;
    public SimilarityEdge(final WebPage webPageX, final WebPage webPageY) {
        this.webPageX = webPageX;
        this.webPageY = webPageY;
        this.cosineSimilarity = CosineSimilarity.calculateCosineSimilarity(webPageX, webPageY);
    }

    public WebPage getWebPageX() {
        return this.webPageX;
    }

    public WebPage getWebpageY() {
        return this.webPageY;
    }

    public double getCosineSimilarity() {
        return this.getCosineSimilarity();
    }

    @Override
    public int hashCode() {
        return webPageX.hashCode() + webPageY.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        SimilarityEdge otherEdge = (SimilarityEdge) obj;

        return java.util.Objects.equals(this, otherEdge);
    }
}