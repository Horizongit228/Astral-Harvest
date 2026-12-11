package dev.astralharvest;

import java.util.*;

/** Pure, deterministic structure data. Coordinates are relative to the root. */
public final class GrowthPlan {
    public enum Kind { STAR, MOON, TOWER }
    public enum Part { STEM, LEAF, PETAL, FRUIT }
    public record Cell(int x, int y, int z, int stage, Part part) {}
    private static Cell c(int x,int y,int z,int stage,Part part) { return new Cell(x,y,z,stage,part); }
    private static final List<Cell> STAR = List.of(
        c(0,1,0,1,Part.STEM), c(0,2,0,1,Part.STEM),
        c(1,1,0,2,Part.LEAF), c(-1,1,0,2,Part.LEAF), c(0,1,1,2,Part.LEAF), c(0,1,-1,2,Part.LEAF),
        c(0,3,0,2,Part.STEM), c(1,3,0,3,Part.PETAL), c(-1,3,0,3,Part.PETAL), c(0,3,1,3,Part.PETAL), c(0,3,-1,3,Part.PETAL), c(0,4,0,3,Part.FRUIT));
    private static final List<Cell> MOON = List.of(
        c(0,1,0,1,Part.STEM), c(0,2,0,1,Part.STEM), c(0,3,0,1,Part.STEM),
        c(-1,2,0,2,Part.LEAF), c(1,3,0,2,Part.LEAF), c(0,3,1,2,Part.LEAF), c(0,3,-1,2,Part.LEAF), c(0,4,0,2,Part.STEM),
        c(-1,4,0,3,Part.PETAL), c(1,4,0,3,Part.PETAL), c(-2,4,0,3,Part.PETAL), c(-2,5,0,3,Part.FRUIT), c(-1,5,0,3,Part.PETAL), c(0,5,0,3,Part.FRUIT), c(0,4,1,3,Part.PETAL), c(0,4,-1,3,Part.PETAL));
    private static final List<Cell> TOWER = List.of(
        c(0,1,0,1,Part.STEM), c(0,2,0,1,Part.STEM), c(0,3,0,1,Part.STEM), c(0,4,0,1,Part.STEM),
        c(1,2,0,2,Part.STEM), c(-1,2,0,2,Part.STEM), c(0,2,1,2,Part.STEM), c(0,2,-1,2,Part.STEM), c(1,3,0,2,Part.LEAF), c(-1,3,0,2,Part.LEAF), c(0,3,1,2,Part.LEAF), c(0,3,-1,2,Part.LEAF),
        c(0,5,0,3,Part.FRUIT), c(1,4,0,3,Part.PETAL), c(-1,4,0,3,Part.PETAL), c(0,4,1,3,Part.PETAL), c(0,4,-1,3,Part.PETAL), c(1,3,1,3,Part.FRUIT), c(-1,3,-1,3,Part.FRUIT));
    public static List<Cell> cells(Kind k) { return switch(k) { case STAR -> STAR; case MOON -> MOON; case TOWER -> TOWER; }; }
    public static List<Cell> stage(Kind k,int stage) { return cells(k).stream().filter(c -> c.stage()==stage).toList(); }
    private GrowthPlan() {}
}
