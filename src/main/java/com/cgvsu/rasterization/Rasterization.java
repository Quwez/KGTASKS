package com.cgvsu.rasterization;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelWriter;
import javafx.scene.paint.Color;

public class Rasterization {

    public static void drawRectangle(
            final GraphicsContext graphicsContext,
            final int x, final int y,
            final int width, final int height,
            final Color color)
    {
        final PixelWriter pixelWriter = graphicsContext.getPixelWriter();

        for (int row = y; row < y + height; ++row)
            for (int col = x; col < x + width; ++col)
                pixelWriter.setColor(col, row, color);
    }

    // Переделал метод: теперь без else и без отдельной проверки на точку.
    // Если линия крутая (|dy| > |dx|), меняю x и y местами, чтобы главная ось
    // всегда была x. Тогда хватает одного цикла.
    public static void drawLine(
            final GraphicsContext graphicsContext,
            int x0, int y0, final Color c0,
            int x1, int y1, final Color c1)
    {
        final PixelWriter pixelWriter = graphicsContext.getPixelWriter();

        // отдельный случай: отрезок в одну точку (иначе 0/0 = NaN для цвета)
        if (x1 == x0 && y1 == y0) {
            pixelWriter.setColor(x0, y0, c0);
            return;
        }

        // транспонируем координаты для крутых линий
        boolean transposed = Math.abs(y1 - y0) > Math.abs(x1 - x0);
        if (transposed) {
            int tmp = x0;
            x0 = y0;
            y0 = tmp;
            tmp = x1;
            x1 = y1;
            y1 = tmp;
        }

        // рисуем всегда слева направо, поэтому точки и цвета тоже меняем местами
        Color colorStart = c0;
        Color colorEnd = c1;
        if (x0 > x1) {
            int tmp = x0;
            x0 = x1;
            x1 = tmp;
            tmp = y0;
            y0 = y1;
            y1 = tmp;

            Color tmpColor = colorStart;
            colorStart = colorEnd;
            colorEnd = tmpColor;
        }

        int deltax = x1 - x0;
        int deltay = Math.abs(y1 - y0);
        int diry = y1 > y0 ? 1 : -1;

        int error = 0;
        int deltaerr = deltay + 1;
        int y = y0;

        // один общий цикл: ветка для deltay > deltax больше не нужна
        for (int x = x0; x <= x1; ++x) {
            int px = transposed ? y : x;
            int py = transposed ? x : y;

            pixelWriter.setColor(px, py, getColor(x0, y0, x1, y1, x, y, colorStart, colorEnd));

            error = error + deltaerr;
            if (error >= deltax + 1) {
                y = y + diry;
                error = error - (deltax + 1);
            }
        }
    }

    private static Color getColor(int x0, int y0, int x1, int y1, int x, int y, Color c0, Color c1) {
        double distFull = Math.sqrt(Math.pow(x1 - x0, 2) + Math.pow(y1 - y0, 2));
        double distCurr = Math.sqrt(Math.pow(x - x0, 2) + Math.pow(y - y0, 2));
        double ratio = distCurr / distFull;

        if (ratio > 1.0) ratio = 1.0;
        if (ratio < 0.0) ratio = 0.0;

        double r = c0.getRed() + ratio * (c1.getRed() - c0.getRed());
        double g = c0.getGreen() + ratio * (c1.getGreen() - c0.getGreen());
        double b = c0.getBlue() + ratio * (c1.getBlue() - c0.getBlue());

        return new Color(r, g, b, 1.0);
    }
}