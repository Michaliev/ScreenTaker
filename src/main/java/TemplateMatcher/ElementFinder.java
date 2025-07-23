package TemplateMatcher;

import lombok.SneakyThrows;
import nu.pattern.OpenCV;
import org.opencv.core.Point;
import org.opencv.core.*;
import org.opencv.highgui.HighGui;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Hashtable;

import static composites.Helpers.*;
import static screenCapture.Helper.paintRectangle;
import static screenCapture.Helper.resizeQuality;


class ElementFinder implements ChangeListener {
    public static void main(String... args) {
        clearFolder("src/main/resources/pictures/templates/");

        OpenCV.loadLocally();
        new ElementFinder();
    }

    @SneakyThrows
    public ElementFinder() {
        changeSizeOfTemplate("skele.png", new Rectangle(75, 75));
        String templatePath = "src/main/resources/templates/mumm.png";
//        BufferedImage bfImg = readImage(templatePath);
//        saveFile(resizeImage(templatePath, new Rectangle(bfImg.getWidth(), bfImg.getHeight())), new StringBuilder(templatePath));
        String picturePath = "src/main/resources/pictures/main.png";
        isThereTemplateInPicture(picturePath, templatePath);
    }

    public void isThereTemplateInPicture(String picturePath, String templatePath) {
        this.picturePath = picturePath;
        this.templatePath = templatePath;
        System.out.println("Round " + round++);
        match_method = 5;
        Point firstFound = run(picturePath, templatePath, false);
        System.out.println("FIRST " + firstFound);
        round = 0;
        Point secondFound = run(picturePath, templatePath, false);
        System.out.println("SECOND " + secondFound);
    }

    int round = 0;
    String picturePath, templatePath;
    Boolean use_mask = false;
    Mat img = new Mat(), templ = new Mat();
    Mat mask = new Mat();
    int match_method;
    JLabel imgDisplay = new JLabel(), resultDisplay = new JLabel();
    int foundRound = -1;
    BufferedImage foundImage;
    Core.MinMaxLocResult found = new Core.MinMaxLocResult();

    @SneakyThrows
    public Point run(String imagePath, String templatePath, boolean createFrame) {
        foundRound = 0;
        foundImage = null;
        found = null;

        BufferedImage templateImage = readImage(templatePath);
        Dimension templateDimension = new Dimension(templateImage.getWidth(), templateImage.getHeight());
        BufferedImage image = readImage(imagePath);
        Dimension imageDimension = new Dimension(image.getWidth(), image.getHeight());
        final int MINIMIZE_BY = 20;

        System.out.println("RUN");
        Path path = Paths.get(imagePath);
        while ((imageDimension.getHeight() > templateDimension.getHeight()) && (imageDimension.getWidth() > templateDimension.getWidth())) {
            image = readImage(imagePath);
            imageDimension = new Dimension(image.getWidth(), image.getHeight());
            img = Imgcodecs.imread(imagePath, Imgcodecs.IMREAD_GRAYSCALE);
            templ = Imgcodecs.imread(templatePath, Imgcodecs.IMREAD_GRAYSCALE);
            if (img.empty() || templ.empty() || (use_mask && mask.empty())) {
                System.out.println("Can't read one of the images");
                System.exit(-1);
            }
            getGuessLocation();
            System.out.println("Mimazing");
            imageDimension = new Dimension(image.getWidth() - MINIMIZE_BY, image.getHeight() - MINIMIZE_BY);
            writeJPG(resizeQuality(image, imageDimension, false), Files.newOutputStream(path), 0.85f);
            if (createFrame) createJFrame();
        }
        int dimensionResize = ((foundRound - 1) * MINIMIZE_BY);
        paintRectangle(foundImage, new Rectangle((int) found.maxLoc.x, (int) found.maxLoc.y, templateDimension.width, templateDimension.height));
        Point foundPoint = new Point(found.maxLoc.x + templateDimension.getHeight() / 2, found.maxLoc.y + templateDimension.getWidth() / 2);
        imageDimension = new Dimension(foundImage.getWidth() + dimensionResize, foundImage.getHeight() + dimensionResize);
        writeJPG(resizeQuality(foundImage, imageDimension, false), Files.newOutputStream(path), 0.85f);

        return foundPoint;
    }

    @SneakyThrows
    private Point getGuessLocation() {
        System.out.println("Round " + round);
        Mat result = new Mat();
        Mat img_display = new Mat();
        img.copyTo(img_display);
        int result_cols = img.cols() - templ.cols() + 1;
        int result_rows = img.rows() - templ.rows() + 1;
        result.create(result_rows, result_cols, CvType.CV_32FC1);
        Boolean method_accepts_mask = (Imgproc.TM_SQDIFF == match_method || match_method == Imgproc.TM_CCORR_NORMED);
        if (use_mask && method_accepts_mask) {
            Imgproc.matchTemplate(img, templ, result, match_method, mask);
        } else {
            Imgproc.matchTemplate(img, templ, result, match_method);
        }
        Point matchLoc;
        Core.MinMaxLocResult mmr = Core.minMaxLoc(result);
        if (found == null || mmr.maxVal > found.maxVal) {
            foundRound = round;
            found = mmr;
            foundImage = (BufferedImage) HighGui.toBufferedImage(img_display);
        }
        mmr = found;
        if (match_method == Imgproc.TM_SQDIFF || match_method == Imgproc.TM_SQDIFF_NORMED) {
            matchLoc = mmr.minLoc;
        } else {
            matchLoc = mmr.maxLoc;
        }
        Imgproc.rectangle(img_display, matchLoc, new Point(matchLoc.x + templ.cols(), matchLoc.y + templ.rows()),
                new Scalar(0, 0, 0), 2, 8, 0);
        Imgproc.rectangle(result, matchLoc, new Point(matchLoc.x + templ.cols(), matchLoc.y + templ.rows()),
                new Scalar(0, 0, 0), 2, 8, 0);
        Image tmpImg = HighGui.toBufferedImage(img_display);
        ImageIcon icon = new ImageIcon(tmpImg);
//        createFolder("src/main/resources/pictures/templates/" + round);
        saveFile((BufferedImage) tmpImg, new StringBuilder("src/main/resources/pictures/templates/" + round++ + ".png"));
        imgDisplay.setIcon(icon);
        result.convertTo(result, CvType.CV_8UC1, 255.0);
        tmpImg = HighGui.toBufferedImage(result);
        icon = new ImageIcon(tmpImg);
        resultDisplay.setIcon(icon);
        return found.maxLoc;
    }

    @Override
    public void stateChanged(ChangeEvent e) {
        JSlider source = (JSlider) e.getSource();
        if (!source.getValueIsAdjusting()) {
            match_method = source.getValue();
            getGuessLocation();
        }
    }

    private void createJFrame() {
        String title = "Source image; Control; Result image";
        JFrame frame = new JFrame(title);
        frame.setLayout(new GridLayout(2, 2));
        frame.add(imgDisplay);
        int min = 0, max = 5;
        JSlider slider = new JSlider(JSlider.VERTICAL, min, max, match_method);
        slider.setPaintTicks(true);
        slider.setPaintLabels(true);
        // Set the spacing for the minor tick mark
        slider.setMinorTickSpacing(1);
        // Customizing the labels
        Hashtable<Integer, JLabel> labelTable = new Hashtable<>();
        labelTable.put(new Integer(0), new JLabel("0 - SQDIFF"));
        labelTable.put(new Integer(1), new JLabel("1 - SQDIFF NORMED"));
        labelTable.put(new Integer(2), new JLabel("2 - TM CCORR"));
        labelTable.put(new Integer(3), new JLabel("3 - TM CCORR NORMED"));
        labelTable.put(new Integer(4), new JLabel("4 - TM COEFF"));
        labelTable.put(new Integer(5), new JLabel("5 - TM COEFF NORMED : (Method)"));
        slider.setLabelTable(labelTable);
        slider.addChangeListener(this);
        frame.add(slider);
        frame.add(resultDisplay);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);
    }
}
