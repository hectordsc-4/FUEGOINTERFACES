package Model;

import java.util.ArrayList;

public class FireModel {
    public int[] pixelTemperature;
    public int[] stepCounter;
    public int Width;
    public int fireWidth;
    public int fireHeight;
    private final ArrayList<int[]> temperatureHistory;
    private int frameCount = 0;

    public FireModel(int width, int height) {
        this.Width = width;
        this.fireWidth = width;
        this.fireHeight = height;
        this.pixelTemperature = new int[width * height];
        this.stepCounter = new int[width * height];
        this.temperatureHistory = new ArrayList<>();
        initializeFire();
    }

    private void initializeFire() {
        int baseRow = this.fireHeight - 1;
        int iniRow = this.Width * baseRow;

        for (int i = 0; i < pixelTemperature.length; i++) {
            pixelTemperature[i] = 0;
            stepCounter[i] = 0;
        }

        // CONFIGURACIÓN DEL ANCHO - AJUSTA ESTE VALOR
        int anchoDeseado = 250; // ← CAMBIA AQUÍ: 100-300
        int fireStart = (this.fireWidth - anchoDeseado) / 2;
        int fireEnd = fireStart + anchoDeseado;
        int center = (fireStart + fireEnd) / 2;

        for (int col = fireStart; col < fireEnd; col++) {
            int pos = iniRow + col;
            double positionFactor = 1.0 - Math.abs(col - center) / (double)(anchoDeseado/2);
            int baseHeat = 120 + (int)((Math.random() * 80) + (positionFactor * 40));
            pixelTemperature[pos] = baseHeat;
            stepCounter[pos] = 5 + (int)(Math.random() * 15);
        }
    }

    public void updateFire() {
        frameCount++;
        generateSparks();
        temperatureEvolve();
        coolOnlyBaseSparks();

        temperatureHistory.add(pixelTemperature.clone());
        if (temperatureHistory.size() > 5) {
            temperatureHistory.remove(0);
        }
    }

    private void generateSparks() {
        int baseRow = this.fireHeight - 1;
        int iniRow = this.Width * baseRow;

        // USAR LOS MISMOS LÍMITES QUE initializeFire()
        int anchoDeseado = 250; // ← MISMO VALOR QUE initializeFire()
        int fireStart = (this.fireWidth - anchoDeseado) / 2;
        int fireEnd = fireStart + anchoDeseado;

        for (int col = fireStart; col < fireEnd; col++) {
            double probability = 0.15 + (Math.random() * 0.25);

            if (Math.random() < probability) {
                int pos = iniRow + col;

                int sparkTemp;
                if (Math.random() < 0.3) {
                    sparkTemp = 120 + (int)(Math.random() * 60);
                } else {
                    sparkTemp = 200 + (int)(Math.random() * 56);
                }

                pixelTemperature[pos] = Math.max(pixelTemperature[pos], sparkTemp);
                stepCounter[pos] = 0;
            }

            if (Math.random() < 0.2) {
                int coldPos = iniRow + col;
                if (pixelTemperature[coldPos] < 100) {
                    pixelTemperature[coldPos] = Math.max(0, pixelTemperature[coldPos] - 30);
                }
            }
        }
    }

    private void coolOnlyBaseSparks() {
        int baseRow = this.fireHeight - 1;
        int iniRow = this.Width * baseRow;

        for (int col = 0; col < this.fireWidth; col++) {
            int pos = iniRow + col;
            if (pixelTemperature[pos] > 100) {
                double rand1 = Math.random();
                double rand2 = Math.random();
                double rand3 = Math.random();
                int baseCooling = 8 + (int)(rand1 * 40);
                if (rand2 < 0.4) {
                    baseCooling += 5 + (int)(rand3 * 25);
                }
                if (stepCounter[pos] > 1) {
                    int ageCooling = stepCounter[pos] * (1 + (int)(Math.random() * 3));
                    baseCooling += ageCooling;
                }
                pixelTemperature[pos] = Math.max(0, pixelTemperature[pos] - baseCooling);
                if (pixelTemperature[pos] < 80 && Math.random() < 0.4) {
                    pixelTemperature[pos] = 0;
                }
            }
            if (pixelTemperature[pos] > 50) {
                stepCounter[pos]++;
            } else {
                stepCounter[pos] = 0;
            }
        }
    }

    private void temperatureEvolve(){
        int pos;
        int posBelow;
        int iniRow;
        int iniBelow;

        for (int actualRow = this.fireHeight - 2; (actualRow > 4); actualRow--){
            iniRow = this.Width * actualRow;
            iniBelow = iniRow + this.Width;
            for (int actualCol = 2; (actualCol < this.fireWidth -2); actualCol++){
                pos = iniRow + actualCol;
                posBelow = iniBelow + actualCol;

                this.pixelTemperature[pos]
                        =((int) ((pixelTemperature[pos -1]*1.2D
                        + pixelTemperature[pos] * 1.5D
                        + pixelTemperature[pos+1] * 1.2D
                        + pixelTemperature[posBelow-1] * 0.7D
                        + pixelTemperature[posBelow] * 0.7D
                        + pixelTemperature[posBelow+1] * 0.7D) / 5.98569
                        -1.8D));
                if (this.pixelTemperature[pos] <0){
                    pixelTemperature[pos] = 0;
                }else if (pixelTemperature[pos]>255)  {
                    pixelTemperature[pos]=255;
                }
            }
        }
    }

    public int getCurrentTemperature(int position) {
        return pixelTemperature[position];
    }

    public int getStepCount(int position) {
        return stepCounter[position];
    }
}