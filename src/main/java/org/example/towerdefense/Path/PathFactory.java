package org.example.towerdefense.Path;

import javafx.geometry.Point2D;

import java.util.List;

public class PathFactory {
    public static GamePath createPath(String difficulty) {

        List<GamePath.BezierSegment> segments;

        switch (difficulty) {

            case "easy":
                segments = List.of(
                        // start run
                        new GamePath.BezierSegment(
                                new Point2D(-30, 460), new Point2D(53, 460),
                                new Point2D(137, 460), new Point2D(220, 460)
                        ),
                        // corner right -> down
                        new GamePath.BezierSegment(
                                new Point2D(220, 460), new Point2D(253, 460),
                                new Point2D(280, 487), new Point2D(280, 520)
                        ),
                        // down
                        new GamePath.BezierSegment(
                                new Point2D(280, 520), new Point2D(280, 547),
                                new Point2D(280, 573), new Point2D(280, 600)
                        ),
                        // corner down -> right
                        new GamePath.BezierSegment(
                                new Point2D(280, 600), new Point2D(280, 633),
                                new Point2D(307, 660), new Point2D(340, 660)
                        ),
                        // bottom run
                        new GamePath.BezierSegment(
                                new Point2D(340, 660), new Point2D(400, 660),
                                new Point2D(460, 660), new Point2D(520, 660)
                        ),
                        // corner right -> up
                        new GamePath.BezierSegment(
                                new Point2D(520, 660), new Point2D(553, 660),
                                new Point2D(580, 633), new Point2D(580, 600)
                        ),
                        // up
                        new GamePath.BezierSegment(
                                new Point2D(580, 600), new Point2D(580, 447),
                                new Point2D(580, 293), new Point2D(580, 140)
                        ),
                        // corner up -> right
                        new GamePath.BezierSegment(
                                new Point2D(580, 140), new Point2D(580, 107),
                                new Point2D(607, 80), new Point2D(640, 80)
                        ),
                        // top run
                        new GamePath.BezierSegment(
                                new Point2D(640, 80), new Point2D(680, 80),
                                new Point2D(720, 80), new Point2D(760, 80)
                        ),
                        // corner right -> down
                        new GamePath.BezierSegment(
                                new Point2D(760, 80), new Point2D(793, 80),
                                new Point2D(820, 107), new Point2D(820, 140)
                        ),
                        // down
                        new GamePath.BezierSegment(
                                new Point2D(820, 140), new Point2D(820, 193),
                                new Point2D(820, 247), new Point2D(820, 300)
                        ),
                        // corner down -> right
                        new GamePath.BezierSegment(
                                new Point2D(820, 300), new Point2D(820, 333),
                                new Point2D(847, 360), new Point2D(880, 360)
                        ),
                        // exit
                        new GamePath.BezierSegment(
                                new Point2D(880, 360), new Point2D(920, 360),
                                new Point2D(960, 360), new Point2D(1000, 360)
                        )
                );
                break;

            case "normal":
                segments = List.of(
                        // start run
                        new GamePath.BezierSegment(
                                new Point2D(-70, 382), new Point2D(20, 382),
                                new Point2D(110, 382), new Point2D(200, 382)
                        ),
                        // corner up (radius 75)
                        new GamePath.BezierSegment(
                                new Point2D(200, 382), new Point2D(241, 382),
                                new Point2D(275, 348), new Point2D(275, 307)
                        ),
                        // vertical up at x=275
                        new GamePath.BezierSegment(
                                new Point2D(275, 307), new Point2D(275, 269),
                                new Point2D(275, 229), new Point2D(275, 196)
                        ),
                        // hump: left -> top (center 376.5,196, r=101.5)
                        new GamePath.BezierSegment(
                                new Point2D(275, 196), new Point2D(275, 140),
                                new Point2D(320, 95), new Point2D(376, 95)
                        ),
                        // hump: top -> right
                        new GamePath.BezierSegment(
                                new Point2D(376, 95), new Point2D(432, 95),
                                new Point2D(478, 140), new Point2D(478, 196)
                        ),
                        // vertical down at x=478
                        new GamePath.BezierSegment(
                                new Point2D(478, 196), new Point2D(478, 337),
                                new Point2D(478, 477), new Point2D(478, 618)
                        ),
                        // bottom-left corner (radius 50)
                        new GamePath.BezierSegment(
                                new Point2D(478, 618), new Point2D(478, 646),
                                new Point2D(500, 668), new Point2D(528, 668)
                        ),
                        // bottom run at y=668
                        new GamePath.BezierSegment(
                                new Point2D(528, 668), new Point2D(622, 668),
                                new Point2D(716, 668), new Point2D(810, 668)
                        ),
                        // bottom-right corner up (radius 50)
                        new GamePath.BezierSegment(
                                new Point2D(810, 668), new Point2D(838, 668),
                                new Point2D(860, 646), new Point2D(860, 618)
                        ),
                        // up the right side of the loop
                        new GamePath.BezierSegment(
                                new Point2D(860, 618), new Point2D(860, 571),
                                new Point2D(860, 525), new Point2D(860, 478)
                        ),
                        // loop: right -> top (center 764,478, r=96)
                        new GamePath.BezierSegment(
                                new Point2D(860, 478), new Point2D(860, 425),
                                new Point2D(817, 382), new Point2D(764, 382)
                        ),
                        // loop: top -> left
                        new GamePath.BezierSegment(
                                new Point2D(764, 382), new Point2D(711, 382),
                                new Point2D(668, 425), new Point2D(668, 478)
                        ),
                        // loop: left -> bottom
                        new GamePath.BezierSegment(
                                new Point2D(668, 478), new Point2D(668, 531),
                                new Point2D(711, 574), new Point2D(764, 574)
                        ),
                        // exit to the right at y=574
                        new GamePath.BezierSegment(
                                new Point2D(764, 574), new Point2D(863, 574),
                                new Point2D(961, 574), new Point2D(1060, 574)
                        )
                );
                break;

            case "hard":
                segments = List.of(

                        // START
                        new GamePath.BezierSegment(
                                new Point2D(-30, 100),
                                new Point2D(-30, 100),
                                new Point2D(680, 100),
                                new Point2D(680, 100)
                        ),

                        // Kurve 1 (rechts -> runter)
                        new GamePath.BezierSegment(
                                new Point2D(680, 100),
                                new Point2D(710, 100),
                                new Point2D(710, 130),
                                new Point2D(710, 160)
                        ),

                        // runter
                        new GamePath.BezierSegment(
                                new Point2D(710, 160),
                                new Point2D(710, 160),
                                new Point2D(710, 210),
                                new Point2D(710, 210)
                        ),

                        // Kurve 2 (runter -> links)
                        new GamePath.BezierSegment(
                                new Point2D(710, 210),
                                new Point2D(710, 240),
                                new Point2D(680, 240),
                                new Point2D(650, 240)
                        ),

                        // nach links
                        new GamePath.BezierSegment(
                                new Point2D(650, 240),
                                new Point2D(650, 240),
                                new Point2D(280, 240),
                                new Point2D(280, 240)
                        ),

                        // Kurve 3 (links -> runter)
                        new GamePath.BezierSegment(
                                new Point2D(280, 240),
                                new Point2D(250, 240),
                                new Point2D(250, 270),
                                new Point2D(250, 300)
                        ),

                        // runter
                        new GamePath.BezierSegment(
                                new Point2D(250, 300),
                                new Point2D(250, 300),
                                new Point2D(250, 350),
                                new Point2D(250, 350)
                        ),

                        // Kurve 4 (runter -> rechts)
                        new GamePath.BezierSegment(
                                new Point2D(250, 350),
                                new Point2D(250, 380),
                                new Point2D(280, 380),
                                new Point2D(310, 380)
                        ),

                        // nach rechts
                        new GamePath.BezierSegment(
                                new Point2D(310, 380),
                                new Point2D(310, 380),
                                new Point2D(680, 380),
                                new Point2D(680, 380)
                        ),

                        // Kurve 5 (rechts -> runter)
                        new GamePath.BezierSegment(
                                new Point2D(680, 380),
                                new Point2D(710, 380),
                                new Point2D(710, 410),
                                new Point2D(710, 440)
                        ),

                        // runter
                        new GamePath.BezierSegment(
                                new Point2D(710, 440),
                                new Point2D(710, 440),
                                new Point2D(710, 490),
                                new Point2D(710, 490)
                        ),

                        // Kurve 6 (runter -> links)
                        new GamePath.BezierSegment(
                                new Point2D(710, 490),
                                new Point2D(710, 520),
                                new Point2D(680, 520),
                                new Point2D(650, 520)
                        ),

                        // links
                        new GamePath.BezierSegment(
                                new Point2D(650, 520),
                                new Point2D(650, 520),
                                new Point2D(280, 520),
                                new Point2D(280, 520)
                        ),

                        // Kurve 7 (links -> runter)
                        new GamePath.BezierSegment(
                                new Point2D(280, 520),
                                new Point2D(250, 520),
                                new Point2D(250, 550),
                                new Point2D(250, 580)
                        ),

                        // runter
                        new GamePath.BezierSegment(
                                new Point2D(250, 580),
                                new Point2D(250, 580),
                                new Point2D(250, 630),
                                new Point2D(250, 630)
                        ),

                        // Kurve 8 (runter -> rechts)
                        new GamePath.BezierSegment(
                                new Point2D(250, 630),
                                new Point2D(250, 660),
                                new Point2D(280, 660),
                                new Point2D(310, 660)
                        ),

                        // rechts
                        new GamePath.BezierSegment(
                                new Point2D(310, 660),
                                new Point2D(310, 660),
                                new Point2D(680, 660),
                                new Point2D(680, 660)
                        ),

                        // letzte Kurve (rechts -> raus)
                        new GamePath.BezierSegment(
                                new Point2D(680, 660),
                                new Point2D(800, 660),
                                new Point2D(900, 660),
                                new Point2D(1000, 660)
                        )
                );
                break;

            default:
                throw new IllegalArgumentException("Unknown difficulty: " + difficulty);
        }

        return new GamePath(segments, 200);
    }
}