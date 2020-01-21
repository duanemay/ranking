package com.mayhoo.ranking;

import java.io.IOException;

public interface RankingAlgorithm {
    String getName();

    void setNumberIterations(int numberIterations);

    void calc() throws IOException;
}