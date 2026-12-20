package com.mayhoo.ranking;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.data.Offset.offset;

class MatricesTest {
    @Test
    void solvesALinearSystem() {
        double[][] a = {{0, 2, 1}, {1, 1, 1}, {2, 1, 0}};
        double[] b = {7, 6, 4};

        double[] x = Matrices.solve(a, b);

        assertThat(x[0]).isCloseTo(1, offset(1e-12));
        assertThat(x[1]).isCloseTo(2, offset(1e-12));
        assertThat(x[2]).isCloseTo(3, offset(1e-12));
    }

    @Test
    void refusesASingularMatrix() {
        double[][] a = {{1, 1}, {2, 2}};

        assertThatThrownBy(() -> Matrices.solve(a, new double[]{1, 2})).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void findsThePerronVector() {
        double[][] m = {{0.5, 0.25}, {0.5, 0.75}};

        double[] v = Matrices.perronVector(m, 1000, 1e-12);

        // m v = v with v summing to 1: v = (1/3, 2/3)
        assertThat(v[0]).isCloseTo(1d / 3, offset(1e-9));
        assertThat(v[1]).isCloseTo(2d / 3, offset(1e-9));
    }
}
