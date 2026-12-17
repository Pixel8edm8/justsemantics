package com.theethancorporation;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedList;
import java.util.List;

import javax.swing.SwingUtilities;

import com.theethancorporation.WikipediaGraph.Crawler;
import com.theethancorporation.WikipediaGraph.SimilarityGraph;
import com.theethancorporation.util.SerialUtils;
/**
- Hello world!
- The starter for the whole app.
 */
public class App 
{
    private static AppUI ui;
    // Manually deleting the folders got very onerous. Maybe abash script next time?
     private static void clearOutFolder(final Path folderToClear) {
        final File[] filesToDelete = folderToClear.toFile().listFiles();
        if (filesToDelete == null) {
            return;
        }
        for (File fileToDelete : filesToDelete) {
            if (fileToDelete.isFile() && !fileToDelete.delete()) {
                System.out.println("Could not delete " + fileToDelete.toPath().toString());
            }
        }
        System.out.println("Cleared out " + folderToClear.toString());
    }
    public static void main( String[] args ) throws IOException
    {
        // Caveat: This only works on MY machine, because of the absolute pathing. Fix this!
        // FIXME: Fix this!
        Path resourcesPath = Path.of("C:\\", "Users", "fiver", "OneDrive", "Desktop", "justsemantics", "src", "main", "java", "resources");
        System.out.println(resourcesPath.toString());
        System.out.println("Clearing old cache.");
        clearOutFolder(resourcesPath.resolve("pageData"));
        clearOutFolder(resourcesPath.resolve("serializedEdges"));
        clearOutFolder(resourcesPath.resolve("serializedPages"));
        clearOutFolder(resourcesPath.resolve("crawledPages"));
        try {
            final PageController currentPageController = new PageController(resourcesPath, 2);
            final List<WebPage> testArrayList = SerialUtils.returnArrayListOfPages();
            for (WebPage readWebPage : testArrayList) {
                System.out.println(readWebPage.getPageTopic());
            }
            final var newKMedoids = new KMedoids(1, 1);
            // Tried putting it in the actual UI. yikes!!
            newKMedoids.runKMedoids();
            Crawler testingCrawler = new Crawler(resourcesPath.resolve("STARTING_SITES.txt"), 405);
            SimilarityGraph newSimilarityGraph = new SimilarityGraph();
            newSimilarityGraph.constructSimilarityGraphs(resourcesPath.resolve("serializedEdges"));
            System.out.println("Constructed graph!");
            
            System.out.println("Got the number of disjoints: " + newSimilarityGraph.getNumberOfDisjointSets());
            System.out.println("Got site topics: " + newSimilarityGraph.getSiteTopics());
            LinkedList<WebPage> bestPath = newSimilarityGraph.findBestPath(newSimilarityGraph.getSiteTopics().get(3), newSimilarityGraph.getSiteTopics().get(100));
            System.out.println("Ran Dijkstras!");
            System.out.println("The fast");
            SwingUtilities.invokeLater(
                () -> {
                    AppUI ui = new AppUI(currentPageController, newKMedoids, newSimilarityGraph);
                }
            );
        } catch (FileNotFoundException e) {
            System.out.println("Page controller could not find control file.");
        }
        
    }
}