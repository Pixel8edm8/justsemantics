package com.theethancorporation.WikipediaGraph;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jsoup.Connection.Response;
import org.jsoup.nodes.Element;

import com.theethancorporation.WebPage;
import com.theethancorporation.util.EthansHashSet;
import com.theethancorporation.util.ConnectionUtils;

public class Crawler {
    private final EthansHashSet<String> visitedURLs = new EthansHashSet<>(10, .75);
    int amountOfPagesToCrawl = 0;
    int pagesCrawled = 0;
    final int MAX_DEPTH = 5;
    /**
     * 
     * @param startingSites Setting startingSites to null will activate RANDOM_MODE. This is of course a disgusting way to do this. Oh well!
     * @param amountOfPagesToCrawl
     */
    public Crawler(final Path startingSites, final int amountOfPagesToCrawl) {
        this.amountOfPagesToCrawl = amountOfPagesToCrawl;
    }

    
    private void initializeCrawlers(final Path startingSites) {
        try (Scanner startingSiteScanner = new Scanner(startingSites.toFile())) {
            while (startingSiteScanner.hasNextLine()) {
                String seedURL = startingSiteScanner.nextLine().trim();

                if (!seedURL.isEmpty()) {
                    List<String> crawledFromSeed = crawlPage(seedURL);
                }
            }
        } catch (FileNotFoundException ex) {
            System.out.println("Could not find the starting sites file!");
            System.getLogger(Crawler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    /**
     * Checks if the URL given as a String actually is a http URL,
     * and also makes sure that it stays in Wikipedia somewhere.
     * @param urlToCheck
     * @return True if a good, internal Wikipedia link. False otherwise.
     */
    private boolean urlChecker(final String urlToCheck) {
        final Pattern pattern = Pattern.compile("^https?://[a-z]{2,3}\\.wikipedia\\.org/wiki/.+$", 
        Pattern.CASE_INSENSITIVE);
        final Matcher matcher = pattern.matcher(urlToCheck);
        return (matcher.matches() && !visitedURLs.contains(urlToCheck));
    }

    private List<String> crawlPage(final String urlToCrawl) {
        // For each page, connect to it. Then, 
        List<String> newURLSToCrawl = new ArrayList<>();

        if (pagesCrawled >= amountOfPagesToCrawl || visitedURLs.contains(urlToCrawl)) {
            return newURLSToCrawl;
        }
        
        visitedURLs.add(urlToCrawl);
        pagesCrawled++;
        newURLSToCrawl.add(urlToCrawl);
                
        final Response currentPageResponse = ConnectionUtils.getConnectionResponse(urlToCrawl);
        List<Element> outboundLinks = null;
        
        try {
            outboundLinks = currentPageResponse.parse().select("a[href]");
        } catch (IOException e) {
            System.out.println("Could not parse the currentPageResponse in the crawler!");
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        
        if (outboundLinks == null) {
            return newURLSToCrawl;
        }
        
        for (Element element : outboundLinks) {
            if (pagesCrawled >= amountOfPagesToCrawl) {
                break;
            }

            String elementURL = element.absUrl("href");
            
            if (urlChecker(elementURL)) {
                newURLSToCrawl.addAll(crawlPage(elementURL));
            }
        }
        return newURLSToCrawl;
    }

    // private WebPage generateWebPage() {
// 
    // }
// 
    // private SimilarityEdge generateSimilarityEdge(final WebPage webpageX, final WebPage webPageY) {
// 
    // }

    private void serializeSimilarityEdge(final SimilarityEdge edgeToSerialize) {

    }
}
