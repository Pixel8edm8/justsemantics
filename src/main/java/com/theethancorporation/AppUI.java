package com.theethancorporation;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

import com.theethancorporation.KMedoids.SimilarityTracker;
import com.theethancorporation.WikipediaGraph.SimilarityGraph;

public class AppUI {
    private JFrame frame = null;
    final private JComboBox<String> page1Dropdown;
    final private JComboBox<String> page2Dropdown;

    /**
- Exactly what you think it is.
- @param controller The pageController that has 
- @param pages
     */
    public AppUI(final PageController controller, final KMedoids kMedoids, final SimilarityGraph similarityGraph) {
        
        frame = new JFrame("Semantics Calculator");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 800);
        frame.setResizable(true);
        frame.setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel("Semantics Calculator", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Courier New", Font.BOLD, 18));

        frame.add(titleLabel, BorderLayout.NORTH);
        JPanel controlsPanel = new JPanel();
        controlsPanel.setLayout(new GridLayout(4, 1, 5, 5));
        controlsPanel.setBorder(BorderFactory.createEmptyBorder(5, 40, 5, 40));
        
        String[] pageNames = similarityGraph.getSiteTopics().toArray(new String[0]);

        page1Dropdown = new JComboBox<>(pageNames);
        page2Dropdown = new JComboBox<>(pageNames);

        JLabel firstJLabel = new JLabel("Select First Page: ");
        // I'm sure there was a far more efficient way to do this. Oh well!
        firstJLabel.setFont(new Font("Courier New", Font.PLAIN, 12));
        controlsPanel.add(firstJLabel);
        page1Dropdown.setFont(new Font("Courier New", Font.PLAIN, 12));
        controlsPanel.add(page1Dropdown);

        JLabel secondJLabel = new JLabel("Select Second Page: ");
        secondJLabel.setFont(new Font("Courier New", Font.PLAIN, 12));
        controlsPanel.add(secondJLabel);
        page2Dropdown.setFont(new Font("Courier New", Font.PLAIN, 12));
        controlsPanel.add(page2Dropdown);

        frame.add(controlsPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new GridLayout(2, 2, 10, 10));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 40, 30, 40));

        JButton calculateButton = new JButton("Find Shortest Path?");
        JTextArea resultsArea = new JTextArea("No path found...yet.", 5, 40);
        resultsArea.setFont(new Font("Courier New", Font.PLAIN, 12));
        resultsArea.setLineWrap(true);
        resultsArea.setWrapStyleWord(true);
        resultsArea.setEditable(false);
        JScrollPane resultsScrollPane = new JScrollPane(resultsArea);

        JLabel disjointSetsLabel = new JLabel("Disjoint Sets: " + similarityGraph.getNumberOfDisjointSets());
        bottomPanel.add(calculateButton);
        bottomPanel.add(resultsScrollPane);
        bottomPanel.add(disjointSetsLabel);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        disjointSetsLabel.setFont(new Font("Courier New", Font.PLAIN, 12));
        
        JButton clustersModeButton = new JButton("Switch to clusters mode?");
        bottomPanel.add(clustersModeButton);
        
        JPanel clustersPanel = new JPanel(new BorderLayout());
        clustersPanel.setBorder(BorderFactory.createEmptyBorder(5, 40, 5, 40));
        
        JList<String> clusterList = new JList<>();
        JList<String> pageList = new JList<>();
        
        clustersPanel.add(new JScrollPane(clusterList), BorderLayout.WEST);
        clustersPanel.add(new JScrollPane(pageList), BorderLayout.CENTER);
        
        clusterList.addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int index = clusterList.getSelectedIndex();
            if (index < 0) {
                return;
            }
            
            KMedoids.SimilarityTracker tracker = kMedoids.getK_MEDOIDS_TRACKER().get(index);
            List<String> names = new ArrayList<>();

            // An almost schizophrenic disaster where I tried to make it look pretty. I don't care enough now.
            // TODO: Finish this shit.
            // List<SimilarityTracker> nicelyFormattedList
            // for (SimilarityTracker cluster : kMedoids.getK_MEDOIDS_TRACKER()) {
                // SimilarityTracker newSimilarityTracker = new SimilarityTracker(cluster.medoid(), cluster.mostSimilarPages().stream()
                // .filter(similarObject -> similarObject.distance() < .95 && !similarObject.distance()
                // .equals(0.0))
                // .limit(10)
                // Probably for each one, add it to a new list and then merge that into the SimilarityTracker. I just don't care enough rn.
            // }
            // I can kind of deal with this with just like if statements and the List sort function, though. Good enough.
            List<KMedoids.SimilarityObject> similarPages = new ArrayList<>(tracker.mostSimilarPages());
            similarPages.sort((firstPage, secondPage) -> Double.compare(firstPage.distance(), secondPage.distance()));
            
            for (KMedoids.SimilarityObject member : tracker.mostSimilarPages()) {
                if (!member.closeObject().equals(tracker.medoid())) {
                    if (member.distance() < .95 && member.distance() > 0.01) {
                        // TODO: Strip the underscores to make it a little prettier.
                        names.add(String.format("%s, Distance: %.4f", member.closeObject().getPageTopic(), member.distance()));
                    }
                }
            }
            pageList.setListData(names.toArray(new String[0]));
        });
        clustersModeButton.addActionListener(e -> {
            if (clustersPanel.getParent() == null) {
                List<SimilarityTracker> trackers = kMedoids.getK_MEDOIDS_TRACKER();
                String[] clusterNames = new String[trackers.size()];
                for (int i = 0; i < trackers.size(); i++) {
                    clusterNames[i] = "Cluster " + (i + 1) + ": " + trackers.get(i).medoid().getPageTopic();
                }
                clusterList.setListData(clusterNames);
                frame.remove(controlsPanel);
                frame.add(clustersPanel, BorderLayout.CENTER);
            }
            frame.repaint();
        });


        calculateButton.addActionListener(
        (e) -> {
            String topicOne = (String) page1Dropdown.getSelectedItem();
            String topicTwo = (String) page2Dropdown.getSelectedItem();

            if (topicOne == null || topicTwo == null) {
                return;
            }

            LinkedList<WebPage> shortestPath = similarityGraph.findBestPath(topicOne, topicTwo);
            if (shortestPath == null) {
                String noPathText = String.format("No path between %s and %s.", topicOne.replaceAll("_", " "), topicTwo.replaceAll("_", " "));
                resultsArea.setText(noPathText);
                return;
            }

            List<String> pathTopics = new ArrayList<>();
            for (WebPage page : shortestPath) {
                pathTopics.add(page.getPageTopic().replaceAll("_", " "));
            }

            List<String> traveledTopics = new ArrayList<>();
            for (WebPage page : similarityGraph.getLastVisitedNodes()) {
                traveledTopics.add(page.getPageTopic().replaceAll("_", " "));
            }

            List<String> notTraveledTopics = new ArrayList<>();
            for (String topic : similarityGraph.getUnvisitedTopics()) {
                notTraveledTopics.add(topic.replaceAll("_", " "));
            }

            String pathText = "Shortest path: " + String.join(" -> ", pathTopics);
            String traveledText = "Traveled (" + traveledTopics.size() + "): " + String.join(", ", traveledTopics);
            String notTraveledText = "Not traveled (" + notTraveledTopics.size() + "): " + String.join(", ", notTraveledTopics);

            resultsArea.setText(pathText + "\n\n" + traveledText + "\n\n" + notTraveledText);
            resultsArea.setCaretPosition(0);
        }   
        );
        frame.setVisible(true);
    }
}