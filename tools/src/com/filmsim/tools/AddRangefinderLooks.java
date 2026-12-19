package com.filmsim.tools;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adds the "Leica-like" designed looks without rebuilding the other films (which needs their source LUTs).
 * They are written from public descriptions of the looks, not measured from a Leica or taken from its files.
 *
 * Usage: AddRangefinderLooks <films.csv> <assets dir> <cube output dir>
 */
public class AddRangefinderLooks {
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final String BRAND = "Leica-like";

    public static void main(String[] args) throws IOException {
        File csv = new File(args[0]), assets = new File(args[1]), cubes = new File(args[2]);
        cubes.mkdirs();

        Object[][] looks = {
                {"Natural", "rf_natural", "Colour", r().con(1.08).sho(0.8).sat(0.95)},
                {"Vivid", "rf_vivid", "Colour", r().con(1.18).sho(0.8).sat(1.22)},
                {"Classic", "rf_classic", "Colour", r().con(1.25).sho(0.75).lift(0.05).white(0.97).sat(0.82).gains(1.05, 1.01, 0.93)},
                {"Contemporary", "rf_contemporary", "Colour", r().bri(0.92).con(0.95).sho(0.7).lift(0.02).gains(1.04, 1.0, 0.99)},
                {"Eternal", "rf_eternal", "Colour", r().con(1.35).sho(0.85).sat(1.25).gains(1.04, 0.97, 1.03)},
                {"Chrome", "rf_chrome", "Colour", r().con(1.12).sho(0.75).lift(0.02).sat(0.72)},
                {"Teal", "rf_teal", "Colour", r().con(1.15).sho(0.75).lift(0.02).sat(0.9).axis(30, 1.2, 0.7).gains(0.93, 1.02, 1.06)},
                {"Brass", "rf_brass", "Colour", r().bri(0.95).con(1.05).sho(0.7).lift(0.03).sat(1.05).gains(1.09, 1.02, 0.88)},
                {"Selenium", "rf_selenium", "Black & white", r().con(0.95).sho(0.75).lift(0.04).mono(0.3, 0.6, 0.1).gains(0.98, 0.99, 1.04)},
                {"Sepia", "rf_sepia", "Black & white", r().con(1.05).sho(0.75).lift(0.03).mono(0.3, 0.6, 0.1).gains(1.1, 0.99, 0.82)},
                {"Monochrome HC", "rf_mono_hc", "Black & white", r().con(1.45).sho(0.85).mono(0.35, 0.55, 0.1)},
        };

        List<String> rows = Files.readAllLines(csv.toPath(), UTF8);
        for (String row : rows) {
            if (row.startsWith("design:rf_")) throw new IOException("the looks are already in " + csv.getName());
        }
        File index = new File(assets, "films.txt");
        List<String> films = new ArrayList<String>(Files.readAllLines(index.toPath(), UTF8));
        int n = films.size();
        StringBuilder csvAdd = new StringBuilder(), indexAdd = new StringBuilder();
        for (Object[] look : looks) {
            String name = (String) look[0], id = (String) look[1], type = (String) look[2];
            Designer.RECIPES.put(id, (Designer.Recipe) look[3]);
            LutParams p = Designer.build(id);
            String file = String.format(Locale.US, "%02d.bin", n++);
            File bin = new File(new File(assets, "films"), file);
            if (bin.exists()) throw new IOException(file + " already exists");
            p.save(bin);
            indexAdd.append(file).append('|').append(name).append('|').append(BRAND).append('|').append(type).append("|-1.0\n");
            csvAdd.append("design:").append(id).append('|').append(name).append('|').append(BRAND).append('|').append(type).append('\n');
            writeCube(new File(cubes, "LL_" + name.replace(' ', '_') + ".cube"), name, p);
            System.out.println(file + "  " + name);
        }
        Files.write(index.toPath(), indexAdd.toString().getBytes(UTF8), java.nio.file.StandardOpenOption.APPEND);
        Files.write(csv.toPath(), csvAdd.toString().getBytes(UTF8), java.nio.file.StandardOpenOption.APPEND);
    }

    private static Designer.Recipe r() {
        return new Designer.Recipe();
    }

    /** The same curve + matrix as a 33 point Rec.709 cube, red fastest. */
    private static void writeCube(File f, String name, LutParams p) throws IOException {
        int s = 33;
        PrintWriter w = new PrintWriter(f, "UTF-8");
        try {
            w.println("TITLE \"" + BRAND + " " + name + "\"");
            w.println("LUT_3D_SIZE " + s);
            double[] u = new double[3];
            for (int b = 0; b < s; b++) for (int g = 0; g < s; g++) for (int r = 0; r < s; r++) {
                int[] in = {r, g, b};
                for (int c = 0; c < 3; c++) u[c] = p.gamma[(int) Math.round(in[c] / (s - 1.0) * 1023)] / 1023.0;
                StringBuilder line = new StringBuilder();
                for (int j = 0; j < 3; j++) {
                    double o = 0;
                    for (int c = 0; c < 3; c++) o += p.matrix[j * 3 + c] / 1024.0 * u[c];
                    if (j > 0) line.append(' ');
                    line.append(String.format(Locale.US, "%.6f", Math.max(0, Math.min(1, o))));
                }
                w.println(line);
            }
        } finally {
            w.close();
        }
    }
}
