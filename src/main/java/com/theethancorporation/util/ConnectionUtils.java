package com.theethancorporation.util;

import java.io.IOException;

import org.jsoup.Connection.Response;
import org.jsoup.HttpStatusException;
import org.jsoup.Jsoup;

public class ConnectionUtils {
       /**
     * Connects to a URL using JSoup and a correct URl. If the connection
     * @param urlToConnectTo
     * @return
     * @throws IOException
     */
    public static Response getConnectionResponse(final String urlToConnectTo) {
        int tryCounter = 0;
        Response receivedResponse = null;
        while (tryCounter < 3) {
            try {
                receivedResponse = Jsoup.connect(urlToConnectTo)
                .userAgent("ACoolWebCrawler/1.0 (https://cs.oswego.edu; student-project")
                .timeout(10000)
                .execute();
                break;
            }
            catch (HttpStatusException e) {
                if (e.getStatusCode() == 429) {
                    System.out.println("I've sent too many requests! I'm going to wait for five seconds.");
                    try {
                        Thread.sleep(5000);                    
                    } catch (InterruptedException er) {
                        System.out.println("Could not sleep for 5 seconds, thread was interrupted.");
                        Thread.currentThread().interrupt();
                        er.printStackTrace();
                    }
                }
                tryCounter++;
            } 
            catch (IOException e) {
                System.out.println("Received an IO Exception, probably an HTTP go-away request.");
                e.printStackTrace();
                try {
                    Thread.sleep(5000);                    
                } catch (InterruptedException er) {
                    System.out.println("Could not sleep for 5 seconds, thread was interrupted.");
                }
                tryCounter++;
            }          
        }
        return receivedResponse;
    }
}
