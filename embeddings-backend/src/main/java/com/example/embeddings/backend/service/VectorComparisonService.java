package com.example.embeddings.backend.service;


import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class VectorComparisonService {

    public Map<String, Double> compareWithAllMethods(float[] v1, float[] v2) {
        Map<String, Double> results = new LinkedHashMap<>();
        results.put("cosine", (double) normalizedCosineSimilarity(v1, v2));
        results.put("dot", (double) normalizedDotSimilarity(v1, v2));
        results.put("euclidean", (double) normalizedEuclideanSimilarity(v1, v2));
        results.put("manhattan", (double) normalizedManhattanSimilarity(v1, v2));
        results.put("pearson", (double) normalizedPearsonSimilarity(v1, v2));
        return results;
    }

    /**
     * Косинусное сходство, нормализованное в диапазон 0-1
     * @return 0 - противоположные векторы, 1 - идентичные векторы
     */
    public static float normalizedCosineSimilarity(float[] vectorA, float[] vectorB) {
        float cosine = cosineSimilarity(vectorA, vectorB);
        return (cosine + 1.0f) / 2.0f; // Преобразуем из [-1, 1] в [0, 1]
    }

    /**
     * Исходное косинусное сходство
     */
    public static float cosineSimilarity(float[] vectorA, float[] vectorB) {
        if (vectorA.length != vectorB.length) {
            throw new IllegalArgumentException("Векторы должны иметь одинаковую размерность");
        }

        float dotProduct = 0.0f;
        float normA = 0.0f;
        float normB = 0.0f;

        for (int i = 0; i < vectorA.length; i++) {
            dotProduct += vectorA[i] * vectorB[i];
            normA += vectorA[i] * vectorA[i];
            normB += vectorB[i] * vectorB[i];
        }

        if (normA == 0 || normB == 0) {
            return 0.0f;
        }

        return dotProduct / (float)(Math.sqrt(normA) * Math.sqrt(normB));
    }

    /**
     * Скалярное произведение, нормализованное в диапазон 0-1
     * Использует оценку максимально возможного скалярного произведения
     */
    public static float normalizedDotSimilarity(float[] vectorA, float[] vectorB) {
        float dot = dotProduct(vectorA, vectorB);

        // Оцениваем максимальное возможное скалярное произведение
        float maxPossible = 0;
        for (int i = 0; i < vectorA.length; i++) {
            maxPossible += Math.abs(vectorA[i]) * Math.abs(vectorB[i]);
        }

        if (maxPossible == 0) {
            return 0.5f; // Нейтральное значение для нулевых векторов
        }

        // Преобразуем в [0, 1]
        return (dot + maxPossible) / (2 * maxPossible);
    }

    /**
     * Исходное скалярное произведение
     */
    public static float dotProduct(float[] vectorA, float[] vectorB) {
        if (vectorA.length != vectorB.length) {
            throw new IllegalArgumentException("Векторы должны иметь одинаковую размерность");
        }

        float result = 0.0f;
        for (int i = 0; i < vectorA.length; i++) {
            result += vectorA[i] * vectorB[i];
        }

        return result;
    }

    /**
     * Евклидово сходство, нормализованное в диапазон 0-1
     * @return 1 - идентичные векторы, 0 - максимально различные
     */
    public static float normalizedEuclideanSimilarity(float[] vectorA, float[] vectorB) {
        float distance = euclideanDistance(vectorA, vectorB);

        // Оцениваем максимальное возможное расстояние
        float maxPossible = estimateMaxEuclideanDistance(vectorA, vectorB);

        if (maxPossible == 0) {
            return 1.0f; // Оба вектора нулевые
        }

        // Преобразуем расстояние в сходство: 1 - нормализованное расстояние
        return 1.0f - Math.min(distance / maxPossible, 1.0f);
    }

    /**
     * Исходное евклидово расстояние
     */
    public static float euclideanDistance(float[] vectorA, float[] vectorB) {
        if (vectorA.length != vectorB.length) {
            throw new IllegalArgumentException("Векторы должны иметь одинаковую размерность");
        }

        float sum = 0.0f;
        for (int i = 0; i < vectorA.length; i++) {
            float diff = vectorA[i] - vectorB[i];
            sum += diff * diff;
        }

        return (float) Math.sqrt(sum);
    }

    /**
     * Манхэттенское сходство, нормализованное в диапазон 0-1
     */
    public static float normalizedManhattanSimilarity(float[] vectorA, float[] vectorB) {
        float distance = manhattanDistance(vectorA, vectorB);

        // Оцениваем максимальное возможное расстояние
        float maxPossible = estimateMaxManhattanDistance(vectorA, vectorB);

        if (maxPossible == 0) {
            return 1.0f; // Оба вектора нулевые
        }

        // Преобразуем расстояние в сходство
        return 1.0f - Math.min(distance / maxPossible, 1.0f);
    }

    /**
     * Исходное манхэттенское расстояние
     */
    public static float manhattanDistance(float[] vectorA, float[] vectorB) {
        if (vectorA.length != vectorB.length) {
            throw new IllegalArgumentException("Векторы должны иметь одинаковую размерность");
        }

        float sum = 0.0f;
        for (int i = 0; i < vectorA.length; i++) {
            sum += Math.abs(vectorA[i] - vectorB[i]);
        }

        return sum;
    }

    /**
     * Корреляция Пирсона, нормализованная в диапазон 0-1
     */
    public static float normalizedPearsonSimilarity(float[] vectorA, float[] vectorB) {
        float pearson = pearsonCorrelation(vectorA, vectorB);
        return (pearson + 1.0f) / 2.0f; // Преобразуем из [-1, 1] в [0, 1]
    }

    /**
     * Исходная корреляция Пирсона
     */
    public static float pearsonCorrelation(float[] vectorA, float[] vectorB) {
        if (vectorA.length != vectorB.length) {
            throw new IllegalArgumentException("Векторы должны иметь одинаковую размерность");
        }

        float meanA = 0.0f, meanB = 0.0f;
        for (int i = 0; i < vectorA.length; i++) {
            meanA += vectorA[i];
            meanB += vectorB[i];
        }
        meanA /= vectorA.length;
        meanB /= vectorB.length;

        float numerator = 0.0f;
        float denomA = 0.0f;
        float denomB = 0.0f;

        for (int i = 0; i < vectorA.length; i++) {
            float diffA = vectorA[i] - meanA;
            float diffB = vectorB[i] - meanB;
            numerator += diffA * diffB;
            denomA += diffA * diffA;
            denomB += diffB * diffB;
        }

        if (denomA == 0 || denomB == 0) {
            return 0.0f;
        }

        return numerator / (float)(Math.sqrt(denomA) * Math.sqrt(denomB));
    }

    /**
     * Оценка максимально возможного евклидова расстояния между векторами
     * Основана на теореме о том, что максимальное расстояние между точками в n-мерном пространстве
     * ограничено расстоянием между максимальными и минимальными значениями координат
     */
    private static float estimateMaxEuclideanDistance(float[] v1, float[] v2) {
        // Находим диапазоны значений в каждом векторе
        float maxValV1 = Float.MIN_VALUE;
        float minValV1 = Float.MAX_VALUE;
        float maxValV2 = Float.MIN_VALUE;
        float minValV2 = Float.MAX_VALUE;

        for (int i = 0; i < v1.length; i++) {
            maxValV1 = Math.max(maxValV1, v1[i]);
            minValV1 = Math.min(minValV1, v1[i]);
            maxValV2 = Math.max(maxValV2, v2[i]);
            minValV2 = Math.min(minValV2, v2[i]);
        }

        // Максимальная разница по каждой координате
        float maxDiff = Math.max(Math.abs(maxValV1 - minValV2),
                Math.abs(maxValV2 - minValV1));

        // Для евклидова расстояния умножаем на sqrt(n)
        return (float) (maxDiff * Math.sqrt(v1.length));
    }

    /**
     * Оценка максимально возможного манхэттенского расстояния
     */
    private static float estimateMaxManhattanDistance(float[] v1, float[] v2) {
        // Находим диапазоны значений
        float maxValV1 = Float.MIN_VALUE;
        float minValV1 = Float.MAX_VALUE;
        float maxValV2 = Float.MIN_VALUE;
        float minValV2 = Float.MAX_VALUE;

        for (int i = 0; i < v1.length; i++) {
            maxValV1 = Math.max(maxValV1, v1[i]);
            minValV1 = Math.min(minValV1, v1[i]);
            maxValV2 = Math.max(maxValV2, v2[i]);
            minValV2 = Math.min(minValV2, v2[i]);
        }

        // Максимальная разница по каждой координате
        float maxDiff = Math.max(Math.abs(maxValV1 - minValV2),
                Math.abs(maxValV2 - minValV1));

        // Для манхэттенского расстояния умножаем на n
        return maxDiff * v1.length;
    }
}
