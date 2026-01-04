package com.fastasyncworldedit.core.util;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CleanTextureUtil extends TextureUtil {

    private final int min;
    private final int max;

    public CleanTextureUtil(TextureUtil parent, int minPercent, int maxPercent) throws FileNotFoundException {
        super(parent.getFolder());
        this.min = minPercent;
        this.max = maxPercent;

        // Defensive check: ensure parent has valid data
        if (parent.distances == null || parent.distances.length == 0) {
            // Initialize with empty arrays if parent has no data
            this.validMixBiomeColors = parent.validMixBiomeColors;
            this.validMixBiomeIds = parent.validMixBiomeIds;
            this.validBiomes = parent.validBiomes;
            this.blockColors = parent.blockColors;
            this.blockDistance = parent.blockDistance;
            this.distances = new long[0];
            this.validColors = new int[0];
            this.validBlockIds = new int[0];
            this.calculateLayerArrays();
            return;
        }

        int minIndex = (parent.distances.length - 1) * minPercent / 100;
        int maxIndex = (parent.distances.length - 1) * maxPercent / 100;
        long min = parent.distances[minIndex];
        long max = parent.distances[maxIndex];
        for (; minIndex > 0 && parent.distances[minIndex - 1] == min; minIndex--) {
        }
        for (; maxIndex < parent.distances.length - 1 && parent.distances[maxIndex + 1] == max; maxIndex++) {
        }
        int num = maxIndex - minIndex + 1;
        this.validMixBiomeColors = parent.validMixBiomeColors;
        this.validMixBiomeIds = parent.validMixBiomeIds;
        this.validBiomes = parent.validBiomes;
        this.blockColors = parent.blockColors;
        this.blockDistance = parent.blockDistance;
        this.distances = Arrays.copyOfRange(parent.blockDistance, minIndex, maxIndex + 1);

        // Use dynamic lists to avoid ArrayIndexOutOfBoundsException when filtering
        List<Integer> validColorsList = new ArrayList<>();
        List<Integer> validBlockIdsList = new ArrayList<>();

        // Defensive check: ensure parent arrays are valid
        if (parent.validBlockIds != null && parent.validColors != null && parent.blockDistance != null) {
            int arrayLength = Math.min(parent.validBlockIds.length, parent.validColors.length);
            for (int i = 0; i < arrayLength; i++) {
                int combined = parent.validBlockIds[i];
                // Bounds check: ensure combined is within blockDistance array
                if (combined >= 0 && combined < parent.blockDistance.length) {
                    long distance = parent.blockDistance[combined];
                    if (distance >= min && distance <= max) {
                        int color = parent.validColors[i];
                        validColorsList.add(color);
                        validBlockIdsList.add(combined);
                    }
                }
            }
        }

        // Convert lists to arrays
        this.validColors = validColorsList.stream().mapToInt(Integer::intValue).toArray();
        this.validBlockIds = validBlockIdsList.stream().mapToInt(Integer::intValue).toArray();

        this.calculateLayerArrays();
    }

    public int getMin() {
        return min;
    }

    public int getMax() {
        return max;
    }

}
