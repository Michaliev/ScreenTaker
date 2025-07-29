package TemplateMatcher;

import lombok.*;
import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.core.Point;
import org.opencv.imgproc.Imgproc;


import java.awt.image.BufferedImage;

@Setter
@Getter
@RequiredArgsConstructor
public class Guess {
    Mat mat;
    Core.MinMaxLocResult mmr = new Core.MinMaxLocResult();
    final int foundRound;
    BufferedImage foundImage;
    Point matchLoc;
    double x, y;



    public boolean isGivenMaxBigger(double maxVal) {
        return maxVal > mmr.maxVal;
    }

    public void setMatchLocMmr(Core.MinMaxLocResult mmr, int match_method) {
        if (match_method == Imgproc.TM_SQDIFF || match_method == Imgproc.TM_SQDIFF_NORMED) {
            this.matchLoc = mmr.minLoc;
        } else {
            this.matchLoc = mmr.maxLoc;
        }
        x=this.matchLoc.x;
        y=this.matchLoc.y;
        this.mmr = mmr;
    }


}
