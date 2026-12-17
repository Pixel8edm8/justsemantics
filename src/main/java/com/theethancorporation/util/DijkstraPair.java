package com.theethancorporation.util;

import com.theethancorporation.WebPage;

public class DijkstraPair extends OrderedPair<WebPage, Double> { 
    public DijkstraPair(WebPage webPage, Double cosineSimilarity) {
        super(webPage, cosineSimilarity);
    }

    @Override
    public int compareTo(OrderedPair<WebPage, Double> o) {
        if (o.getY() > this.getY()) {
            return -1;
        } else if (o.getY() < this.getY()) {
            return 1;
        } else {
            return 0;
        }
    }
}
