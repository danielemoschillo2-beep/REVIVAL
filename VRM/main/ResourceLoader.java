package VRM.main;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

/**
 * Carica e ridimensiona le immagini del gioco, evitando di elaborare più volte
 * la stessa risorsa con le stesse dimensioni.
 */
public class ResourceLoader {

    private final Map<String, BufferedImage> imageCache = new HashMap<>();
    private final UtilityTool utilityTool = new UtilityTool();

    public BufferedImage loadImage(String path, int width, int height) {
        validateRequest(path, width, height);

        String cacheKey = path + "|" + width + "x" + height;
        BufferedImage cachedImage = imageCache.get(cacheKey);

        if (cachedImage != null) {
            return cachedImage;
        }

        BufferedImage image = readImage(path);
        BufferedImage scaledImage = utilityTool.scaleImage(image, width, height);
        imageCache.put(cacheKey, scaledImage);

        return scaledImage;
    }

    /** Carica la sorgente intera per ispezioni e anteprime; non usato nel draw dei nemici. */
    public BufferedImage loadOriginalImage(String path) {
        validateRequest(path, 1, 1);
        String cacheKey = path + "|original";
        return imageCache.computeIfAbsent(cacheKey, key -> readImage(path));
    }

    private BufferedImage readImage(String path) {
        InputStream resource = ResourceLoader.class.getResourceAsStream(path);

        if (resource == null) {
            throw new IllegalArgumentException("Immagine non trovata: " + path);
        }

        try (InputStream input = resource) {
            BufferedImage image = ImageIO.read(input);

            if (image == null) {
                throw new IllegalArgumentException("Formato immagine non supportato: " + path);
            }

            return image;
        } catch (IOException e) {
            throw new IllegalStateException("Impossibile caricare l'immagine: " + path, e);
        }
    }

    private void validateRequest(String path, int width, int height) {
        if (path == null || path.isBlank() || !path.startsWith("/")) {
            throw new IllegalArgumentException("Il percorso deve essere assoluto nel classpath: " + path);
        }

        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException(
                    "Dimensioni immagine non valide: " + width + "x" + height);
        }
    }
}
