package com.filemanager.util;

import javafx.scene.Node;
import javafx.scene.web.WebView;

import java.io.File;

public class SvgIconFactory {

    public Node createIcon(String iconPath, double size) {
        WebView webView = new WebView();
        webView.setContextMenuEnabled(false);
        webView.setMouseTransparent(true);
        webView.setMinSize(size, size);
        webView.setPrefSize(size, size);
        webView.setMaxSize(size, size);

        String url = toUrl(iconPath);
        String html = """
                <html>
                  <body style="margin:0; overflow:hidden; background:transparent;">
                    <img src="%s" style="width:%spx; height:%spx; object-fit:contain;" />
                  </body>
                </html>
                """.formatted(url, size, size);
        webView.getEngine().loadContent(html);

        return webView;
    }

    private String toUrl(String iconPath) {
        if (iconPath == null || iconPath.isBlank()) {
            return "";
        }

        if (iconPath.startsWith("file:") || iconPath.startsWith("http:") || iconPath.startsWith("https:")) {
            return iconPath;
        }

        if (iconPath.startsWith("/")) {
            var resource = SvgIconFactory.class.getResource(iconPath);
            return resource == null ? "" : resource.toExternalForm();
        }

        return new File(iconPath).toURI().toString();
    }
}
