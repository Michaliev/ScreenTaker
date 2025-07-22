package TemplateMatcher;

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
import java.util.ArrayList;
import java.util.Hashtable;

import static composites.Helpers.*;
import static screenCapture.Helper.resizeImage;


class ElementFinder implements ChangeListener {
    public static void main(String... args) {
        clearFolder("src/main/resources/pictures/templates/");

        OpenCV.loadLocally();
        new ElementFinder();
    }

    public ElementFinder() {
        changeSizeOfTemplate("skeleton2.png", new Rectangle(75, 75));
        String templatePath = "src/main/resources/templates/img_1.png";
        BufferedImage bfImg = readImage(templatePath);
        saveFile(resizeImage(templatePath, new Rectangle(bfImg.getWidth(), bfImg.getHeight())), new StringBuilder(templatePath));

        String picturePath = "src/main/resources/pictures/main.png";
        while (!isThereTemplateInPicture(picturePath, templatePath)) {
            final int MINIMIZE_BY = 10;
            System.out.println("Mimazing");
            BufferedImage image = readImage(picturePath);
            Rectangle imageRectangle = new Rectangle(image.getWidth() - 5, image.getHeight() - 10);
            saveFile(resizeImage(image, imageRectangle, false), new StringBuilder(picturePath));
        }
    }

    private void populateGuesses() {
        guessPoints = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            match_method = i;
            guessPoints.add(run(picturePath, templatePath, false));
        }
    }

    public boolean isThereTemplateInPicture(String picturePath, String templatePath) {
        this.picturePath = picturePath;
        this.templatePath = templatePath;
        populateGuesses();
        Point currentPoint = guessPoints.get(0);
        for (Point point : guessPoints)
            if (!currentPoint.equals(point))
                return false;

        return true;
    }

    ArrayList<Point> guessPoints;
    String picturePath, templatePath;
    Boolean use_mask = false;
    Mat img = new Mat(), templ = new Mat();
    Mat mask = new Mat();
    int match_method;
    JLabel imgDisplay = new JLabel(), resultDisplay = new JLabel();

    public Point run(String imagePath, String templatePath, boolean createFrame) {
        img = Imgcodecs.imread(imagePath, Imgcodecs.IMREAD_COLOR);
        templ = Imgcodecs.imread(templatePath, Imgcodecs.IMREAD_UNCHANGED);

//        if (args.length > 2) {
//            use_mask = true;
//            mask = Imgcodecs.imread(args[2], Imgcodecs.IMREAD_COLOR);
//        }
        if (img.empty() || templ.empty() || (use_mask && mask.empty())) {
            System.out.println("Can't read one of the images");
            System.exit(-1);
        }
        Point guess = getGuessLocation();
        if (createFrame) createJFrame();
        return guess;
    }

    private Point getGuessLocation() {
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
        Core.normalize(result, result, 0, 1, Core.NORM_MINMAX, -1, new Mat());
        Point matchLoc;
        Core.MinMaxLocResult mmr = Core.minMaxLoc(result);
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
        saveFile((BufferedImage) tmpImg, new StringBuilder("src/main/resources/pictures/templates/" + matchLoc.toString() + ".png"));
        imgDisplay.setIcon(icon);
        result.convertTo(result, CvType.CV_8UC1, 255.0);
        tmpImg = HighGui.toBufferedImage(result);
        icon = new ImageIcon(tmpImg);
        resultDisplay.setIcon(icon);
        return matchLoc;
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
