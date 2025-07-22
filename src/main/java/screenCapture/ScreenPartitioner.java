package screenCapture;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

import static composites.Helpers.*;
import static screenCapture.ScreenCapture.captureGivenAppWindow;

@Getter
@Setter
@AllArgsConstructor
public class ScreenPartitioner {
    public static void main(String... args) {
        deletePictures();
        captureGivenAppWindow("BlueStacks App Player");
//        partitionScreenPerSquare(new Rectangle(200, 85), new Point(690, 400), readImage("src/main/resources/pictures/main.png"));
    }


    private static Rectangle offset;
    private static Rectangle squareRectangle;

    public static ArrayList<Square> partitionScreenPerSquare(Rectangle squareRectangle, Point offset, BufferedImage image) {
        for (int y = offset.y; y + squareRectangle.height <= image.getHeight(); y += squareRectangle.height) {
            for (int x = offset.x; x + squareRectangle.width <= image.getWidth(); x += squareRectangle.width) {
                BufferedImage squareImage = image.getSubimage(x, y, squareRectangle.width, squareRectangle.height);
                saveFile(squareImage, String.format("squareImage %s %s", x, y), "squares");
            }
        }
        return null;
    }

    public static ArrayList<Square> partitionScreenPerSquare(Rectangle squareRectangle, Point offset) {
        return partitionScreenPerSquare(squareRectangle, offset, readImage());
    }


}
