package com.theethancorporation.WikipediaGraph;

import java.io.Serializable;

import com.theethancorporation.WebPage;
import com.theethancorporation.util.CosineSimilarity;


public class SimilarityEdge implements Serializable {
    private static final long serialVersionUID = 1L;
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

    public WebPage getWebPageY() {
        return this.webPageY;
    }

    public double getCosineSimilarity() {
        return this.cosineSimilarity;
    }

    // TODO: Maybe try to put in the horton rule?
    @Override
    public int hashCode() {
        return webPageX.hashCode() + webPageY.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        SimilarityEdge otherEdge = (SimilarityEdge) obj;
        // Hashcode is associative (I think thats what it is? Its kinda late rn)
        return (java.util.Objects.equals(webPageX, otherEdge.webPageX)
        && java.util.Objects.equals(webPageY, otherEdge.webPageY))
    || (java.util.Objects.equals(webPageX, otherEdge.webPageY)
        && java.util.Objects.equals(webPageY, otherEdge.webPageX));

    }
}