package screenCapture;

import java.awt.*;
import java.awt.image.BufferedImage;

import static composites.Helpers.readImage;

public class Helper {
    public static void blackenNonWhitePixels(BufferedImage elementImage) {
        changeGivenColors(elementImage, Color.WHITE, Color.BLACK);
    }

    public static void changeGivenColors(BufferedImage elementImage, Color elementColor, Color replacement) {
        for (int j = 0; j < elementImage.getWidth(); j++)
            for (int k = 0; k < elementImage.getHeight(); k++)
                if (elementImage.getRGB(j, k) != elementColor.getRGB()) {
                    elementImage.setRGB(j, k, replacement.getRGB());
                }
    }

    public static BufferedImage resizeImage(BufferedImage originalImage, Rectangle targetRectangle, boolean resize) {
        if (resize) {
            Dimension scale = getScaledDimension(new Dimension(originalImage.getWidth(), originalImage.getHeight()), new Dimension(targetRectangle.width, targetRectangle.height));
            targetRectangle = new Rectangle(scale.width, scale.height);
        }
        Image resultingImage = originalImage.getScaledInstance(targetRectangle.width, targetRectangle.height, Image.SCALE_DEFAULT);
        BufferedImage outputImage = new BufferedImage(targetRectangle.width, targetRectangle.height, BufferedImage.TYPE_INT_RGB);
        outputImage.getGraphics().drawImage(resultingImage, 0, 0, null);

        return outputImage;
    }

    public static BufferedImage resizeImage(BufferedImage originalImage, Rectangle targetRectangle) {
        return resizeImage(originalImage, targetRectangle, false);
    }

    public static BufferedImage resizeImage(String imagePath, Rectangle targetRectangle) {
        return resizeImage(readImage(imagePath), targetRectangle);
    }

    public static Dimension getScaledDimension(Dimension imgSize, Dimension boundary) {

        int original_width = imgSize.width;
        int original_height = imgSize.height;
        int bound_width = boundary.width;
        int bound_height = boundary.height;
        int new_width = original_width;
        int new_height = original_height;

        // first check if we need to scale width
        if (original_width > bound_width) {
            //scale width to fit
            new_width = bound_width;
            //scale height to maintain aspect ratio
            new_height = (new_width * original_height) / original_width;
        }

        // then check if we need to scale even with the new height
        if (new_height > bound_height) {
            //scale height to fit instead
            new_height = bound_height;
            //scale width to maintain aspect ratio
            new_width = (new_height * original_width) / original_height;
        }

        return new Dimension(new_width, new_height);
    }
}
