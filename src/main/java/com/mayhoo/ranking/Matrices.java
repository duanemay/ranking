package com.mayhoo.ranking;

/** Small dense linear algebra for the matrix ranking methods. Leagues have at most a few hundred teams. */
final class Matrices {
    private Matrices() {
    }

    /**
     * Solves {@code a x = b} by Gaussian elimination with partial pivoting. Neither argument is changed.
     *
     * @throws IllegalArgumentException when the matrix is singular
     */
    static double[] solve(double[][] a, double[] b) {
        int n = b.length;
        double[][] m = new double[n][];
        for (int i = 0; i < n; i++) {
            m[i] = new double[n + 1];
            System.arraycopy(a[i], 0, m[i], 0, n);
            m[i][n] = b[i];
        }
        for (int col = 0; col < n; col++) {
            int pivot = col;
            for (int row = col + 1; row < n; row++) {
                if (Math.abs(m[row][col]) > Math.abs(m[pivot][col])) {
                    pivot = row;
                }
            }
            if (Math.abs(m[pivot][col]) < 1e-12) {
                throw new IllegalArgumentException("The matrix is singular");
            }
            double[] swap = m[col];
            m[col] = m[pivot];
            m[pivot] = swap;
            for (int row = col + 1; row < n; row++) {
                double factor = m[row][col] / m[col][col];
                if (factor != 0) {
                    for (int k = col; k <= n; k++) {
                        m[row][k] -= factor * m[col][k];
                    }
                }
            }
        }
        double[] x = new double[n];
        for (int row = n - 1; row >= 0; row--) {
            double sum = m[row][n];
            for (int k = row + 1; k < n; k++) {
                sum -= m[row][k] * x[k];
            }
            x[row] = sum / m[row][row];
        }
        return x;
    }

    /**
     * The Perron vector of a non-negative matrix by power iteration: {@code v = m v}, scaled to sum to 1.
     * The matrix should be irreducible (every team reaches every other); add a small amount to every cell if not.
     */
    static double[] perronVector(double[][] m, int maxIterations, double converged) {
        int n = m.length;
        double[] v = new double[n];
        java.util.Arrays.fill(v, 1d / n);
        for (int iteration = 0; iteration < maxIterations; iteration++) {
            double[] next = new double[n];
            double sum = 0;
            for (int i = 0; i < n; i++) {
                double total = 0;
                for (int j = 0; j < n; j++) {
                    total += m[i][j] * v[j];
                }
                next[i] = total;
                sum += total;
            }
            double change = 0;
            for (int i = 0; i < n; i++) {
                next[i] = sum == 0 ? 1d / n : next[i] / sum;
                change = Math.max(change, Math.abs(next[i] - v[i]));
            }
            v = next;
            if (change < converged) {
                break;
            }
        }
        return v;
    }
}
