package View;

import Model.FireModel;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

public class FireView extends JPanel {
    private final FireModel model;
    private final BufferedImage backgroundImage;
    private final Color[] colorPalette;
    private final BufferedImage argbBuffer;

    public FireView(FireModel model) {
        this.model = model;
        this.argbBuffer = new BufferedImage(model.fireWidth, model.fireHeight, BufferedImage.TYPE_INT_ARGB);
        this.colorPalette = createStepBasedPalette();
        this.backgroundImage = loadBackgroundImage();
        setPreferredSize(new Dimension(model.fireWidth * 3, model.fireHeight * 3));
        setBackground(Color.BLACK);
    }

    private BufferedImage loadBackgroundImage() {
        try {
            File imageFile = new File("C:\\Users\\Usuario\\IdeaProjects\\FUEGOINTERFACES\\src\\chimenea.jpg");
            if (imageFile.exists()) {
                BufferedImage img = ImageIO.read(imageFile);
                // CARGAR IMAGEN ORIGINAL SIN REDIMENSIONAR
                return img;
            } else {
                System.out.println("No se encontró la imagen en: C:\\Users\\Usuario\\Downloads\\chimenea.jpg");
                System.out.println("Usando fondo por defecto");
            }
        } catch (IOException e) {
            System.out.println("No se pudo cargar la imagen de fondo: " + e.getMessage());
        }
        return createDefaultBackground();
    }

    private BufferedImage createDefaultBackground() {
        // CREAR FONDO CON TAMAÑO GRANDE PARA EVITAR PIXELADO AL ESCALAR
        int bgWidth = 1200;
        int bgHeight = 900;
        BufferedImage bg = new BufferedImage(bgWidth, bgHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = bg.createGraphics();

        // MÁXIMA CALIDAD PARA EL DIBUJO DEL FONDO
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        GradientPaint gradient = new GradientPaint(0, 0, new Color(20, 20, 40),
                0, bgHeight, new Color(5, 5, 15));
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, bgWidth, bgHeight);

        g2d.setColor(new Color(80, 60, 40));
        g2d.fillRect(bgWidth/4, bgHeight/2, bgWidth/2, bgHeight/2);

        g2d.dispose();
        return bg;
    }

    private Color[] createStepBasedPalette() {
        Color[] palette = new Color[256]; // 256 colores para todo el rango de temperatura

        // COLORES BASE DEL GRADIENTE - CAMBIA ESTOS 4 COLORES SEGÚN PREFERENCIAS
        Color[] baseColors = {
                new Color(0, 0, 0, 0),        // Negro transparente (frío)
                new Color(255, 10, 0, 100),   // Rojo oscuro
                new Color(255, 190, 0, 230),  // Naranja
                new Color(255, 255, 250, 255) // Amarillo claro (caliente)
        };

        // PUNTOS DEL GRADIENTE (0-255)
        int[] gradientStops = {0, 80, 180, 255};

        // GENERAR GRADIENTE
        for (int i = 0; i < 256; i++) {
            palette[i] = calculateGradientColor(i, baseColors, gradientStops);
        }

        return palette;
    }

    private Color calculateGradientColor(int temperature, Color[] baseColors, int[] stops) {
        // ENCONTRAR SEGMENTO DEL GRADIENTE
        int segment = 0;
        for (int i = 1; i < stops.length; i++) {
            if (temperature <= stops[i]) {
                segment = i - 1;
                break;
            }
        }

        // CALCULAR FACTOR DE INTERPOLACIÓN (0.0 - 1.0)
        int segmentStart = stops[segment];
        int segmentEnd = stops[segment + 1];
        float factor = (float)(temperature - segmentStart) / (segmentEnd - segmentStart);

        // INTERPOLAR COLORES
        Color startColor = baseColors[segment];
        Color endColor = baseColors[segment + 1];

        int r = (int)(startColor.getRed() + factor * (endColor.getRed() - startColor.getRed()));
        int g = (int)(startColor.getGreen() + factor * (endColor.getGreen() - startColor.getGreen()));
        int b = (int)(startColor.getBlue() + factor * (endColor.getBlue() - startColor.getBlue()));
        int a = (int)(startColor.getAlpha() + factor * (endColor.getAlpha() - startColor.getAlpha()));

        return new Color(
                Math.min(255, Math.max(0, r)),
                Math.min(255, Math.max(0, g)),
                Math.min(255, Math.max(0, b)),
                Math.min(255, Math.max(0, a))
        );
    }

    public void renderFireFrame() {
        renderTemperatureBasedARGBFire();
        repaint();
    }

    private void renderTemperatureBasedARGBFire() {
        Graphics2D argbG2d = argbBuffer.createGraphics();
        argbG2d.setComposite(AlphaComposite.Clear);
        argbG2d.fillRect(0, 0, model.fireWidth, model.fireHeight);
        argbG2d.setComposite(AlphaComposite.SrcOver);
        argbG2d.dispose();

        for (int y = 0; y < model.fireHeight; y++) {
            if (y == model.fireHeight -1) continue;
            if (y == model.fireHeight -2) continue;

            for (int x = 0; x < model.fireWidth; x++) {
                int pos = y * model.fireWidth + x;
                int temperature = model.getCurrentTemperature(pos);

                if (temperature > 5) {
                    int argbColor = getTemperatureBasedARGBColor(temperature, x, y);
                    argbBuffer.setRGB(x, y, argbColor);
                }
            }
        }
    }

    private int getTemperatureBasedARGBColor(int temperature, int x, int y) {
        // USAR DIRECTAMENTE LA TEMPERATURA COMO ÍNDICE (0-255)
        int colorIndex = Math.min(255, Math.max(0, temperature));
        return colorPalette[colorIndex].getRGB();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        // Calcular relación de aspecto
        double bgAspect = (double)backgroundImage.getWidth() / backgroundImage.getHeight();
        double windowAspect = (double)getWidth() / getHeight();

        int bgRenderWidth, bgRenderHeight;
        int bgRenderX, bgRenderY;

        // Escalar fondo manteniendo relación de aspecto
        if (windowAspect > bgAspect) {
            bgRenderHeight = getHeight();
            bgRenderWidth = (int)(getHeight() * bgAspect);
            bgRenderX = (getWidth() - bgRenderWidth) / 2;
            bgRenderY = 0;
        } else {
            bgRenderWidth = getWidth();
            bgRenderHeight = (int)(getWidth() / bgAspect);
            bgRenderX = 0;
            bgRenderY = (getHeight() - bgRenderHeight) / 2;
        }

        // 1. Dibujar fondo escalado (SOLO UN ESCALADO CON INTERPOLACIÓN BICÚBICA)
        g2d.drawImage(backgroundImage, bgRenderX, bgRenderY, bgRenderWidth, bgRenderHeight, null);

        // 2. Calcular posición y escala del fuego RELATIVA al fondo
        double scaleFactorX = (double)bgRenderWidth / backgroundImage.getWidth();
        double scaleFactorY = (double)bgRenderHeight / backgroundImage.getHeight();

        // POSICIÓN Y TAMAÑO RELATIVOS - AJUSTA ESTOS VALORES
        double fireRelativeX = 0.52;      // Centro horizontal
        double fireRelativeY = 0.38;      // 60% desde arriba (AJUSTA: menor = más arriba)
        double fireRelativeWidth = 0.27;  // 70% del ancho del fondo (AJUSTA: 0.1-1.0)
        double fireRelativeHeight = 0.8; // 80% del alto del fondo (AJUSTA: 0.1-1.0)

        // Calcular posición y tamaño absolutos
        int fireX = bgRenderX + (int)(bgRenderWidth * fireRelativeX - (bgRenderWidth * fireRelativeWidth) / 2);
        int fireY = bgRenderY + (int)(bgRenderHeight * fireRelativeY - (bgRenderHeight * fireRelativeHeight) / 2);
        int fireWidth = (int)(bgRenderWidth * fireRelativeWidth);
        int fireHeight = (int)(bgRenderHeight * fireRelativeHeight);

        // 3. Dibujar fuego escalado y posicionado
        g2d.drawImage(argbBuffer, fireX, fireY, fireWidth, fireHeight, null);
    }
}