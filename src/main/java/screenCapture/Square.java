package screenCapture;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.awt.*;
import java.awt.image.BufferedImage;
@Getter
@Setter
@AllArgsConstructor
public class Square {
    Rectangle rectangle;
    BufferedImage image;

    public Square(Rectangle rectangle) {
        this.rectangle = rectangle;
    }

    public Square(int x, int y) {
        this.rectangle = new Rectangle(x, y);
    }

    public Square(int x) {
        this.rectangle = new Rectangle(x, x);
    }
}
