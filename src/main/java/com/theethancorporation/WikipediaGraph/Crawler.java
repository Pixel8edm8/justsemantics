package com.theethancorporation.WikipediaGraph;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jsoup.Connection.Response;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import com.theethancorporation.PageController;
import com.theethancorporation.WebPage;
import com.theethancorporation.util.ConnectionUtils;
import com.theethancorporation.util.EthansHashSet;
import com.theethancorporation.util.MalformedWikipediaURLException;
import com.theethancorporation.util.PathUtils;

public class Crawler {
    private static final List<WebPage> crawledPages = new ArrayList<>();
    private final EthansHashSet<String> visitedURLs = new EthansHashSet<>(10, .75);
    private final List<WebPage[]> pagePairs = new ArrayList<>();
    
    private static final Pattern pattern = Pattern.compile("^https?://[a-z]{2,3}\\.wikipedia\\.org/wiki/.+$", Pattern.CASE_INSENSITIVE);
    
    int amountOfPagesToCrawl = 0;
    int pagesCrawled = 0;
    int currentSeedPageLimit = Integer.MAX_VALUE;
    
    Path edgesDirectory = PageController.getResourcesFilePath().toAbsolutePath().resolve("serializedEdges");        

    final int MAX_DEPTH = 5;
    /**
    * 
    * @param startingSites The file of starting sites to crawl from. There is no random mode, so this actually has to be a real file!
    * @param amountOfPagesToCrawl
    */
    public Crawler(final Path startingSites, final int amountOfPagesToCrawl) {
        this.amountOfPagesToCrawl = amountOfPagesToCrawl;
        if (startingSites == null) {
            System.out.println("I need a starting sites file to crawl from!");
            return;
        }
        // Make sure that the edges directory is A-OK
        try {
            Files.createDirectories(edgesDirectory);
        } catch (IOException e) {
            System.out.println("Could not create the directory for the serialized edges!");
            e.printStackTrace();
            return;
        }

        // Starts the crawlers up, divvies them.
        initializeCrawlers(startingSites);

        // Generates all the edges needed.
        generateAllSimilarityEdges();
    }

    /**
    * Get all of the pages that you manually set to go to a crawler.
    * @param startingSites
     */
    private void initializeCrawlers(final Path startingSites) {
        ArrayList<String> startingNodes = new ArrayList<>();

        try (Scanner startingSiteScanner = new Scanner(startingSites.toFile())) {
            while (startingSiteScanner.hasNextLine()) {
                String seedURL = startingSiteScanner.nextLine().trim();

                // Get rid of random ID things from the page.
                int fragmentIndex = seedURL.indexOf('#');
                if (fragmentIndex != -1) {
                    seedURL = seedURL.substring(0, fragmentIndex);
                }

                // Keep going! Pusssshhhhhhhhh!!!!!!!!!!
                if (!seedURL.isEmpty() && !startingNodes.contains(seedURL)) {
                    System.out.println("Added the seed: " + seedURL);
                    startingNodes.add(seedURL);
                }
            }
        } catch (FileNotFoundException ex) {
                System.out.println("I couldn't find the starting sites file!");
                return;
        }

        if (startingNodes.size() < 4) {
            System.out.println("Need at least four starting sites, but only got " + startingNodes.size() + "!");
            return;
        }

        crawlFromStartingNodes(startingNodes);
    }

    /**
    * Divvy the pages up between the crawlers, and then start!
    * @param startingNodes
     */
    private void crawlFromStartingNodes(final ArrayList<String> startingNodes) {
        // Basically, if theres a set amount of seeds, divvy it up between everyone.
        int pagesPerSeed = (int) Math.ceil((double) amountOfPagesToCrawl / startingNodes.size());

        for (int i = 0; i < startingNodes.size(); i++) {
            if (pagesCrawled >= amountOfPagesToCrawl) {
                break;
            }

            if (i == startingNodes.size() - 1) {
                currentSeedPageLimit = amountOfPagesToCrawl;
            } else {
                currentSeedPageLimit = Math.min(amountOfPagesToCrawl, pagesCrawled + pagesPerSeed);
            }

            crawlPage(startingNodes.get(i), 0);
        }
    }

    /**
    * Checks if the URL given as a String actually is a http URL,
    * and also makes sure that it stays in Wikipedia somewhere.
    * @param urlToCheck
    * @return True if a good, internal Wikipedia link. False otherwise.
     */
    private boolean urlChecker(final String urlToCheck) {

        final Matcher matcher = pattern.matcher(urlToCheck);
        List<String> forbiddenWords = List.of("Talk:", "User:", "Wikipedia:", "File:", "Help:", "Draft:", "Module:", "Special:", "Media:", "Portal:", "Category:", "Template:");
        return matcher.matches() && forbiddenWords.stream().noneMatch(urlToCheck::contains);
    }

    private WebPage crawlPage(final String urlToCrawl, final int depth) {
        // For each page, connect to it. Then, 
        System.out.println("Crawling " + urlToCrawl);
        if (pagesCrawled >= currentSeedPageLimit || visitedURLs.contains(urlToCrawl) || depth > MAX_DEPTH) {
            return null;
        }
        
        visitedURLs.add(urlToCrawl);
        final Response currentPageResponse = ConnectionUtils.getConnectionResponse(urlToCrawl);

        // Not sure when in gods name this would actually happen. Might as well add it anyways.
        // Maybe next time use a Some?
        if (currentPageResponse == null) {
            return null;
        }

        // Is terrible and goes against the design in every way. Oh well!
        currentPageResponse.bufferUp();

        String resolvedURL = currentPageResponse.url().toString();
        int resolvedFragment = resolvedURL.indexOf('#');
        if (resolvedFragment != -1) {
            resolvedURL = resolvedURL.substring(0, resolvedFragment);
        }

        if (!resolvedURL.equals(urlToCrawl) && visitedURLs.contains(resolvedURL)) {
            return null;
        }
        visitedURLs.add(resolvedURL);

        WebPage crawledPage = generateWebPage(currentPageResponse);
        if (crawledPage != null) {
            crawledPages.add(crawledPage);
            pagesCrawled++;
        }

        Elements outboundLinks = null;
        try {
            outboundLinks = currentPageResponse.parse().select("#mw-content-text a[href]");
        } catch (IOException e) {
            System.out.println("Was unable to parse out the response!");
            // TODO Auto-generated catch block
            e.printStackTrace();
            return crawledPage;
        }

        for (Element element : outboundLinks) {
            String elementURL = element.absUrl("href");
            int fragmentIndex = elementURL.indexOf('#');
            if (fragmentIndex != -1) {
                elementURL = elementURL.substring(0, fragmentIndex);
            }

            System.out.println("Found another URL, " + elementURL);
            if (urlChecker(elementURL)) {
                if (pagesCrawled < currentSeedPageLimit && !visitedURLs.contains(elementURL)) {
                    WebPage childPage = crawlPage(elementURL, depth + 1);
                    if (crawledPage != null && childPage != null) {
                        pagePairs.add(new WebPage[]{crawledPage, childPage});
                    }
                }
            }
        }

        return crawledPage;
    }

    // I should probaly refactor this to be a general static function in PageController. Oh well!
    private HashMap<String, Double> calculateInverseDocumentFrequency() {
        Map<String, Integer> corpusHashMap = new HashMap<>();
        Map<String, Double> corpusDocumentFrequencyHashMap = new HashMap<>();
        // Is this O(n^3)? Yes. Is that disgusting? Absolutely. Do I have time to think of a better way? no.

        for (WebPage currentWebPage : crawledPages) {
            for (ArrayList<String> bucket : currentWebPage.getTokenHashSet().getBuckets()) {
                for (String possiblyNewWord : bucket) {
                    corpusHashMap.put(possiblyNewWord, corpusHashMap.getOrDefault(possiblyNewWord, 0) + 1);
                }
            }
        }

        corpusHashMap.keySet().stream().forEach((word) -> {
                corpusDocumentFrequencyHashMap.put(word, Math.log((crawledPages.size() + 1.0) / (corpusHashMap.get(word) + 1.0)));
            }
        );

        return (HashMap<String, Double>) corpusDocumentFrequencyHashMap;
    }
    /**
    * Does exactly what you think it does.
    * @param pageResponse
    * @return
     */
    private WebPage generateWebPage(final Response pageResponse) {
        try {
            return new WebPage(pageResponse);
        } catch (MalformedWikipediaURLException e) {
            System.out.println("Couldnt generate a WebPage object form the response. Whoops!");

            e.printStackTrace();

            return null;
        }
    }

    private SimilarityEdge generateSimilarityEdge(final WebPage webpageX, final WebPage webPageY) {
        return new SimilarityEdge(webpageX, webPageY);
    }

    private void generateAllSimilarityEdges() {
        System.out.println("Generating similarity edges now.");
        if (crawledPages.size() < 2) {
            System.out.println("Only crawled " + crawledPages.size() + " pages. You need more!!!");
            return;
        }
        Map<String, Double> inverseDocumentFrequencyTable = calculateInverseDocumentFrequency();

        for (WebPage currentPage : crawledPages) {
            currentPage.setTDFIDF(currentPage.calculateTDFIDF(inverseDocumentFrequencyTable));
        }

        for (WebPage[] pair : pagePairs) {
            SimilarityEdge edge = generateSimilarityEdge(pair[0], pair[1]);
            serializeSimilarityEdge(edge);
        }
    }

    private void serializeSimilarityEdge(final SimilarityEdge edgeToSerialize) {
        System.out.println("Serializing edge: " + edgeToSerialize);
        String topicX = edgeToSerialize.getWebPageX().getPageTopic();
        String topicY = edgeToSerialize.getWebPageY().getPageTopic();
        String edgeFileName = PathUtils.cleanseStringForWindows(
            (topicX.compareTo(topicY) < 0 ? topicX + "__" + topicY : topicY + "__" + topicX) + ".ser"
        );

        Path edgePath = edgesDirectory.resolve(edgeFileName);

        if (!edgePath.toFile().exists()) {
            try {
                edgePath.toFile().createNewFile();
            } catch (IOException e) {
                System.out.println("Was unable to make serialization file for the SimilarityEdge.");
                e.printStackTrace();
                return;
            }
        }
        try (ObjectOutputStream serialFile = new ObjectOutputStream(new FileOutputStream(edgePath.toFile()))) {
            serialFile.writeObject(edgeToSerialize);
        }
        catch (FileNotFoundException e) {
            System.out.println("When serializing the similarity edge, we couldn't find the file!");
        } catch (IOException e) {
            System.out.println("I could not write to this file for some reason.");
            // If you can't write to the file, don't leave it there for the reader to error on!
            edgePath.toFile().delete();
        }

    }

    public static List<WebPage> getCrawledPages() {
        return crawledPages;
    }
}