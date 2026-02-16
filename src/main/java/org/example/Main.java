package org.example;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Scanner;

public class Main {

    /**
     * Класс для хранения HSV значений
     */
    public static class HSV {
        public final float hue;        // 0-360 градусов
        public final float saturation; // 0-1
        public final float value;      // 0-1

        public HSV(float hue, float saturation, float value) {
            this.hue = hue;
            this.saturation = saturation;
            this.value = value;
        }
    }

    /**
     * Конвертирует RGB в HSV
     */
    public static HSV rgbToHsv(int r, int g, int b) {
        float red = r / 255.0f;
        float green = g / 255.0f;
        float blue = b / 255.0f;

        float max = Math.max(Math.max(red, green), blue);
        float min = Math.min(Math.min(red, green), blue);
        float delta = max - min;

        float hue = 0;
        if (delta != 0) {
            if (max == red) {
                hue = 60 * (((green - blue) / delta) % 6);
            } else if (max == green) {
                hue = 60 * (((blue - red) / delta) + 2);
            } else {
                hue = 60 * (((red - green) / delta) + 4);
            }
        }

        if (hue < 0) {
            hue += 360;
        }

        float saturation = (max == 0) ? 0 : delta / max;
        float value = max;

        return new HSV(hue, saturation, value);
    }

    /**
     * Загружает изображение из файла
     */
    public static BufferedImage loadImage(String filePath) {
        try {
            File file = new File(filePath);
            BufferedImage image = ImageIO.read(file);
            System.out.println("✅ Изображение загружено: " + filePath);
            System.out.println("   Размер: " + image.getWidth() + "x" + image.getHeight());
            return image;
        } catch (IOException e) {
            System.err.println("❌ Ошибка загрузки изображения: " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.err.println("❌ Неподдерживаемый формат изображения");
            return null;
        }
    }

    /**
     * Конвертирует изображение из RGB в HSV и сохраняет результат
     * H -> Красный канал (0-255, где 255 = 360°)
     * S -> Зеленый канал (0-255)
     * V -> Синий канал (0-255)
     */
    public static void convertAndSaveHSV(String inputPath, String outputPath) {
        // Загружаем изображение
        BufferedImage originalImage = loadImage(inputPath);
        if (originalImage == null) {
            return;
        }

        int width = originalImage.getWidth();
        int height = originalImage.getHeight();

        System.out.println("🔄 Конвертация RGB -> HSV...");

        // Создаем новое изображение для хранения HSV данных
        BufferedImage hsvImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        // Обрабатываем каждый пиксель
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = originalImage.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                HSV hsv = rgbToHsv(r, g, b);

                // Кодируем HSV в RGB каналы:
                // R = Hue (0-360° -> 0-255)
                // G = Saturation (0-1 -> 0-255)
                // B = Value (0-1 -> 0-255)
                int hChannel = (int)((hsv.hue / 360.0f) * 255);
                int sChannel = (int)(hsv.saturation * 255);
                int vChannel = (int)(hsv.value * 255);

                int hsvRGB = (hChannel << 16) | (sChannel << 8) | vChannel;
                hsvImage.setRGB(x, y, hsvRGB);
            }
        }

        // Сохраняем изображение
        try {
            File outputFile = new File(outputPath);

            // Определяем формат по расширению файла
            String extension = outputPath.substring(outputPath.lastIndexOf('.') + 1).toLowerCase();

            if (!extension.equals("png") && !extension.equals("jpg") &&
                    !extension.equals("jpeg") && !extension.equals("bmp")) {
                System.out.println("⚠️ Неподдерживаемый формат, сохраняем как PNG");
                extension = "png";
                outputPath = outputPath.substring(0, outputPath.lastIndexOf('.')) + ".png";
                outputFile = new File(outputPath);
            }

            ImageIO.write(hsvImage, extension, outputFile);
            System.out.println("✅ HSV изображение сохранено: " + outputPath);

            // Показываем статистику первого пикселя для примера
            if (width > 0 && height > 0) {
                int firstRGB = originalImage.getRGB(0, 0);
                int r = (firstRGB >> 16) & 0xFF;
                int g = (firstRGB >> 8) & 0xFF;
                int b = firstRGB & 0xFF;
                HSV firstHSV = rgbToHsv(r, g, b);

                System.out.println("\n📊 Пример (первый пиксель):");
                System.out.println("   RGB: (" + r + ", " + g + ", " + b + ")");
                System.out.printf("   HSV: (%.1f°, %.3f, %.3f)%n",
                        firstHSV.hue, firstHSV.saturation, firstHSV.value);
            }

        } catch (IOException e) {
            System.err.println("❌ Ошибка сохранения изображения: " + e.getMessage());
        }
    }

    /**
     * Проверяет существование файла
     */
    public static boolean fileExists(String filePath) {
        File file = new File(filePath);
        return file.exists() && !file.isDirectory();
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("🎨 Конвертер RGB -> HSV");
        System.out.println("========================");

        String inputFile;

        // Запрашиваем имя входного файла, пока не получим существующий файл
        while (true) {
            System.out.print("\n📁 Введите путь к изображению: ");
            inputFile = scanner.nextLine().trim();

            if (inputFile.isEmpty()) {
                System.out.println("❌ Путь не может быть пустым");
                continue;
            }

            if (!fileExists(inputFile)) {
                System.out.println("❌ Файл не найден: " + inputFile);
                System.out.println("   Проверьте путь и попробуйте снова");
                continue;
            }

            break;
        }

        // Формируем имя выходного файла
        String outputFile;
        int lastDot = inputFile.lastIndexOf('.');
        if (lastDot > 0) {
            // Если есть расширение, добавляем "_hsv" перед ним
            String nameWithoutExt = inputFile.substring(0, lastDot);
            String ext = inputFile.substring(lastDot);
            outputFile = nameWithoutExt + "_hsv" + ext;
        } else {
            // Если нет расширения, просто добавляем "_hsv.png"
            outputFile = inputFile + "_hsv.png";
        }

        System.out.println("💾 Будет сохранено как: " + outputFile);
        System.out.print("\nПродолжить? (д/н): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if (confirm.equals("д") || confirm.equals("да") || confirm.equals("y") || confirm.equals("yes")) {
            // Конвертируем и сохраняем
            convertAndSaveHSV(inputFile, outputFile);
            System.out.println("\n✨ Готово!");
        } else {
            System.out.println("❌ Операция отменена");
        }

        scanner.close();
    }
}