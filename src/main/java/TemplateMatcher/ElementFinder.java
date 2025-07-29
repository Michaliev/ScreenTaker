package TemplateMatcher;

import lombok.SneakyThrows;
import nu.pattern.OpenCV;
import org.opencv.core.Point;
import org.opencv.core.*;
import org.opencv.highgui.HighGui;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static composites.Helpers.*;
import static org.opencv.core.CvType.CV_8UC1;
import static screenCapture.Helper.*;


class ElementFinder {
    public static void main(String... args) {
        clearFolder("src/main/resources/pictures/templates/");

        OpenCV.loadLocally();
        new ElementFinder();
    }

    @SneakyThrows
    public ElementFinder() {
        String templatePath = "src/main/resources/templates/mumm.png";
        String picturePath = "src/main/resources/pictures/main.png";
        isThereTemplateInPicture(picturePath, templatePath);
    }

    public void isThereTemplateInPicture(String picturePath, String templatePath) {
        mainPath = picturePath;
        System.out.println("Round " + round);
        match_method = 5;
        Guess firstFound = run(readImage(picturePath), readImage(templatePath), true);
        Imgproc.rectangle(firstFound.mat, firstFound.getMatchLoc(), new Point(firstFound.getMatchLoc().x + templ.cols(), firstFound.getMatchLoc().y + templ.rows()),
                new Scalar(255, 255, 255), 20, 8, 0);
        saveFile(firstFound.foundImage, new StringBuilder("src/main/resources/pictures/templates/FIRST" + count++ + ".png"));

        round = 0;
        highestGuess = null;
        Guess secondFound = run(firstFound.mat, templ, true, true);
        saveFile(firstFound.foundImage, new StringBuilder("src/main/resources/pictures/templates/SECOND" + count++ + ".png"));
    }

    int round = 0;
    Boolean use_mask = false;
    int match_method;
    int count = 0;

    public Mat bufferedImage2Mat(BufferedImage image) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        ImageIO.write(image, "png", byteArrayOutputStream);
        byteArrayOutputStream.flush();
        return Imgcodecs.imdecode(new MatOfByte(byteArrayOutputStream.toByteArray()), Imgcodecs.IMREAD_GRAYSCALE);
    }

    Mat img = new Mat(), templ = new Mat();
    Mat mask = new Mat();

    String mainPath;

    @SneakyThrows
    public Guess run(Mat imageMat, Mat templateMat, boolean saveFiles, boolean once) {
        highestGuess = new Guess(-1);
        img = imageMat;
        templ = templateMat;
        Dimension templateDimension = new Dimension(templ.width(), templ.height());
        Dimension imageDimension = new Dimension(img.width(), img.height());
        final int MINIMIZE_BY = 20;

        while ((imageDimension.getHeight() > templateDimension.getHeight()) && (imageDimension.getWidth() > templateDimension.getWidth())) {
            Mat resize = new Mat();
            Imgproc.resize(img, resize, new Size(imageDimension.width, imageDimension.height));
            img = resize;
            if (img.empty() || templ.empty() || (use_mask && mask.empty())) {
                System.out.println("Can't read one of the images");
                System.exit(-1);
            }
            Guess guess = getCurrentGuess();

            if (highestGuess == null || highestGuess.isGivenMaxBigger(guess.getMmr().maxVal))
                highestGuess = guess;

            if (once)
                return guess;
            Dimension target = new Dimension(img.width() - MINIMIZE_BY, img.height() - MINIMIZE_BY);
            Dimension current = new Dimension(img.width(), img.height());
            imageDimension = getScaledDimension(current, target);
//            img = bufferedImage2Mat(image);

        }
        System.out.println("Found at " + highestGuess.foundRound);
        int dimensionResize = ((highestGuess.foundRound - 1) * MINIMIZE_BY);
        paintRectangle(highestGuess.foundImage, new Rectangle((int) highestGuess.x, (int) highestGuess.y, templateDimension.width, templateDimension.height));
        imageDimension = new Dimension(highestGuess.foundImage.getWidth() + dimensionResize, highestGuess.foundImage.getHeight() + dimensionResize);

        highestGuess.foundImage = resizeQuality(highestGuess.foundImage, imageDimension, false);
        return highestGuess;
    }

    @SneakyThrows
    public Guess run(BufferedImage image, BufferedImage templateImage, boolean saveFiles) {
        return run(bufferedImage2Mat(image), bufferedImage2Mat(templateImage), saveFiles, false);
    }

    Guess highestGuess;

    @SneakyThrows
    private Guess getCurrentGuess() {
        System.out.println("Guessing location...");
        Guess guess = new Guess(round);
        Mat result = new Mat();
        Mat img_display = new Mat();

        img.copyTo(img_display);
        guess.setMat(img_display);
        int result_cols = img.cols() - templ.cols() + 1;
        int result_rows = img.rows() - templ.rows() + 1;
        result.create(result_rows, result_cols, CvType.CV_32FC1);
        Boolean method_accepts_mask = (Imgproc.TM_SQDIFF == match_method || match_method == Imgproc.TM_CCORR_NORMED);
        if (use_mask && method_accepts_mask)
            Imgproc.matchTemplate(img, templ, result, match_method, mask);
        else Imgproc.matchTemplate(img, templ, result, match_method);

        Core.MinMaxLocResult mmr = Core.minMaxLoc(result);
        guess.setMatchLocMmr(mmr, match_method);
        guess.setFoundImage((BufferedImage) HighGui.toBufferedImage(img));

        Imgproc.rectangle(img_display, guess.getMatchLoc(), new Point(guess.getMatchLoc().x + templ.cols(), guess.getMatchLoc().y + templ.rows()),
                new Scalar(0, 0, 0), 4, 8, 0);
        Imgproc.rectangle(result, guess.getMatchLoc(), new Point(guess.getMatchLoc().x + templ.cols(), guess.getMatchLoc().y + templ.rows()),
                new Scalar(0, 0, 0), 4, 8, 0);
        Image tmpImg = HighGui.toBufferedImage(img_display);
        saveFile((BufferedImage) tmpImg, new StringBuilder("src/main/resources/pictures/templates/" + round + ".png"));
        result.convertTo(result, CV_8UC1, 255.0);
        System.out.println("Round " + ++round + " score : " + guess.getMmr().maxVal);


        return guess;
    }
}
