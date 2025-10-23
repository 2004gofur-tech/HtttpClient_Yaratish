package uz.pdp;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;

public class UrlExample {
    public static void main(String[] args) throws IOException {
        URL url = new URL("https://kun.uz");
        System.out.println("host: " + url.getHost());
        System.out.println("port: " + url.getPort());
        System.out.println("protocol: " + url.getProtocol());
        System.out.println("query: " + url.getQuery());
        URLConnection urlConnection = url.openConnection();
        urlConnection.connect();

    }
}
